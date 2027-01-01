package com.example.gamevault.ui.users

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.gamevault.R
import com.example.gamevault.data.remote.UserDto
import com.example.gamevault.ui.components.AppSearchBar
import com.example.gamevault.ui.components.ConfirmDialog
import com.example.gamevault.ui.components.EmptyStateView
import com.example.gamevault.ui.components.ErrorStateView
import com.example.gamevault.ui.components.LoadingStateView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserListScreen(
    viewModel: UserViewModel,
    currentUserId: Int,
    onNavigateBack: () -> Unit,
    onOpenDetail: (Int) -> Unit,
    onOpenAdd: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var userToDelete by remember { mutableStateOf<UserDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadUsers()
    }

    if (userToDelete != null) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_user_title),
            message = stringResource(R.string.dialog_delete_user_message, userToDelete!!.fullName),
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                val targetId = userToDelete!!.id
                userToDelete = null
                viewModel.deleteUser(targetId)
            },
            onDismiss = { userToDelete = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.users_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_to_dashboard)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                viewModel.clearMessages()
                onOpenAdd()
            }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.cd_add)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = dimensionResource(R.dimen.padding_screen))
        ) {
            AppSearchBar(
                query = state.searchQuery,
                onQueryChange = { viewModel.loadUsers(it.take(100)) },
                placeholder = stringResource(R.string.users_search_placeholder)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))

            if (state.actionMessage != null) {
                Text(
                    text = state.actionMessage!!,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_sm))
                )
            }
            if (state.errorMessage != null && state.users.isNotEmpty()) {
                Text(
                    text = state.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_sm))
                )
            }

            when {
                state.isLoading -> LoadingStateView()
                state.errorMessage != null && state.users.isEmpty() -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadUsers() }
                )
                state.users.isEmpty() -> EmptyStateView(
                    title = stringResource(R.string.users_empty_title),
                    subtitle = stringResource(R.string.users_empty_subtitle)
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm)),
                    contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.fab_bottom_padding))
                ) {
                    items(state.users, key = { it.id }) { item ->
                        val isSelf = item.id == currentUserId
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDetail(item.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.padding_card_item)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.fullName,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "@${item.username} • ${item.email}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                                    Text(
                                        text = if (isSelf) {
                                            "${item.role} (${stringResource(R.string.user_self_badge)})"
                                        } else {
                                            item.role
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (!isSelf) {
                                    IconButton(
                                        enabled = !state.isSubmitting,
                                        onClick = { userToDelete = item }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = stringResource(R.string.cd_delete),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailScreen(
    viewModel: UserViewModel,
    userId: Int,
    currentUserId: Int,
    onNavigateBack: () -> Unit,
    onOpenEdit: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(userId) {
        viewModel.loadUserDetail(userId)
    }

    val user = state.selectedUser
    val isSelf = user?.id == currentUserId

    if (showDeleteDialog && user != null) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_user_title),
            message = stringResource(R.string.dialog_delete_user_message, user.fullName),
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteUser(user.id) {
                    onNavigateBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.user_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_screen))
        ) {
            when {
                state.isLoading -> LoadingStateView()
                state.errorMessage != null && user == null -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadUserDetail(userId) }
                )
                user != null -> Column(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                ) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_card)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                        ) {
                            Text(text = user.fullName, style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "${stringResource(R.string.label_username)}: ${user.username}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "${stringResource(R.string.label_email)}: ${user.email}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = stringResource(R.string.profile_role_format, user.role),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (state.errorMessage != null) {
                        Text(
                            text = state.errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (isSelf) {
                        Text(
                            text = stringResource(R.string.user_self_delete_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        enabled = !state.isSubmitting,
                        onClick = {
                            viewModel.clearMessages()
                            onOpenEdit(user.id)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height))
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                        Text(stringResource(R.string.btn_edit))
                    }

                    if (!isSelf) {
                        OutlinedButton(
                            enabled = !state.isSubmitting,
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.button_height))
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                            Text(
                                text = stringResource(R.string.btn_delete),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserFormScreen(
    viewModel: UserViewModel,
    editUserId: Int?,
    currentUserId: Int,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isEdit = editUserId != null
    val isEditingSelf = isEdit && editUserId == currentUserId

    LaunchedEffect(editUserId) {
        if (editUserId != null) {
            viewModel.loadUserDetail(editUserId)
        }
    }

    val targetUser = if (isEdit) state.selectedUser else null

    var fullName by remember(targetUser?.id) { mutableStateOf(targetUser?.fullName ?: "") }
    var username by remember(targetUser?.id) { mutableStateOf(targetUser?.username ?: "") }
    var email by remember(targetUser?.id) { mutableStateOf(targetUser?.email ?: "") }
    var selectedRole by remember(targetUser?.id) { mutableStateOf(targetUser?.role ?: "GAMER") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEdit) R.string.user_edit_title else R.string.user_add_title
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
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
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it.take(100); viewModel.clearMessages() },
                enabled = !state.isSubmitting,
                label = { Text(stringResource(R.string.label_full_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it.take(50); viewModel.clearMessages() },
                enabled = !state.isSubmitting,
                label = { Text(stringResource(R.string.label_username)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it.take(100); viewModel.clearMessages() },
                enabled = !state.isSubmitting,
                label = { Text(stringResource(R.string.label_email)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(R.string.label_role),
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
                FilterChip(
                    selected = selectedRole == "GAMER",
                    onClick = { if (!isEditingSelf) selectedRole = "GAMER" },
                    enabled = !isEditingSelf && !state.isSubmitting,
                    label = { Text(stringResource(R.string.role_gamer)) }
                )
                FilterChip(
                    selected = selectedRole == "ADMIN",
                    onClick = { selectedRole = "ADMIN" },
                    enabled = !state.isSubmitting,
                    label = { Text(stringResource(R.string.role_admin)) }
                )
            }

            OutlinedTextField(
                value = password,
                onValueChange = { password = it.take(72); viewModel.clearMessages() },
                enabled = !state.isSubmitting,
                label = {
                    Text(
                        stringResource(
                            if (isEdit) R.string.label_new_password_optional else R.string.label_password_min8
                        )
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(
                        enabled = !state.isSubmitting,
                        onClick = { passwordVisible = !passwordVisible }
                    ) {
                        Text(
                            stringResource(
                                if (passwordVisible) R.string.btn_hide_password else R.string.btn_show_password
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    if (isEdit && editUserId != null) {
                        viewModel.updateUser(
                            userId = editUserId,
                            fullName = fullName,
                            username = username,
                            email = email,
                            role = selectedRole,
                            password = password,
                            onSuccess = onNavigateBack
                        )
                    } else {
                        viewModel.createUser(
                            fullName = fullName,
                            username = username,
                            email = email,
                            password = password,
                            role = selectedRole,
                            onSuccess = onNavigateBack
                        )
                    }
                },
                enabled = !state.isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.button_height))
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(dimensionResource(R.dimen.progress_size_small)),
                        strokeWidth = dimensionResource(R.dimen.progress_stroke_small),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(stringResource(R.string.btn_save))
                }
            }
        }
    }
}