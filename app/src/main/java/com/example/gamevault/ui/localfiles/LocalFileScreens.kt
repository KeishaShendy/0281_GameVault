package com.example.gamevault.ui.localfiles

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.gamevault.R
import com.example.gamevault.data.local.LocalRecapFile
import com.example.gamevault.ui.components.AppSearchBar
import com.example.gamevault.ui.components.ConfirmDialog
import com.example.gamevault.ui.components.EmptyStateView
import com.example.gamevault.ui.components.ErrorStateView
import com.example.gamevault.ui.components.LoadingStateView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ID_LOCALE: Locale = Locale.forLanguageTag("id-ID")

private fun formatFileSize(bytes: Long): String {
    return if (bytes < 1024L) {
        "$bytes B"
    } else {
        String.format(ID_LOCALE, "%.1f KB", bytes / 1024.0)
    }
}

private fun formatModifiedTime(millis: Long): String {
    return SimpleDateFormat("dd MMM yyyy, HH:mm", ID_LOCALE).format(Date(millis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalFileListScreen(
    viewModel: LocalFileViewModel,
    currentUserId: Int,
    onNavigateBack: () -> Unit,
    onOpenDetail: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var fileToDelete by remember { mutableStateOf<LocalRecapFile?>(null) }

    LaunchedEffect(currentUserId) {
        viewModel.loadFiles(currentUserId)
    }

    if (fileToDelete != null) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_local_file_title),
            message = stringResource(R.string.dialog_delete_local_file_message, fileToDelete!!.fileName),
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                val targetName = fileToDelete!!.fileName
                fileToDelete = null
                viewModel.deleteFile(currentUserId, targetName)
            },
            onDismiss = { fileToDelete = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.local_files_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_to_dashboard)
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
                .padding(horizontal = dimensionResource(R.dimen.padding_screen))
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.local_files_offline_banner),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_card_item))
                )
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))

            AppSearchBar(
                query = state.searchQuery,
                onQueryChange = { viewModel.loadFiles(currentUserId, it.take(100)) },
                placeholder = stringResource(R.string.local_files_search_placeholder)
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
            if (state.errorMessage != null && state.files.isNotEmpty()) {
                Text(
                    text = state.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_sm))
                )
            }

            when {
                state.isLoading -> LoadingStateView()
                state.errorMessage != null && state.files.isEmpty() -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadFiles(currentUserId) }
                )
                state.files.isEmpty() -> EmptyStateView(
                    title = stringResource(R.string.local_files_empty_title),
                    subtitle = stringResource(R.string.local_files_empty_subtitle)
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm)),
                    contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.spacing_lg))
                ) {
                    items(state.files, key = { it.fileName }) { file ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.clearMessages()
                                    onOpenDetail(file.fileName)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.padding_card_item)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_md)))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.fileName,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.local_file_meta_format,
                                            formatFileSize(file.sizeBytes),
                                            formatModifiedTime(file.lastModifiedMillis)
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    enabled = !state.isSubmitting,
                                    onClick = { fileToDelete = file }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalFileReaderEditScreen(
    viewModel: LocalFileViewModel,
    currentUserId: Int,
    initialFileName: String,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var activeOriginalName by remember(initialFileName) { mutableStateOf(initialFileName) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(currentUserId, initialFileName) {
        viewModel.loadFileDetail(currentUserId, initialFileName)
    }

    val detail = state.selectedFile
    var editedName by remember(detail?.fileName) { mutableStateOf(detail?.fileName ?: initialFileName) }
    var editedContent by remember(detail?.fileName, detail?.lastModifiedMillis) {
        mutableStateOf(detail?.content ?: "")
    }

    if (showDeleteDialog && detail != null) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_local_file_title),
            message = stringResource(R.string.dialog_delete_local_file_message, activeOriginalName),
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteFile(currentUserId, activeOriginalName) {
                    onNavigateBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.local_file_detail_title)) },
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
                state.errorMessage != null && detail == null -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadFileDetail(currentUserId, activeOriginalName) }
                )
                detail != null -> Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                ) {
                    Text(
                        text = stringResource(
                            R.string.local_file_meta_format,
                            formatFileSize(detail.sizeBytes),
                            formatModifiedTime(detail.lastModifiedMillis)
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { raw ->
                            editedName = raw.filter { ch ->
                                ch !in "/\\:*?\"<>|" && ch.code >= 32 && ch.code != 127
                            }.take(80)
                            viewModel.clearMessages()
                        },
                        enabled = !state.isSubmitting,
                        label = { Text(stringResource(R.string.label_local_file_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editedContent,
                        onValueChange = {
                            editedContent = it
                            viewModel.clearMessages()
                        },
                        enabled = !state.isSubmitting,
                        label = { Text(stringResource(R.string.label_local_file_content)) },
                        minLines = 10,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (state.actionMessage != null) {
                        Text(
                            text = state.actionMessage!!,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (state.errorMessage != null) {
                        Text(
                            text = state.errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = {
                            viewModel.updateFile(
                                userId = currentUserId,
                                originalFileName = activeOriginalName,
                                newFileName = editedName,
                                newContent = editedContent
                            ) { savedName ->
                                activeOriginalName = savedName
                                editedName = savedName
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
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                            Text(stringResource(R.string.btn_save_local_file))
                        }
                    }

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