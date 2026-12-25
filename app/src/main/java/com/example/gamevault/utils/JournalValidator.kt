package com.example.gamevault.utils

import android.content.Context
import com.example.gamevault.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

data class ValidatedJournalInput(
    val gameId: Int,
    val entryTitle: String,
    val reviewContent: String,
    val rating: Int,
    val playStatus: String,
    val playHours: Double,
    val playedDate: String
)

sealed class JournalValidationResult {
    data class Valid(val data: ValidatedJournalInput) : JournalValidationResult()
    data class Invalid(val message: String) : JournalValidationResult()
}

object JournalValidator {
    val VALID_STATUSES = listOf("PLAYING", "COMPLETED", "ON_HOLD", "DROPPED")
    private val DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    private val HOURS_REGEX = Regex("^\\d{1,5}(\\.\\d)?$")
    private val ISO_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE

    fun validate(
        context: Context,
        gameId: Int?,
        entryTitleRaw: String,
        reviewContentRaw: String,
        rating: Int,
        playStatusRaw: String,
        playHoursText: String,
        playedDateRaw: String
    ): JournalValidationResult {
        if (gameId == null || gameId <= 0) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_game_required))
        }

        val entryTitle = entryTitleRaw.trim()
        if (entryTitle.isEmpty()) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_title_empty))
        }
        if (entryTitle.length > 120) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_title_too_long))
        }

        val reviewContent = reviewContentRaw.trim()
        if (reviewContent.isEmpty()) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_review_empty))
        }

        if (rating !in 1..5) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_rating_invalid))
        }

        val playStatus = playStatusRaw.trim().uppercase()
        if (playStatus !in VALID_STATUSES) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_status_invalid))
        }

        val normalizedHours = playHoursText.trim().replace(',', '.')
        val playHours = normalizedHours.toDoubleOrNull()
        if (
            playHours == null ||
            !HOURS_REGEX.matches(normalizedHours) ||
            playHours < 0.0 ||
            playHours > 99999.9
        ) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_hours_invalid))
        }

        val playedDate = playedDateRaw.trim()
        if (!DATE_REGEX.matches(playedDate)) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_date_invalid))
        }

        val parsedDate = try {
            LocalDate.parse(playedDate, ISO_DATE_FORMATTER)
        } catch (e: DateTimeParseException) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_date_invalid))
        }

        // Pastikan tanggal benar-benar ada di kalender (misal menolak 2026-02-30) dan dalam rentang wajar
        if (parsedDate.format(ISO_DATE_FORMATTER) != playedDate) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_date_invalid))
        }
        val today = LocalDate.now()
        if (parsedDate.year < 1970 || parsedDate.isAfter(today)) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_date_range))
        }

        return JournalValidationResult.Valid(
            ValidatedJournalInput(
                gameId = gameId,
                entryTitle = entryTitle,
                reviewContent = reviewContent,
                rating = rating,
                playStatus = playStatus,
                playHours = playHours,
                playedDate = playedDate
            )
        )
    }

    fun todayIsoString(): String = LocalDate.now().format(ISO_DATE_FORMATTER)
}