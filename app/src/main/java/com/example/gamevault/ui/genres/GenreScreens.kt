package com.example.gamevault.ui.genres

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.example.gamevault.R
import com.example.gamevault.data.remote.GenreDto
import com.example.gamevault.ui.components.AppSearchBar
import com.example.gamevault.ui.components.ConfirmDialog
import com.example.gamevault.ui.components.EmptyStateView
import com.example.gamevault.ui.components.ErrorStateView
import com.example.gamevault.ui.components.LoadingStateView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenreListScreen(
    viewModel: GenreViewModel,
    isAdmin: Boolean,
    onNavigateBack: () -> Unit,
    onOpenDetail: (Int) -> Unit,
    onOpenAdd: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var genreToDelete by remember { mutableStateOf<GenreDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadGenres()
    }

    if (isAdmin && genreToDelete != null) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_genre_title),
            message = stringResource(R.string.dialog_delete_genre_message, genreToDelete!!.name),
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                val targetId = genreToDelete!!.id
                genreToDelete = null
                viewModel.deleteGenre(targetId)
            },
            onDismiss = { genreToDelete = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.genres_title)) },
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
            if (isAdmin) {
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
                onQueryChange = { viewModel.loadGenres(it) },
                placeholder = stringResource(R.string.genres_search_placeholder)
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
            if (state.errorMessage != null && state.genres.isNotEmpty()) {
                Text(
                    text = state.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_sm))
                )
            }

            when {
                state.isLoading -> LoadingStateView()
                state.errorMessage != null && state.genres.isEmpty() -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadGenres() }
                )
                state.genres.isEmpty() -> EmptyStateView(
                    title = stringResource(R.string.genres_empty_title),
                    subtitle = stringResource(R.string.genres_empty_subtitle)
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm)),
                    contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.fab_bottom_padding))
                ) {
                    items(state.genres, key = { it.id }) { genre ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDetail(genre.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.padding_card_item)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = genre.name,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                                    Text(
                                        text = genre.description
                                            ?: stringResource(R.string.genre_no_description),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                                if (isAdmin) {
                                    IconButton(onClick = { genreToDelete = genre }) {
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
fun GenreDetailScreen(
    viewModel: GenreViewModel,
    genreId: Int,
    isAdmin: Boolean,
    onNavigateBack: () -> Unit,
    onOpenEdit: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(genreId) {
        viewModel.loadGenreDetail(genreId)
    }

    val genre = state.selectedGenre

    if (isAdmin && showDeleteDialog && genre != null) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_genre_title),
            message = stringResource(R.string.dialog_delete_genre_message, genre.name),
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteGenre(genre.id) {
                    onNavigateBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.genre_detail_title)) },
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
                state.errorMessage != null && genre == null -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadGenreDetail(genreId) }
                )
                genre != null -> Column(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                ) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_card)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                        ) {
                            Text(text = genre.name, style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = genre.description ?: stringResource(R.string.genre_no_description),
                                style = MaterialTheme.typography.bodyMedium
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

                    if (isAdmin) {
                        Button(
                            onClick = {
                                viewModel.clearMessages()
                                onOpenEdit(genre.id)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.button_height))
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                            Text(stringResource(R.string.btn_edit))
                        }

                        OutlinedButton(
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
fun GenreFormScreen(
    viewModel: GenreViewModel,
    editGenreId: Int?,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isEdit = editGenreId != null

    LaunchedEffect(editGenreId) {
        if (editGenreId != null) {
            viewModel.loadGenreDetail(editGenreId)
        }
    }

    val targetGenre = if (isEdit) state.selectedGenre else null

    var name by remember(targetGenre?.id) { mutableStateOf(targetGenre?.name ?: "") }
    var description by remember(targetGenre?.id) { mutableStateOf(targetGenre?.description ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEdit) R.string.genre_edit_title else R.string.genre_add_title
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
                value = name,
                onValueChange = { name = it; viewModel.clearMessages() },
                label = { Text(stringResource(R.string.label_genre_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it; viewModel.clearMessages() },
                label = { Text(stringResource(R.string.label_genre_description)) },
                minLines = 3,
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
                    if (isEdit && editGenreId != null) {
                        viewModel.updateGenre(editGenreId, name, description, onNavigateBack)
                    } else {
                        viewModel.createGenre(name, description, onNavigateBack)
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