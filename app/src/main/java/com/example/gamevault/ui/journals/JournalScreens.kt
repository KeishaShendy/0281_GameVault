package com.example.gamevault.ui.journals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.example.gamevault.R
import com.example.gamevault.data.remote.JournalDto
import com.example.gamevault.ui.components.AppSearchBar
import com.example.gamevault.ui.components.ConfirmDialog
import com.example.gamevault.ui.components.EmptyStateView
import com.example.gamevault.ui.components.ErrorStateView
import com.example.gamevault.ui.components.LoadingStateView
import com.example.gamevault.utils.InputValidator
import com.example.gamevault.utils.JournalValidator
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.round

private val MINUTE_STEPS = listOf(0, 6, 12, 18, 24, 30, 36, 42, 48, 54)

private fun parseDurationParts(raw: String): Pair<Int, Int> {
    val normalized = raw.trim().replace(',', '.')
    val parsed = normalized.toDoubleOrNull() ?: return 0 to 0
    val totalTenths = round(parsed * 10.0).toLong().coerceIn(0L, 999999L)
    val hours = (totalTenths / 10L).toInt()
    val minutes = (totalTenths % 10L).toInt() * 6
    return hours to minutes
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalListScreen(
    viewModel: JournalViewModel,
    isAdmin: Boolean,
    currentUserId: Int,
    currentUserName: String,
    onNavigateBack: () -> Unit,
    onOpenDetail: (Int) -> Unit,
    onOpenAdd: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var journalToDelete by remember { mutableStateOf<JournalDto?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }
    var exportFileName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadJournals()
    }

    if (journalToDelete != null) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_journal_title),
            message = stringResource(R.string.dialog_delete_journal_message, journalToDelete!!.entryTitle),
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                val targetId = journalToDelete!!.id
                journalToDelete = null
                viewModel.deleteJournal(targetId)
            },
            onDismiss = { journalToDelete = null }
        )
    }

    if (!isAdmin && showExportDialog) {
        AlertDialog(
            onDismissRequest = { if (!state.isSubmitting) showExportDialog = false },
            title = { Text(stringResource(R.string.dialog_export_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
                    Text(
                        text = stringResource(R.string.dialog_export_subtitle),
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = exportFileName,
                        onValueChange = { raw ->
                            exportFileName = raw.filter { ch ->
                                ch !in "/\\:*?\"<>|" && ch.code >= 32 && ch.code != 127
                            }.take(76)
                            viewModel.clearMessages()
                        },
                        enabled = !state.isSubmitting,
                        label = { Text(stringResource(R.string.label_export_filename)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (state.errorMessage != null) {
                        Text(
                            text = state.errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.exportCurrentJournalsToLocalFile(
                            userId = currentUserId,
                            gamerDisplayName = currentUserName,
                            rawFileName = exportFileName
                        ) {
                            exportFileName = ""
                            showExportDialog = false
                        }
                    },
                    enabled = !state.isSubmitting
                ) {
                    Text(stringResource(R.string.btn_export_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !state.isSubmitting,
                    onClick = {
                        viewModel.clearMessages()
                        showExportDialog = false
                    }
                ) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isAdmin) R.string.journals_title_admin else R.string.journals_title_gamer
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_to_dashboard)
                        )
                    }
                },
                actions = {
                    if (!isAdmin) {
                        TextButton(onClick = {
                            viewModel.clearMessages()
                            exportFileName = context.getString(
                                R.string.export_filename_prefix,
                                JournalValidator.todayIsoString()
                            )
                            showExportDialog = true
                        }) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = stringResource(R.string.cd_export_recap)
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                            Text(stringResource(R.string.btn_export_recap))
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (!isAdmin) {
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
                onQueryChange = { viewModel.loadJournals(search = it.take(100)) },
                placeholder = stringResource(R.string.journals_search_placeholder)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm)),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = state.selectedStatusFilter == null,
                        onClick = { viewModel.loadJournals(status = null) },
                        label = { Text(stringResource(R.string.filter_all_statuses)) }
                    )
                }
                items(JournalValidator.VALID_STATUSES) { status ->
                    FilterChip(
                        selected = state.selectedStatusFilter == status,
                        onClick = {
                            val next = if (state.selectedStatusFilter == status) null else status
                            viewModel.loadJournals(status = next)
                        },
                        label = { Text(status) }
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
            if (state.errorMessage != null && !showExportDialog && state.journals.isNotEmpty()) {
                Text(
                    text = state.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = dimensionResource(R.dimen.spacing_sm))
                )
            }

            when {
                state.isLoading -> LoadingStateView()
                state.errorMessage != null && state.journals.isEmpty() -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadJournals() }
                )
                state.journals.isEmpty() -> EmptyStateView(
                    title = stringResource(R.string.journals_empty_title),
                    subtitle = stringResource(R.string.journals_empty_subtitle)
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm)),
                    contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.fab_bottom_padding))
                ) {
                    items(state.journals, key = { it.id }) { journal ->
                        val canDelete = isAdmin || journal.userId == currentUserId
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDetail(journal.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.padding_card_item)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = journal.entryTitle,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = if (!journal.gamePlatform.isNullOrBlank()) {
                                            stringResource(
                                                R.string.journal_game_platform_format,
                                                journal.gameTitle,
                                                journal.gamePlatform
                                            )
                                        } else {
                                            journal.gameTitle
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (isAdmin && !journal.authorName.isNullOrBlank()) {
                                        Text(
                                            text = stringResource(
                                                R.string.journal_author_format,
                                                journal.authorName,
                                                journal.authorUsername ?: stringResource(R.string.placeholder_dash)
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                                    Text(
                                        text = stringResource(
                                            R.string.journal_meta_format,
                                            journal.rating,
                                            journal.playStatus,
                                            journal.playHours
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = stringResource(R.string.journal_date_format, journal.playedDate),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (canDelete) {
                                    IconButton(
                                        enabled = !state.isSubmitting,
                                        onClick = { journalToDelete = journal }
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
fun JournalDetailScreen(
    viewModel: JournalViewModel,
    journalId: Int,
    isAdmin: Boolean,
    currentUserId: Int,
    onNavigateBack: () -> Unit,
    onOpenEdit: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(journalId) {
        viewModel.loadJournalDetail(journalId)
    }

    val journal = state.selectedJournal
    val canEdit = journal != null && !isAdmin && journal.userId == currentUserId
    val canDelete = journal != null && (isAdmin || journal.userId == currentUserId)

    if (canDelete && showDeleteDialog && journal != null) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_delete_journal_title),
            message = stringResource(R.string.dialog_delete_journal_message, journal.entryTitle),
            confirmText = stringResource(R.string.btn_delete),
            isDestructive = true,
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteJournal(journal.id) {
                    onNavigateBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.journal_detail_title)) },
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
                state.errorMessage != null && journal == null -> ErrorStateView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadJournalDetail(journalId) }
                )
                journal != null -> Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                ) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_card)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                        ) {
                            Text(text = journal.entryTitle, style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = if (!journal.gamePlatform.isNullOrBlank()) {
                                    stringResource(
                                        R.string.journal_game_platform_format,
                                        journal.gameTitle,
                                        journal.gamePlatform
                                    )
                                } else {
                                    journal.gameTitle
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (!journal.authorName.isNullOrBlank()) {
                                Text(
                                    text = stringResource(
                                        R.string.journal_author_format,
                                        journal.authorName,
                                        journal.authorUsername ?: stringResource(R.string.placeholder_dash)
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Text(
                                text = stringResource(
                                    R.string.journal_meta_format,
                                    journal.rating,
                                    journal.playStatus,
                                    journal.playHours
                                ),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = stringResource(R.string.journal_date_format, journal.playedDate),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider()
                            Text(
                                text = journal.reviewContent,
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

                    if (canEdit) {
                        Button(
                            enabled = !state.isSubmitting,
                            onClick = {
                                viewModel.clearMessages()
                                onOpenEdit(journal.id)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.button_height))
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                            Text(stringResource(R.string.btn_edit))
                        }
                    }

                    if (canDelete) {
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
fun JournalFormScreen(
    viewModel: JournalViewModel,
    editJournalId: Int?,
    isAdmin: Boolean,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isEdit = editJournalId != null

    LaunchedEffect(editJournalId) {
        viewModel.loadGamesForForm()
        if (editJournalId != null) {
            viewModel.loadJournalDetail(editJournalId)
        }
    }

    val targetJournal = if (isEdit) state.selectedJournal else null

    var selectedGameId by remember(targetJournal?.id) {
        mutableStateOf(targetJournal?.gameId)
    }
    LaunchedEffect(state.games, targetJournal?.id) {
        if (selectedGameId == null && state.games.isNotEmpty()) {
            selectedGameId = targetJournal?.gameId ?: state.games.firstOrNull()?.id
        }
    }

    var gameMenuExpanded by remember { mutableStateOf(false) }
    var entryTitle by remember(targetJournal?.id) { mutableStateOf(targetJournal?.entryTitle ?: "") }
    var rating by remember(targetJournal?.id) { mutableStateOf(targetJournal?.rating ?: 5) }
    var playStatus by remember(targetJournal?.id) { mutableStateOf(targetJournal?.playStatus ?: "PLAYING") }
    var playHoursText by remember(targetJournal?.id) {
        mutableStateOf(targetJournal?.playHours?.toString() ?: "0.0")
    }
    var playedDate by remember(targetJournal?.id) {
        mutableStateOf(targetJournal?.playedDate ?: JournalValidator.todayIsoString())
    }
    var reviewContent by remember(targetJournal?.id) {
        mutableStateOf(targetJournal?.reviewContent ?: "")
    }

    val selectedGameLabel = state.games.find { it.id == selectedGameId }?.let {
        stringResource(R.string.journal_game_platform_format, it.title, it.platform)
    } ?: targetJournal?.gameTitle ?: ""
    val canChangeGame = !state.isSubmitting && !isEdit

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEdit) R.string.journal_edit_title else R.string.journal_add_title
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
        if (isAdmin) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(dimensionResource(R.dimen.padding_screen))
            ) {
                ErrorStateView(
                    message = stringResource(R.string.err_journal_gamer_only),
                    onRetry = onNavigateBack
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_screen))
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedGameLabel,
                    onValueChange = {},
                    readOnly = true,
                    enabled = canChangeGame,
                    label = { Text(stringResource(R.string.label_journal_game)) },
                    supportingText = if (isEdit) {
                        { Text(stringResource(R.string.note_journal_game_locked)) }
                    } else {
                        null
                    },
                    trailingIcon = {
                        if (!isEdit) {
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (canChangeGame) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { gameMenuExpanded = true }
                    )
                }
                DropdownMenu(
                    expanded = gameMenuExpanded,
                    onDismissRequest = { gameMenuExpanded = false }
                ) {
                    state.games.forEach { game ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(
                                        R.string.journal_game_platform_format,
                                        game.title,
                                        game.platform
                                    )
                                )
                            },
                            onClick = {
                                selectedGameId = game.id
                                gameMenuExpanded = false
                                viewModel.clearMessages()
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = entryTitle,
                onValueChange = {
                    entryTitle = InputValidator.filterJournalTitleInput(it)
                    viewModel.clearMessages()
                },
                enabled = !state.isSubmitting,
                label = { Text(stringResource(R.string.label_journal_title)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(R.string.label_journal_rating),
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
                (1..5).forEach { value ->
                    FilterChip(
                        selected = rating == value,
                        enabled = !state.isSubmitting,
                        onClick = { rating = value; viewModel.clearMessages() },
                        label = { Text("$value★") }
                    )
                }
            }

            Text(
                text = stringResource(R.string.label_journal_status),
                style = MaterialTheme.typography.labelLarge
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
                items(JournalValidator.VALID_STATUSES) { status ->
                    FilterChip(
                        selected = playStatus == status,
                        enabled = !state.isSubmitting,
                        onClick = { playStatus = status; viewModel.clearMessages() },
                        label = { Text(status) }
                    )
                }
            }

            PlayDurationPickerField(
                playHoursText = playHoursText,
                onDurationSelected = {
                    playHoursText = it
                    viewModel.clearMessages()
                },
                enabled = !state.isSubmitting
            )

            JournalDatePickerField(
                selectedDate = playedDate,
                onDateSelected = {
                    playedDate = it
                    viewModel.clearMessages()
                },
                enabled = !state.isSubmitting
            )

            OutlinedTextField(
                value = reviewContent,
                onValueChange = {
                    reviewContent = InputValidator.filterSafeProseInput(it, 5000)
                    viewModel.clearMessages()
                },
                enabled = !state.isSubmitting,
                label = { Text(stringResource(R.string.label_journal_review)) },
                minLines = 4,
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
                    viewModel.saveJournal(
                        editJournalId = editJournalId,
                        gameId = selectedGameId,
                        entryTitle = entryTitle,
                        reviewContent = reviewContent,
                        rating = rating,
                        playStatus = playStatus,
                        playHoursText = playHoursText,
                        playedDate = playedDate,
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

@Composable
fun PlayDurationPickerField(
    playHoursText: String,
    onDurationSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var showDurationPicker by remember { mutableStateOf(false) }
    val (displayHours, displayMinutes) = remember(playHoursText) {
        parseDurationParts(playHoursText)
    }
    val displayDecimal = remember(displayHours, displayMinutes) {
        "$displayHours.${displayMinutes / 6}"
    }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = stringResource(R.string.duration_display_format, displayHours, displayMinutes),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.label_journal_hours)) },
            supportingText = {
                Text(stringResource(R.string.duration_supporting_format, displayDecimal))
            },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = stringResource(R.string.label_journal_hours),
                    tint = colorResource(R.color.gv_primary)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_md)),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colorResource(R.color.gv_primary),
                unfocusedBorderColor = colorResource(R.color.gv_outline),
                focusedContainerColor = colorResource(R.color.gv_surface),
                unfocusedContainerColor = colorResource(R.color.gv_surface),
                focusedTextColor = colorResource(R.color.gv_text_primary),
                unfocusedTextColor = colorResource(R.color.gv_text_primary)
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(onClick = { showDurationPicker = true })
            )
        }
    }

    if (showDurationPicker) {
        var hoursText by remember(playHoursText) { mutableStateOf(displayHours.toString()) }
        var selectedMinutes by remember(playHoursText) { mutableStateOf(displayMinutes) }

        val parsedHours = hoursText.toIntOrNull()
        val isHoursValid = parsedHours != null && parsedHours in 0..99999
        val previewHours = parsedHours ?: 0
        val previewDecimal = "$previewHours.${selectedMinutes / 6}"

        AlertDialog(
            onDismissRequest = { showDurationPicker = false },
            containerColor = colorResource(R.color.gv_surface),
            shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_xl)),
            title = {
                Text(
                    text = stringResource(R.string.dialog_duration_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.gv_text_primary)
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                ) {
                    Text(
                        text = stringResource(R.string.label_duration_hours_range),
                        style = MaterialTheme.typography.labelLarge,
                        color = colorResource(R.color.gv_text_primary)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            onClick = {
                                val next = (previewHours - 1).coerceAtLeast(0)
                                hoursText = next.toString()
                            },
                            enabled = previewHours > 0,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_sm)),
                            color = colorResource(R.color.gv_surface),
                            border = BorderStroke(
                                width = dimensionResource(R.dimen.gv_border_thin),
                                color = colorResource(R.color.gv_outline)
                            ),
                            modifier = Modifier.size(dimensionResource(R.dimen.min_touch_target))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = stringResource(R.string.cd_decrease_hour),
                                    tint = colorResource(R.color.gv_primary)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = hoursText,
                            onValueChange = { raw ->
                                val digitsOnly = raw.filter { it in '0'..'9' }.take(5)
                                hoursText = if (digitsOnly.length > 1) {
                                    digitsOnly.trimStart('0').ifEmpty { "0" }
                                } else {
                                    digitsOnly
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_sm)),
                            modifier = Modifier.weight(1f)
                        )

                        Surface(
                            onClick = {
                                val next = (previewHours + 1).coerceAtMost(99999)
                                hoursText = next.toString()
                            },
                            enabled = previewHours < 99999,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_sm)),
                            color = colorResource(R.color.gv_surface),
                            border = BorderStroke(
                                width = dimensionResource(R.dimen.gv_border_thin),
                                color = colorResource(R.color.gv_outline)
                            ),
                            modifier = Modifier.size(dimensionResource(R.dimen.min_touch_target))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = stringResource(R.string.cd_increase_hour),
                                    tint = colorResource(R.color.gv_primary)
                                )
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.label_duration_minutes_step),
                        style = MaterialTheme.typography.labelLarge,
                        color = colorResource(R.color.gv_text_primary)
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                    ) {
                        MINUTE_STEPS.chunked(5).forEach { rowMinutes ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rowMinutes.forEach { minute ->
                                    val isSelected = selectedMinutes == minute
                                    Surface(
                                        onClick = { selectedMinutes = minute },
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_sm)),
                                        color = if (isSelected) {
                                            colorResource(R.color.gv_primary)
                                        } else {
                                            colorResource(R.color.gv_surface)
                                        },
                                        border = BorderStroke(
                                            width = dimensionResource(R.dimen.gv_border_thin),
                                            color = if (isSelected) {
                                                colorResource(R.color.gv_primary)
                                            } else {
                                                colorResource(R.color.gv_outline)
                                            }
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = dimensionResource(R.dimen.min_touch_target))
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = minute.toString().padStart(2, '0'),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) {
                                                    colorResource(R.color.gv_white)
                                                } else {
                                                    colorResource(R.color.gv_text_primary)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_sm)),
                        color = colorResource(R.color.gv_surface),
                        border = BorderStroke(
                            width = dimensionResource(R.dimen.gv_border_thin),
                            color = colorResource(R.color.gv_outline)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(
                                R.string.duration_preview_format,
                                previewDecimal,
                                previewHours,
                                selectedMinutes
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.gv_primary),
                            modifier = Modifier.padding(dimensionResource(R.dimen.spacing_sm))
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = isHoursValid,
                    onClick = {
                        onDurationSelected(previewDecimal)
                        showDurationPicker = false
                    }
                ) {
                    Text(
                        text = stringResource(R.string.btn_save),
                        color = colorResource(R.color.gv_primary)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDurationPicker = false }) {
                    Text(
                        text = stringResource(R.string.btn_cancel),
                        color = colorResource(R.color.gv_text_secondary)
                    )
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalDatePickerField(
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val todayLocal = remember(showDatePicker) { LocalDate.now() }
    val dateFormatter = remember { DateTimeFormatter.ISO_LOCAL_DATE }
    val minDateUtcMillis = remember {
        LocalDate.of(1970, 1, 1)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }
    val todayUtcMillis = remember(todayLocal) {
        todayLocal
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedDate,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.label_journal_date)) },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Rounded.DateRange,
                    contentDescription = stringResource(R.string.label_journal_date),
                    tint = colorResource(R.color.gv_primary)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(dimensionResource(R.dimen.gv_radius_md)),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colorResource(R.color.gv_primary),
                unfocusedBorderColor = colorResource(R.color.gv_outline),
                focusedContainerColor = colorResource(R.color.gv_surface),
                unfocusedContainerColor = colorResource(R.color.gv_surface),
                focusedTextColor = colorResource(R.color.gv_text_primary),
                unfocusedTextColor = colorResource(R.color.gv_text_primary)
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(onClick = { showDatePicker = true })
            )
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(selectedDate, minDateUtcMillis, todayUtcMillis) {
            try {
                LocalDate.parse(selectedDate.trim(), dateFormatter)
                    .atStartOfDay(ZoneOffset.UTC)
                    .toInstant()
                    .toEpochMilli()
                    .coerceIn(minDateUtcMillis, todayUtcMillis)
            } catch (_: Exception) {
                todayUtcMillis
            }
        }

        val selectableDates = remember(minDateUtcMillis, todayUtcMillis, todayLocal) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis in minDateUtcMillis..todayUtcMillis
                }

                override fun isSelectableYear(year: Int): Boolean {
                    return year in 1970..todayLocal.year
                }
            }
        }

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            initialDisplayedMonthMillis = initialMillis,
            yearRange = 1970..todayLocal.year,
            selectableDates = selectableDates
        )

        val isCurrentSelectionValid = datePickerState.selectedDateMillis?.let {
            it in minDateUtcMillis..todayUtcMillis
        } == true

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            colors = DatePickerDefaults.colors(
                containerColor = colorResource(R.color.gv_surface)
            ),
            confirmButton = {
                TextButton(
                    enabled = isCurrentSelectionValid,
                    onClick = {
                        val pickedMillis = datePickerState.selectedDateMillis
                        if (pickedMillis != null && pickedMillis in minDateUtcMillis..todayUtcMillis) {
                            val formatted = Instant.ofEpochMilli(pickedMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .format(dateFormatter)
                            onDateSelected(formatted)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(
                        text = stringResource(R.string.btn_save),
                        color = colorResource(R.color.gv_primary)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(
                        text = stringResource(R.string.btn_cancel),
                        color = colorResource(R.color.gv_text_secondary)
                    )
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false,
                colors = DatePickerDefaults.colors(
                    containerColor = colorResource(R.color.gv_surface),
                    selectedDayContainerColor = colorResource(R.color.gv_primary),
                    selectedDayContentColor = colorResource(R.color.gv_white),
                    todayDateBorderColor = colorResource(R.color.gv_primary),
                    todayContentColor = colorResource(R.color.gv_primary),
                    selectedYearContainerColor = colorResource(R.color.gv_primary),
                    selectedYearContentColor = colorResource(R.color.gv_white)
                )
            )
        }
    }
}