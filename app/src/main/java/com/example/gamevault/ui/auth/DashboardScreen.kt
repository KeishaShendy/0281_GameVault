package com.example.gamevault.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.gamevault.R
import com.example.gamevault.ui.components.ConfirmDialog
import com.example.gamevault.ui.components.MenuIconBox
import com.example.gamevault.ui.components.StatusPillBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: AuthViewModel,
    onOpenProfile: () -> Unit,
    onOpenUsers: () -> Unit,
    onOpenGenres: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenJournals: () -> Unit,
    onOpenLocalFiles: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val user = uiState.currentUser
    val isAdmin = user?.role == "ADMIN"
    val isGamer = user?.role == "GAMER"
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

    val backgroundColor = colorResource(R.color.gv_bg)
    val whiteColor = colorResource(R.color.gv_white)

    Scaffold(
        containerColor = backgroundColor,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = backgroundColor
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                    ) {
                        Box(
                            modifier = Modifier
                                .size(dimensionResource(R.dimen.gv_logo_box))
                                .clip(RoundedCornerShape(dimensionResource(R.dimen.gv_radius_xs)))
                                .background(colorResource(R.color.gv_primary)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = null,
                                tint = whiteColor,
                                modifier = Modifier.size(dimensionResource(R.dimen.gv_icon_logo))
                            )
                        }
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = colorResource(R.color.gv_text_primary)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenProfile) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = stringResource(R.string.btn_profile_short),
                            tint = colorResource(R.color.gv_primary)
                        )
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = stringResource(R.string.btn_logout_short),
                            tint = colorResource(R.color.gv_error)
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (isAdmin || isGamer) {
                NavigationBar(
                    containerColor = colorResource(R.color.gv_surface)
                ) {
                    NavigationBarItem(
                        selected = true,
                        onClick = {},
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = stringResource(R.string.nav_dashboard)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_dashboard)) }
                    )
                    if (isAdmin) {
                        NavigationBarItem(
                            selected = false,
                            onClick = onOpenUsers,
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Group,
                                    contentDescription = stringResource(R.string.nav_users)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_users)) }
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = onOpenGames,
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = stringResource(R.string.nav_games)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_games)) }
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = onOpenProfile,
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = stringResource(R.string.nav_profile)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_profile)) }
                        )
                    } else {
                        NavigationBarItem(
                            selected = false,
                            onClick = onOpenGames,
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = stringResource(R.string.nav_games)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_games)) }
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = onOpenJournals,
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = stringResource(R.string.nav_journals)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_journals)) }
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = onOpenLocalFiles,
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Description,
                                    contentDescription = stringResource(R.string.nav_local_files)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_local_files)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = dimensionResource(R.dimen.padding_screen))
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
        ) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))

            Card(
                shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_xl)),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = dimensionResource(R.dimen.gv_elevation_hero)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    colorResource(R.color.gv_hero_start),
                                    colorResource(R.color.gv_hero_mid),
                                    colorResource(R.color.gv_hero_end)
                                )
                            )
                        )
                        .padding(dimensionResource(R.dimen.padding_card))
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPillBadge(
                                text = user?.role ?: stringResource(R.string.placeholder_dash),
                                containerColor = colorResource(R.color.gv_white_alpha_20),
                                contentColor = whiteColor
                            )
                            Box(
                                modifier = Modifier
                                    .size(dimensionResource(R.dimen.gv_hero_badge_box))
                                    .clip(CircleShape)
                                    .background(colorResource(R.color.gv_white_alpha_16)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isAdmin) Icons.Rounded.Shield else Icons.Rounded.SportsEsports,
                                    contentDescription = null,
                                    tint = whiteColor,
                                    modifier = Modifier.size(dimensionResource(R.dimen.gv_icon_hero))
                                )
                            }
                        }

                        Text(
                            text = stringResource(
                                R.string.dashboard_greeting,
                                user?.fullName ?: stringResource(R.string.dashboard_default_user)
                            ),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = whiteColor
                        )
                        Text(
                            text = stringResource(
                                R.string.dashboard_role_info,
                                user?.role ?: stringResource(R.string.placeholder_dash),
                                user?.email ?: stringResource(R.string.placeholder_dash)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.gv_white_alpha_88)
                        )

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))

                        Button(
                            onClick = onOpenProfile,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_sm)),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = whiteColor,
                                contentColor = colorResource(R.color.gv_hero_start)
                            ),
                            modifier = Modifier.heightIn(min = dimensionResource(R.dimen.min_touch_target))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(R.dimen.gv_icon_sm))
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                            Text(
                                text = stringResource(R.string.btn_manage_profile),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (isAdmin) {
                Text(
                    text = stringResource(R.string.dashboard_admin_section),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.gv_text_primary),
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_xs))
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_users_title),
                    subtitle = stringResource(R.string.menu_users_subtitle),
                    icon = Icons.Rounded.Group,
                    accentColor = colorResource(R.color.gv_accent_users),
                    accentContainerColor = colorResource(R.color.gv_accent_users_bg),
                    onClick = onOpenUsers
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_genres_title),
                    subtitle = stringResource(R.string.menu_genres_subtitle),
                    icon = Icons.Rounded.Category,
                    accentColor = colorResource(R.color.gv_accent_genres),
                    accentContainerColor = colorResource(R.color.gv_accent_genres_bg),
                    onClick = onOpenGenres
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_games_title),
                    subtitle = stringResource(R.string.menu_games_subtitle),
                    icon = Icons.Rounded.SportsEsports,
                    accentColor = colorResource(R.color.gv_accent_games),
                    accentContainerColor = colorResource(R.color.gv_accent_games_bg),
                    onClick = onOpenGames
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_moderation_title),
                    subtitle = stringResource(R.string.menu_moderation_subtitle),
                    icon = Icons.Rounded.AutoStories,
                    accentColor = colorResource(R.color.gv_accent_journals),
                    accentContainerColor = colorResource(R.color.gv_accent_journals_bg),
                    onClick = onOpenJournals
                )
            } else if (isGamer) {
                Text(
                    text = stringResource(R.string.dashboard_gamer_section),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.gv_text_primary),
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.spacing_xs))
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_genre_gamer_title),
                    subtitle = stringResource(R.string.menu_genre_gamer_subtitle),
                    icon = Icons.Rounded.Category,
                    accentColor = colorResource(R.color.gv_accent_genres),
                    accentContainerColor = colorResource(R.color.gv_accent_genres_bg),
                    onClick = onOpenGenres
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_game_gamer_title),
                    subtitle = stringResource(R.string.menu_game_gamer_subtitle),
                    icon = Icons.Rounded.SportsEsports,
                    accentColor = colorResource(R.color.gv_accent_games),
                    accentContainerColor = colorResource(R.color.gv_accent_games_bg),
                    onClick = onOpenGames
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_journals_title),
                    subtitle = stringResource(R.string.menu_journals_subtitle),
                    icon = Icons.Rounded.AutoStories,
                    accentColor = colorResource(R.color.gv_accent_journals),
                    accentContainerColor = colorResource(R.color.gv_accent_journals_bg),
                    onClick = onOpenJournals
                )
                RoleMenuCard(
                    title = stringResource(R.string.menu_local_files_title),
                    subtitle = stringResource(R.string.menu_local_files_subtitle),
                    icon = Icons.Rounded.Description,
                    accentColor = colorResource(R.color.gv_accent_local_files),
                    accentContainerColor = colorResource(R.color.gv_accent_local_files_bg),
                    onClick = onOpenLocalFiles
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))

            OutlinedButton(
                onClick = { showLogoutDialog = true },
                shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_md)),
                border = BorderStroke(
                    width = dimensionResource(R.dimen.gv_border_thin),
                    color = colorResource(R.color.gv_error_border)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = colorResource(R.color.gv_error)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.button_height))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(dimensionResource(R.dimen.gv_icon_sm))
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                Text(stringResource(R.string.btn_logout_full))
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_lg)))
        }
    }
}

@Composable
private fun RoleMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    accentContainerColor: Color,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_lg)),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.gv_surface)),
        border = BorderStroke(
            width = dimensionResource(R.dimen.gv_border_thin),
            color = colorResource(R.color.gv_outline_soft)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.gv_elevation_card)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_card_item)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
        ) {
            MenuIconBox(
                icon = icon,
                tint = accentColor,
                containerColor = accentContainerColor
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.gv_text_primary)
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.gv_text_secondary)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colorResource(R.color.gv_text_secondary)
            )
        }
    }
}