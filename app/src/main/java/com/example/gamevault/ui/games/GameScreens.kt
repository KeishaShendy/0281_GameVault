package com.example.gamevault.ui.games

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.gamevault.R
import com.example.gamevault.data.remote.GameDto
import com.example.gamevault.ui.components.AppSearchBar
import com.example.gamevault.ui.components.ConfirmDialog
import com.example.gamevault.ui.components.EmptyStateView
import com.example.gamevault.ui.components.ErrorStateView
import com.example.gamevault.ui.components.LoadingStateView
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameListScreen(
    viewModel: GameViewModel,
    isAdmin: Boolean,
    onNavigateBack: () -> Unit,
    onOpenDetail: (Int) -> Unit,
    onOpenAdd: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var gameToDelete by remember { mutableStateOf<GameDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadInitialData()
    }

    if (isAdmin && gameToDelete != null) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_game_title),
            message = stringResource(R.string.dialog_delete_game_message, gameToDelete!!.title),
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                val targetId = gameToDelete!!.id
                gameToDelete = null
                viewModel.deleteGame(targetId)
            },
            onDismiss = { gameToDelete = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.games_title)) },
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
                onQueryChange = { viewModel.loadGames(search = it) },
                placeholder = stringResource(R.string.games_search_placeholder)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))

            // FilterChip Genre horizontal (REQ-27)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm)),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = state.selectedGenreFilterId == null,
                        onClick = { viewModel.loadGames(genreId = null) },
                        label = { Text(stringResource(R.string.filter_all_genres)) }
                    )
                }
                items(state.genres, key = { it.id }) { genre ->
                    FilterChip(
                        selected = state.selectedGenreFilterId == genre.id,
                        onClick = {
                            val nextFilter = if (state.selectedGenreFilterId == genre.id) null else genre.id
                            viewModel.loadGames(genreId = nextFilter)
                        },
                        label = { Text(genre.name) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))

            if (state.actionMessage != null) {
                Text(
                    text = state.actionMessage!!,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_sm))
                )
            }
            if (state.errorMessage != null && state.games.isNotEmpty()) {
                Text(
                    text = state.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_sm))
                )
            }

            when {
                state.isLoading -> LoadingStateView()
                state.errorMessage != null && state.games.isEmpty() -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadGames() }
                )
                state.games.isEmpty() -> EmptyStateView(
                    title = stringResource(R.string.games_empty_title),
                    subtitle = stringResource(R.string.games_empty_subtitle)
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm)),
                    contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.fab_bottom_padding))
                ) {
                    items(state.games, key = { it.id }) { game ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDetail(game.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.padding_card_item)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = game.title,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                                    Text(
                                        text = stringResource(
                                            R.string.game_meta_format,
                                            game.genreName,
                                            game.platform,
                                            game.releaseYear
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = stringResource(R.string.game_developer_format, game.developer),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isAdmin) {
                                    IconButton(onClick = { gameToDelete = game }) {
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
fun GameDetailScreen(
    viewModel: GameViewModel,
    gameId: Int,
    isAdmin: Boolean,
    onNavigateBack: () -> Unit,
    onOpenEdit: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(gameId) {
        viewModel.loadGameDetail(gameId)
    }

    val game = state.selectedGame

    if (isAdmin && showDeleteDialog && game != null) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_game_title),
            message = stringResource(R.string.dialog_delete_game_message, game.title),
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteGame(game.id) {
                    onNavigateBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.game_detail_title)) },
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
                state.errorMessage != null && game == null -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadGameDetail(gameId) }
                )
                game != null -> Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                ) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_card)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                        ) {
                            Text(text = game.title, style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = stringResource(
                                    R.string.game_meta_format,
                                    game.genreName,
                                    game.platform,
                                    game.releaseYear
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.game_developer_format, game.developer),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            HorizontalDivider()
                            Text(
                                text = game.synopsis ?: stringResource(R.string.game_no_synopsis),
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
                                onOpenEdit(game.id)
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
fun GameFormScreen(
    viewModel: GameViewModel,
    editGameId: Int?,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isEdit = editGameId != null
    val maxYear = remember { Calendar.getInstance().get(Calendar.YEAR) + 1 }

    LaunchedEffect(editGameId) {
        viewModel.loadGenresList()
        if (editGameId != null) {
            viewModel.loadGameDetail(editGameId)
        }
    }

    val targetGame = if (isEdit) state.selectedGame else null

    var title by remember(targetGame?.id) { mutableStateOf(targetGame?.title ?: "") }
    var selectedGenreId by remember(targetGame?.id, state.genres) {
        mutableStateOf(targetGame?.genreId ?: state.genres.firstOrNull()?.id)
    }
    var genreMenuExpanded by remember { mutableStateOf(false) }
    var platform by remember(targetGame?.id) { mutableStateOf(targetGame?.platform ?: "") }
    var releaseYear by remember(targetGame?.id) {
        mutableStateOf(targetGame?.releaseYear?.toString() ?: "")
    }
    var developer by remember(targetGame?.id) { mutableStateOf(targetGame?.developer ?: "") }
    var synopsis by remember(targetGame?.id) { mutableStateOf(targetGame?.synopsis ?: "") }

    val selectedGenreName = state.genres.find { it.id == selectedGenreId }?.name ?: ""

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEdit) R.string.game_edit_title else R.string.game_add_title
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
                value = title,
                onValueChange = { title = it; viewModel.clearMessages() },
                label = { Text(stringResource(R.string.label_game_title)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Dropdown Pemilihan Genre
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedGenreName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.label_game_genre)) },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { genreMenuExpanded = true }
                )
                DropdownMenu(
                    expanded = genreMenuExpanded,
                    onDismissRequest = { genreMenuExpanded = false }
                ) {
                    state.genres.forEach { genre ->
                        DropdownMenuItem(
                            text = { Text(genre.name) },
                            onClick = {
                                selectedGenreId = genre.id
                                genreMenuExpanded = false
                                viewModel.clearMessages()
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = platform,
                onValueChange = { platform = it; viewModel.clearMessages() },
                label = { Text(stringResource(R.string.label_game_platform)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = releaseYear,
                onValueChange = { releaseYear = it; viewModel.clearMessages() },
                label = { Text(stringResource(R.string.label_game_release_year, maxYear)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = developer,
                onValueChange = { developer = it; viewModel.clearMessages() },
                label = { Text(stringResource(R.string.label_game_developer)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = synopsis,
                onValueChange = { synopsis = it; viewModel.clearMessages() },
                label = { Text(stringResource(R.string.label_game_synopsis)) },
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
                    viewModel.saveGame(
                        editGameId = editGameId,
                        genreId = selectedGenreId,
                        title = title,
                        platform = platform,
                        releaseYearText = releaseYear,
                        developer = developer,
                        synopsis = synopsis,
                        onSuccess = onNavigateBack
                    )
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