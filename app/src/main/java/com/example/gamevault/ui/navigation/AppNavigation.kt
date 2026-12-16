package com.example.gamevault.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gamevault.R
import com.example.gamevault.data.local.SessionManager
import com.example.gamevault.ui.auth.AuthViewModel
import com.example.gamevault.ui.auth.DashboardScreen
import com.example.gamevault.ui.auth.LoginScreen
import com.example.gamevault.ui.auth.RegisterScreen
import com.example.gamevault.ui.auth.SplashScreen
import com.example.gamevault.ui.games.GameDetailScreen
import com.example.gamevault.ui.games.GameFormScreen
import com.example.gamevault.ui.games.GameListScreen
import com.example.gamevault.ui.games.GameViewModel
import com.example.gamevault.ui.genres.GenreDetailScreen
import com.example.gamevault.ui.genres.GenreFormScreen
import com.example.gamevault.ui.genres.GenreListScreen
import com.example.gamevault.ui.genres.GenreViewModel
import com.example.gamevault.ui.profile.ProfileScreen
import com.example.gamevault.ui.users.UserDetailScreen
import com.example.gamevault.ui.users.UserFormScreen
import com.example.gamevault.ui.users.UserListScreen
import com.example.gamevault.ui.users.UserViewModel

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DASHBOARD = "dashboard"
    const val PROFILE = "profile"

    const val USER_LIST = "users"
    const val USER_DETAIL = "users/detail/{userId}"
    const val USER_ADD = "users/add"
    const val USER_EDIT = "users/edit/{userId}"

    const val GENRE_LIST = "genres"
    const val GENRE_DETAIL = "genres/detail/{genreId}"
    const val GENRE_ADD = "genres/add"
    const val GENRE_EDIT = "genres/edit/{genreId}"

    const val GAME_LIST = "games"
    const val GAME_DETAIL = "games/detail/{gameId}"
    const val GAME_ADD = "games/add"
    const val GAME_EDIT = "games/edit/{gameId}"

    fun userDetail(id: Int) = "users/detail/$id"
    fun userEdit(id: Int) = "users/edit/$id"
    fun genreDetail(id: Int) = "genres/detail/$id"
    fun genreEdit(id: Int) = "genres/edit/$id"
    fun gameDetail(id: Int) = "games/detail/$id"
    fun gameEdit(id: Int) = "games/edit/$id"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()
    val genreViewModel: GenreViewModel = viewModel()
    val gameViewModel: GameViewModel = viewModel()

    val authState by authViewModel.uiState.collectAsState()
    val currentUser = authState.currentUser
    val isAdmin = currentUser?.role == "ADMIN"
    val currentUserId = currentUser?.id ?: -1

    // REQ-8: Tangani sesi berakhir / dicabut dari layar mana pun secara global
    LaunchedEffect(Unit) {
        SessionManager.sessionExpiredEvents.collect {
            authViewModel.forceLogoutState(context.getString(R.string.err_session_expired))
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToDashboard = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onNavigateBackToLogin = { navController.popBackStack() }
            )
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                viewModel = authViewModel,
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onOpenUsers = { navController.navigate(Routes.USER_LIST) },
                onOpenGenres = { navController.navigate(Routes.GENRE_LIST) },
                onOpenGames = { navController.navigate(Routes.GAME_LIST) },
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.DASHBOARD) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onRequireRelogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.DASHBOARD) { inclusive = true }
                    }
                }
            )
        }

        // === CRUDS 1: Manajemen Pengguna (Admin) ===
        composable(Routes.USER_LIST) {
            UserListScreen(
                viewModel = userViewModel,
                currentUserId = currentUserId,
                onNavigateBack = { navController.popBackStack() },
                onOpenDetail = { id -> navController.navigate(Routes.userDetail(id)) },
                onOpenAdd = { navController.navigate(Routes.USER_ADD) }
            )
        }
        composable(
            route = Routes.USER_DETAIL,
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: 0
            UserDetailScreen(
                viewModel = userViewModel,
                userId = userId,
                currentUserId = currentUserId,
                onNavigateBack = { navController.popBackStack() },
                onOpenEdit = { id -> navController.navigate(Routes.userEdit(id)) }
            )
        }
        composable(Routes.USER_ADD) {
            UserFormScreen(
                viewModel = userViewModel,
                editUserId = null,
                currentUserId = currentUserId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.USER_EDIT,
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: 0
            UserFormScreen(
                viewModel = userViewModel,
                editUserId = userId,
                currentUserId = currentUserId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // === CRUDS 2: Master Genre ===
        composable(Routes.GENRE_LIST) {
            GenreListScreen(
                viewModel = genreViewModel,
                isAdmin = isAdmin,
                onNavigateBack = { navController.popBackStack() },
                onOpenDetail = { id -> navController.navigate(Routes.genreDetail(id)) },
                onOpenAdd = { navController.navigate(Routes.GENRE_ADD) }
            )
        }
        composable(
            route = Routes.GENRE_DETAIL,
            arguments = listOf(navArgument("genreId") { type = NavType.IntType })
        ) { backStackEntry ->
            val genreId = backStackEntry.arguments?.getInt("genreId") ?: 0
            GenreDetailScreen(
                viewModel = genreViewModel,
                genreId = genreId,
                isAdmin = isAdmin,
                onNavigateBack = { navController.popBackStack() },
                onOpenEdit = { id -> navController.navigate(Routes.genreEdit(id)) }
            )
        }
        composable(Routes.GENRE_ADD) {
            GenreFormScreen(
                viewModel = genreViewModel,
                editGenreId = null,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.GENRE_EDIT,
            arguments = listOf(navArgument("genreId") { type = NavType.IntType })
        ) { backStackEntry ->
            val genreId = backStackEntry.arguments?.getInt("genreId") ?: 0
            GenreFormScreen(
                viewModel = genreViewModel,
                editGenreId = genreId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // === CRUDS 3: Katalog Judul Game ===
        composable(Routes.GAME_LIST) {
            GameListScreen(
                viewModel = gameViewModel,
                isAdmin = isAdmin,
                onNavigateBack = { navController.popBackStack() },
                onOpenDetail = { id -> navController.navigate(Routes.gameDetail(id)) },
                onOpenAdd = { navController.navigate(Routes.GAME_ADD) }
            )
        }
        composable(
            route = Routes.GAME_DETAIL,
            arguments = listOf(navArgument("gameId") { type = NavType.IntType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getInt("gameId") ?: 0
            GameDetailScreen(
                viewModel = gameViewModel,
                gameId = gameId,
                isAdmin = isAdmin,
                onNavigateBack = { navController.popBackStack() },
                onOpenEdit = { id -> navController.navigate(Routes.gameEdit(id)) }
            )
        }
        composable(Routes.GAME_ADD) {
            GameFormScreen(
                viewModel = gameViewModel,
                editGameId = null,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.GAME_EDIT,
            arguments = listOf(navArgument("gameId") { type = NavType.IntType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getInt("gameId") ?: 0
            GameFormScreen(
                viewModel = gameViewModel,
                editGameId = gameId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}