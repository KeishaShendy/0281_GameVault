package com.example.gamevault.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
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
import com.example.gamevault.ui.components.ErrorStateView
import com.example.gamevault.ui.games.GameDetailScreen
import com.example.gamevault.ui.games.GameFormScreen
import com.example.gamevault.ui.games.GameListScreen
import com.example.gamevault.ui.games.GameViewModel
import com.example.gamevault.ui.genres.GenreDetailScreen
import com.example.gamevault.ui.genres.GenreFormScreen
import com.example.gamevault.ui.genres.GenreListScreen
import com.example.gamevault.ui.genres.GenreViewModel
import com.example.gamevault.ui.journals.JournalDetailScreen
import com.example.gamevault.ui.journals.JournalFormScreen
import com.example.gamevault.ui.journals.JournalListScreen
import com.example.gamevault.ui.journals.JournalViewModel
import com.example.gamevault.ui.localfiles.LocalFileListScreen
import com.example.gamevault.ui.localfiles.LocalFileReaderEditScreen
import com.example.gamevault.ui.localfiles.LocalFileViewModel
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

    const val JOURNAL_LIST = "journals"
    const val JOURNAL_DETAIL = "journals/detail/{journalId}"
    const val JOURNAL_ADD = "journals/add"
    const val JOURNAL_EDIT = "journals/edit/{journalId}"

    const val LOCAL_FILE_LIST = "localfiles"
    const val LOCAL_FILE_DETAIL = "localfiles/detail/{fileName}"

    fun userDetail(id: Int) = "users/detail/$id"
    fun userEdit(id: Int) = "users/edit/$id"
    fun genreDetail(id: Int) = "genres/detail/$id"
    fun genreEdit(id: Int) = "genres/edit/$id"
    fun gameDetail(id: Int) = "games/detail/$id"
    fun gameEdit(id: Int) = "games/edit/$id"
    fun journalDetail(id: Int) = "journals/detail/$id"
    fun journalEdit(id: Int) = "journals/edit/$id"
    fun localFileDetail(fileName: String) = "localfiles/detail/${Uri.encode(fileName)}"
}

