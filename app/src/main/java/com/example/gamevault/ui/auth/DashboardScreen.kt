package com.example.gamevault.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.gamevault.R
import com.example.gamevault.ui.components.ConfirmDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: AuthViewModel,
    onOpenProfile: () -> Unit,
    onOpenUsers: () -> Unit,
    onOpenGenres: () -> Unit,
    onOpenGames: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val user = uiState.currentUser
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_logout_title),
            message = stringResource(R.string.dialog_logout_message),
            confirmText = stringResource(R.string.dialog_logout_confirm),
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout(onLoggedOut)
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.dashboard_title)) },
                actions = {
                    TextButton(onClick = onOpenProfile) {
                        Text(stringResource(R.string.btn_profile_short))
                    }
                    TextButton(onClick = { showLogoutDialog = true }) {
                        Text(stringResource(R.string.btn_logout_short))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_screen))
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_card))) {
                    Text(
                        text = stringResource(
                            R.string.dashboard_greeting,
                            user?.fullName ?: stringResource(R.string.dashboard_default_user)
                        ),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                    Text(
                        text = stringResource(
                            R.string.dashboard_role_info,
                            user?.role ?: stringResource(R.string.placeholder_dash),
                            user?.email ?: stringResource(R.string.placeholder_dash)
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))
                    FilledTonalButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.heightIn(min = dimensionResource(R.dimen.min_touch_target))
                    ) {
                        Text(stringResource(R.string.btn_manage_profile))
                    }
                }
            }

            if (user?.role == "ADMIN") {
                Text(
                    text = stringResource(R.string.dashboard_admin_section),
                    style = MaterialTheme.typography.titleMedium
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_users_title),
                    subtitle = stringResource(R.string.menu_users_subtitle),
                    onClick = onOpenUsers
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_genres_title),
                    subtitle = stringResource(R.string.menu_genres_subtitle),
                    onClick = onOpenGenres
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_games_title),
                    subtitle = stringResource(R.string.menu_games_subtitle),
                    onClick = onOpenGames
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_moderation_title),
                    subtitle = stringResource(R.string.menu_moderation_subtitle)
                )
            } else {
                Text(
                    text = stringResource(R.string.dashboard_gamer_section),
                    style = MaterialTheme.typography.titleMedium
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_genre_gamer_title),
                    subtitle = stringResource(R.string.menu_genre_gamer_subtitle),
                    onClick = onOpenGenres
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_game_gamer_title),
                    subtitle = stringResource(R.string.menu_game_gamer_subtitle),
                    onClick = onOpenGames
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_journals_title),
                    subtitle = stringResource(R.string.menu_journals_subtitle)
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_local_files_title),
                    subtitle = stringResource(R.string.menu_local_files_subtitle)
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))

            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.button_height))
            ) {
                Text(stringResource(R.string.btn_logout_full))
            }
        }
    }
}

@Composable
private fun RoleMenuCard(
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_card_item))) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}