@Composable
private fun AccessDeniedRouteView(
    message: String,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_screen))
    ) {
        ErrorStateView(
            message = message,
            onRetry = onBack
        )
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()
    val genreViewModel: GenreViewModel = viewModel()
    val gameViewModel: GameViewModel = viewModel()
    val journalViewModel: JournalViewModel = viewModel()
    val localFileViewModel: LocalFileViewModel = viewModel()

    val authState by authViewModel.uiState.collectAsState()
    val currentUser = authState.currentUser
    val isAdmin = currentUser?.role == "ADMIN"
    val isGamer = currentUser?.role == "GAMER"
    val currentUserId = currentUser?.id ?: -1
    val currentUserName = currentUser?.fullName ?: stringResource(R.string.dashboard_default_user)
    val sessionExpiredMessage by rememberUpdatedState(
        stringResource(R.string.err_session_expired)
    )

    fun resetFeatureViewModels() {
        genreViewModel.resetState()
        gameViewModel.resetState()
        journalViewModel.resetState()
        localFileViewModel.resetState()
    }

    fun navigateToLoginClearingStack() {
        if (navController.currentDestination?.route != Routes.LOGIN) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(Unit) {
        SessionManager.sessionExpiredEvents.collect {
            resetFeatureViewModels()
            authViewModel.forceLogoutState(sessionExpiredMessage)
            navigateToLoginClearingStack()
        }
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(
                viewModel = authViewModel,
                onNavigateToLogin = { navigateToLoginClearingStack() },
                onNavigateToDashboard = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    resetFeatureViewModels()
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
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
                onOpenUsers = { if (isAdmin) navController.navigate(Routes.USER_LIST) },
                onOpenGenres = { navController.navigate(Routes.GENRE_LIST) },
                onOpenGames = { navController.navigate(Routes.GAME_LIST) },
                onOpenJournals = { navController.navigate(Routes.JOURNAL_LIST) },
                onOpenLocalFiles = { if (isGamer) navController.navigate(Routes.LOCAL_FILE_LIST) },
                onLoggedOut = {
                    resetFeatureViewModels()
                    navigateToLoginClearingStack()
                }
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onRequireRelogin = {
                    resetFeatureViewModels()
                    navigateToLoginClearingStack()
                }
            )
        }

        // === CRUDS 1: Manajemen Pengguna (Admin) ===
        composable(Routes.USER_LIST) {
            if (!isAdmin) {
                AccessDeniedRouteView(
                    message = stringResource(R.string.err_admin_only),
                    onBack = { navController.popBackStack() }
                )
            } else {
                UserListScreen(
                    viewModel = userViewModel,
                    currentUserId = currentUserId,
                    onNavigateBack = { navController.popBackStack() },
                    onOpenDetail = { id -> navController.navigate(Routes.userDetail(id)) },
                    onOpenAdd = { navController.navigate(Routes.USER_ADD) }
                )
            }
        }
        composable(
            route = Routes.USER_DETAIL,
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            if (!isAdmin) {
                AccessDeniedRouteView(
                    message = stringResource(R.string.err_admin_only),
                    onBack = { navController.popBackStack() }
                )
            } else {
                val userId = backStackEntry.arguments?.getInt("userId") ?: 0
                UserDetailScreen(
                    viewModel = userViewModel,
                    userId = userId,
                    currentUserId = currentUserId,
                    onNavigateBack = { navController.popBackStack() },
                    onOpenEdit = { id -> navController.navigate(Routes.userEdit(id)) }
                )
            }
        }
        composable(Routes.USER_ADD) {
            if (!isAdmin) {
                AccessDeniedRouteView(
                    message = stringResource(R.string.err_admin_only),
                    onBack = { navController.popBackStack() }
                )
            } else {
                UserFormScreen(
                    viewModel = userViewModel,
                    editUserId = null,
                    currentUserId = currentUserId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
        composable(
            route = Routes.USER_EDIT,
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            if (!isAdmin) {
                AccessDeniedRouteView(
                    message = stringResource(R.string.err_admin_only),
                    onBack = { navController.popBackStack() }
                )
            } else {
                val userId = backStackEntry.arguments?.getInt("userId") ?: 0
                UserFormScreen(
                    viewModel = userViewModel,
                    editUserId = userId,
                    currentUserId = currentUserId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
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
            if (!isAdmin) {
                AccessDeniedRouteView(
                    message = stringResource(R.string.err_admin_only),
                    onBack = { navController.popBackStack() }
                )
            } else {
                GenreFormScreen(
                    viewModel = genreViewModel,
                    editGenreId = null,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
        composable(
            route = Routes.GENRE_EDIT,
            arguments = listOf(navArgument("genreId") { type = NavType.IntType })
        ) { backStackEntry ->
            if (!isAdmin) {
                AccessDeniedRouteView(
                    message = stringResource(R.string.err_admin_only),
                    onBack = { navController.popBackStack() }
                )
            } else {
                val genreId = backStackEntry.arguments?.getInt("genreId") ?: 0
                GenreFormScreen(
                    viewModel = genreViewModel,
                    editGenreId = genreId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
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
            if (!isAdmin) {
                AccessDeniedRouteView(
                    message = stringResource(R.string.err_admin_only),
                    onBack = { navController.popBackStack() }
                )
            } else {
                GameFormScreen(
                    viewModel = gameViewModel,
                    editGameId = null,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
        composable(
            route = Routes.GAME_EDIT,
            arguments = listOf(navArgument("gameId") { type = NavType.IntType })
        ) { backStackEntry ->
            if (!isAdmin) {
                AccessDeniedRouteView(
                    message = stringResource(R.string.err_admin_only),
                    onBack = { navController.popBackStack() }
                )
            } else {
                val gameId = backStackEntry.arguments?.getInt("gameId") ?: 0
                GameFormScreen(
                    viewModel = gameViewModel,
                    editGameId = gameId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        // === CRUDS 4: Jurnal & Review Bermain ===
        composable(Routes.JOURNAL_LIST) {
            JournalListScreen(
                viewModel = journalViewModel,
                isAdmin = isAdmin,
                currentUserId = currentUserId,
                currentUserName = currentUserName,
                onNavigateBack = { navController.popBackStack() },
                onOpenDetail = { id -> navController.navigate(Routes.journalDetail(id)) },
                onOpenAdd = { navController.navigate(Routes.JOURNAL_ADD) }
            )
        }
        composable(
            route = Routes.JOURNAL_DETAIL,
            arguments = listOf(navArgument("journalId") { type = NavType.IntType })
        ) { backStackEntry ->
            val journalId = backStackEntry.arguments?.getInt("journalId") ?: 0
            JournalDetailScreen(
                viewModel = journalViewModel,
                journalId = journalId,
                isAdmin = isAdmin,
                currentUserId = currentUserId,
                onNavigateBack = { navController.popBackStack() },
                onOpenEdit = { id -> navController.navigate(Routes.journalEdit(id)) }
            )
        }
        composable(Routes.JOURNAL_ADD) {
            if (!isGamer) {
                AccessDeniedRouteView(
                    message = stringResource(R.string.err_journal_gamer_only),
                    onBack = { navController.popBackStack() }
                )
            } else {
                JournalFormScreen(
                    viewModel = journalViewModel,
                    editJournalId = null,
                    isAdmin = isAdmin,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
        composable(
            route = Routes.JOURNAL_EDIT,
            arguments = listOf(navArgument("journalId") { type = NavType.IntType })
        ) { backStackEntry ->
            if (!isGamer) {
                AccessDeniedRouteView(
                    message = stringResource(R.string.err_journal_gamer_only),
                    onBack = { navController.popBackStack() }
                )
            } else {
                val journalId = backStackEntry.arguments?.getInt("journalId") ?: 0
                JournalFormScreen(
                    viewModel = journalViewModel,
                    editJournalId = journalId,
                    isAdmin = isAdmin,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        // === CRUDS 5: File Rekap Lokal .txt (Khusus Gamer, Luring) ===
        composable(Routes.LOCAL_FILE_LIST) {
            if (!isGamer) {
                AccessDeniedRouteView(
                    message = stringResource(R.string.err_gamer_only),
                    onBack = { navController.popBackStack() }
                )
            } else {
                LocalFileListScreen(
                    viewModel = localFileViewModel,
                    currentUserId = currentUserId,
                    onNavigateBack = { navController.popBackStack() },
                    onOpenDetail = { name -> navController.navigate(Routes.localFileDetail(name)) }
                )
            }
        }
        composable(
            route = Routes.LOCAL_FILE_DETAIL,
            arguments = listOf(navArgument("fileName") { type = NavType.StringType })
        ) { backStackEntry ->
            if (!isGamer) {
                AccessDeniedRouteView(
                    message = stringResource(R.string.err_gamer_only),
                    onBack = { navController.popBackStack() }
                )
            } else {
                val encodedName = backStackEntry.arguments?.getString("fileName") ?: ""
                val decodedName = Uri.decode(encodedName)
                LocalFileReaderEditScreen(
                    viewModel = localFileViewModel,
                    currentUserId = currentUserId,
                    initialFileName = decodedName,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}