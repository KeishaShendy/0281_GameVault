package com.example.gamevault.utils

import android.content.Context
import com.example.gamevault.R
import java.time.LocalDate
import java.time.Year
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

sealed class ValidationResult<out T> {
    data class Valid<T>(val data: T) : ValidationResult<T>()
    data class Invalid(val message: String) : ValidationResult<Nothing>()
}

data class ValidatedLoginInput(
    val identifier: String,
    val password: String
)

data class ValidatedRegisterInput(
    val fullName: String,
    val username: String,
    val email: String,
    val password: String
)

data class ValidatedProfileInput(
    val fullName: String,
    val username: String,
    val newPassword: String?
)

data class ValidatedAdminUserInput(
    val fullName: String,
    val username: String,
    val email: String,
    val role: String,
    val password: String?
)

data class ValidatedGenreInput(
    val name: String,
    val description: String
)

data class ValidatedGameInput(
    val genreId: Int,
    val title: String,
    val platform: String,
    val releaseYear: Int,
    val developer: String,
    val synopsis: String
)

object InputValidator {
    val VALID_ROLES = setOf("ADMIN", "GAMER")

    private const val GAME_TITLE_SYMBOLS = " :'&!?.,()/+" + "-"
    private const val PLATFORM_SYMBOLS = " ,/+&()." + "-"
    private const val DEVELOPER_SYMBOLS = " &'.,()/" + "-"
    private const val FULL_NAME_SYMBOLS = " '." + "-"
    private const val GENRE_NAME_SYMBOLS = " &/" + "-"
    private const val FORBIDDEN_PROSE_CHARS = "<>{}\\`^~"

    private val MULTI_SPACE_REGEX = Regex("\\s+")
    private val FULL_NAME_REGEX = Regex("^[\\p{L}](?:[\\p{L} '.-]*[\\p{L}.])?$")
    private val USERNAME_REGEX = Regex("^[a-zA-Z0-9](?:[a-zA-Z0-9._]{1,48}[a-zA-Z0-9])$")
    private val EMAIL_REGEX = Regex("^[a-zA-Z0-9][a-zA-Z0-9._%+-]*@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")
    private val GENRE_NAME_REGEX = Regex("^[\\p{L}](?:[\\p{L} &/-]*[\\p{L}])?$")
    private val GAME_TITLE_REGEX = Regex("^[\\p{L}0-9][\\p{L}0-9 :'&!?.,()/+-]*$")
    private val PLATFORM_REGEX = Regex("^[\\p{L}0-9][\\p{L}0-9 ,/+&().-]*$")
    private val DEVELOPER_REGEX = Regex("^[\\p{L}0-9][\\p{L}0-9 &'.,()/-]*$")
    private val JOURNAL_TITLE_REGEX = Regex("^[\\p{L}0-9][\\p{L}0-9 :'&!?.,()/+-]*$")
    private val YEAR_REGEX = Regex("^\\d{4}$")

    fun normalizeSpaces(raw: String): String =
        raw.trim().replace(MULTI_SPACE_REGEX, " ")

    fun hasControlChars(value: String, allowMultiline: Boolean = false): Boolean =
        value.any { ch ->
            if (allowMultiline && (ch == '\n' || ch == '\r' || ch == '\t')) false
            else ch.code < 32 || ch.code == 127
        }

    fun hasForbiddenProseChars(value: String): Boolean =
        value.any { it in FORBIDDEN_PROSE_CHARS }

    // Filter karakter real-time untuk onValueChange di UI Compose
    fun filterFullNameInput(raw: String): String =
        raw.filter { it.isLetter() || it in FULL_NAME_SYMBOLS }.take(100)

    fun filterUsernameInput(raw: String): String =
        raw.filter {
            it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '.' || it == '_'
        }.take(50)

    fun filterGenreNameInput(raw: String): String =
        raw.filter { it.isLetter() || it in GENRE_NAME_SYMBOLS }.take(50)

    fun filterGameTitleInput(raw: String): String =
        raw.filter { it.isLetter() || it in '0'..'9' || it in GAME_TITLE_SYMBOLS }.take(120)

    fun filterPlatformInput(raw: String): String =
        raw.filter { it.isLetter() || it in '0'..'9' || it in PLATFORM_SYMBOLS }.take(60)

    fun filterDeveloperInput(raw: String): String =
        raw.filter { it.isLetter() || it in '0'..'9' || it in DEVELOPER_SYMBOLS }.take(100)

    fun filterJournalTitleInput(raw: String): String =
        raw.filter { it.isLetter() || it in '0'..'9' || it in GAME_TITLE_SYMBOLS }.take(120)

    fun filterSafeProseInput(raw: String, maxLen: Int): String =
        raw.filter { ch ->
            ch !in FORBIDDEN_PROSE_CHARS &&
                    (ch == '\n' || ch == '\r' || ch == '\t' || (ch.code >= 32 && ch.code != 127))
        }.take(maxLen)

    fun filterPlayHoursInput(raw: String): String {
        val normalized = raw.replace(',', '.')
        val sb = StringBuilder()
        var hasDot = false
        var digitsBeforeDot = 0
        var digitsAfterDot = 0
        for (ch in normalized) {
            if (ch in '0'..'9') {
                if (!hasDot && digitsBeforeDot < 5) {
                    sb.append(ch)
                    digitsBeforeDot++
                } else if (hasDot && digitsAfterDot < 1) {
                    sb.append(ch)
                    digitsAfterDot++
                }
            } else if (ch == '.' && !hasDot && sb.isNotEmpty()) {
                sb.append(ch)
                hasDot = true
            }
        }
        return sb.toString()
    }

    fun isValidJournalTitle(value: String): Boolean =
        value.length in 3..120 &&
                value.count { it.isLetter() } >= 2 &&
                !hasControlChars(value) &&
                JOURNAL_TITLE_REGEX.matches(value)

    fun validateFullName(context: Context, raw: String): String? {
        val cleaned = normalizeSpaces(raw)
        if (cleaned.length !in 2..100) {
            return context.getString(R.string.err_full_name_length)
        }
        if (
            hasControlChars(cleaned) ||
            cleaned.any { it.isDigit() } ||
            cleaned.contains("..") ||
            cleaned.contains("--") ||
            cleaned.contains("''") ||
            cleaned.count { it.isLetter() } < 2 ||
            !FULL_NAME_REGEX.matches(cleaned)
        ) {
            return context.getString(R.string.err_full_name_invalid)
        }
        return null
    }

    fun validateUsername(context: Context, raw: String): String? {
        val cleaned = raw.trim()
        if (cleaned.length !in 3..50) {
            return context.getString(R.string.err_username_length)
        }
        if (
            hasControlChars(cleaned) ||
            cleaned.contains("..") ||
            cleaned.none { it.isLetter() } ||
            !USERNAME_REGEX.matches(cleaned)
        ) {
            return context.getString(R.string.err_username_invalid)
        }
        return null
    }

    fun validateEmail(context: Context, raw: String): String? {
        val cleaned = raw.trim().lowercase()
        if (cleaned.length > 100) {
            return context.getString(R.string.err_email_too_long)
        }
        if (hasControlChars(cleaned) || cleaned.contains("..") || !EMAIL_REGEX.matches(cleaned)) {
            return context.getString(R.string.err_email_invalid)
        }
        val parts = cleaned.split("@")
        if (parts.size != 2) {
            return context.getString(R.string.err_email_invalid)
        }
        val localPart = parts[0]
        val domainPart = parts[1]
        if (
            localPart.endsWith(".") ||
            domainPart.startsWith(".") ||
            domainPart.startsWith("-") ||
            domainPart.endsWith("-") ||
            domainPart.contains(".-") ||
            domainPart.contains("-.")
        ) {
            return context.getString(R.string.err_email_invalid)
        }
        return null
    }

    fun validatePassword(
        context: Context,
        raw: String,
        required: Boolean,
        isNewPassword: Boolean = false
    ): String? {
        if (!required && raw.isEmpty()) return null
        if (raw.isBlank() || raw != raw.trim() || hasControlChars(raw)) {
            return context.getString(R.string.err_password_spaces)
        }
        if (raw.length < 8) {
            return context.getString(
                if (isNewPassword) R.string.err_new_password_min8 else R.string.err_password_min8
            )
        }
        if (raw.length > 72) {
            return context.getString(R.string.err_password_max72)
        }
        return null
    }

    fun validateLogin(
        context: Context,
        identifierRaw: String,
        passwordRaw: String
    ): ValidationResult<ValidatedLoginInput> {
        val identifier = identifierRaw.trim()
        if (identifier.isEmpty() || passwordRaw.isEmpty()) {
            return ValidationResult.Invalid(context.getString(R.string.err_login_empty))
        }
        if (identifier.length !in 3..100 || identifier.any { it.isWhitespace() } || hasControlChars(identifier)) {
            return ValidationResult.Invalid(context.getString(R.string.err_identifier_invalid))
        }
        if (identifier.contains("@")) {
            validateEmail(context, identifier)?.let { return ValidationResult.Invalid(it) }
        } else {
            validateUsername(context, identifier)?.let { return ValidationResult.Invalid(it) }
        }
        validatePassword(context, passwordRaw, required = true)?.let {
            return ValidationResult.Invalid(it)
        }
        return ValidationResult.Valid(ValidatedLoginInput(identifier, passwordRaw))
    }

    fun validateRegister(
        context: Context,
        fullNameRaw: String,
        usernameRaw: String,
        emailRaw: String,
        passwordRaw: String
    ): ValidationResult<ValidatedRegisterInput> {
        if (fullNameRaw.isBlank() || usernameRaw.isBlank() || emailRaw.isBlank() || passwordRaw.isEmpty()) {
            return ValidationResult.Invalid(context.getString(R.string.err_register_empty))
        }
        validateFullName(context, fullNameRaw)?.let { return ValidationResult.Invalid(it) }
        validateUsername(context, usernameRaw)?.let { return ValidationResult.Invalid(it) }
        validateEmail(context, emailRaw)?.let { return ValidationResult.Invalid(it) }
        validatePassword(context, passwordRaw, required = true)?.let { return ValidationResult.Invalid(it) }

        return ValidationResult.Valid(
            ValidatedRegisterInput(
                fullName = normalizeSpaces(fullNameRaw),
                username = usernameRaw.trim(),
                email = emailRaw.trim().lowercase(),
                password = passwordRaw
            )
        )
    }

    fun validateProfile(
        context: Context,
        fullNameRaw: String,
        usernameRaw: String,
        newPasswordRaw: String
    ): ValidationResult<ValidatedProfileInput> {
        if (fullNameRaw.isBlank() || usernameRaw.isBlank()) {
            return ValidationResult.Invalid(context.getString(R.string.err_profile_empty))
        }
        validateFullName(context, fullNameRaw)?.let { return ValidationResult.Invalid(it) }
        validateUsername(context, usernameRaw)?.let { return ValidationResult.Invalid(it) }
        validatePassword(context, newPasswordRaw, required = false, isNewPassword = true)?.let {
            return ValidationResult.Invalid(it)
        }

        return ValidationResult.Valid(
            ValidatedProfileInput(
                fullName = normalizeSpaces(fullNameRaw),
                username = usernameRaw.trim(),
                newPassword = newPasswordRaw.ifEmpty { null }
            )
        )
    }

    fun validateAdminUser(
        context: Context,
        fullNameRaw: String,
        usernameRaw: String,
        emailRaw: String,
        roleRaw: String,
        passwordRaw: String,
        isCreate: Boolean
    ): ValidationResult<ValidatedAdminUserInput> {
        if (fullNameRaw.isBlank() || usernameRaw.isBlank() || emailRaw.isBlank()) {
            return ValidationResult.Invalid(context.getString(R.string.err_user_form_empty))
        }
        validateFullName(context, fullNameRaw)?.let { return ValidationResult.Invalid(it) }
        validateUsername(context, usernameRaw)?.let { return ValidationResult.Invalid(it) }
        validateEmail(context, emailRaw)?.let { return ValidationResult.Invalid(it) }

        val role = roleRaw.trim().uppercase()
        if (role !in VALID_ROLES) {
            return ValidationResult.Invalid(context.getString(R.string.err_role_invalid))
        }

        if (isCreate && passwordRaw.isEmpty()) {
            return ValidationResult.Invalid(context.getString(R.string.err_user_password_required))
        }
        validatePassword(
            context = context,
            raw = passwordRaw,
            required = isCreate,
            isNewPassword = !isCreate
        )?.let { return ValidationResult.Invalid(it) }

        return ValidationResult.Valid(
            ValidatedAdminUserInput(
                fullName = normalizeSpaces(fullNameRaw),
                username = usernameRaw.trim(),
                email = emailRaw.trim().lowercase(),
                role = role,
                password = passwordRaw.ifEmpty { null }
            )
        )
    }

    fun validateGenre(
        context: Context,
        nameRaw: String,
        descriptionRaw: String
    ): ValidationResult<ValidatedGenreInput> {
        val name = normalizeSpaces(nameRaw)
        if (name.isEmpty()) {
            return ValidationResult.Invalid(context.getString(R.string.err_genre_name_empty))
        }
        if (name.length !in 2..50) {
            return ValidationResult.Invalid(context.getString(R.string.err_genre_name_length))
        }
        if (
            hasControlChars(name) ||
            name.any { it.isDigit() } ||
            name.contains("--") ||
            name.contains("//") ||
            name.contains("&&") ||
            name.count { it.isLetter() } < 2 ||
            !GENRE_NAME_REGEX.matches(name)
        ) {
            return ValidationResult.Invalid(context.getString(R.string.err_genre_name_invalid))
        }

        val description = descriptionRaw.trim()
        if (
            description.isNotEmpty() && (
                    description.length > 500 ||
                            description.count { it.isLetter() } < 3 ||
                            hasControlChars(description, allowMultiline = true) ||
                            hasForbiddenProseChars(description)
                    )
        ) {
            return ValidationResult.Invalid(context.getString(R.string.err_genre_desc_too_long))
        }

        return ValidationResult.Valid(ValidatedGenreInput(name, description))
    }

    fun validateGame(
        context: Context,
        genreId: Int?,
        titleRaw: String,
        platformRaw: String,
        releaseYearRaw: String,
        developerRaw: String,
        synopsisRaw: String
    ): ValidationResult<ValidatedGameInput> {
        val title = normalizeSpaces(titleRaw)
        val platform = normalizeSpaces(platformRaw)
        val developer = normalizeSpaces(developerRaw)
        val yearText = releaseYearRaw.trim()
        val synopsis = synopsisRaw.trim()
        val maxYear = Year.now().value + 1

        if (genreId == null || genreId <= 0 || title.isEmpty() || platform.isEmpty() || yearText.isEmpty() || developer.isEmpty()) {
            return ValidationResult.Invalid(context.getString(R.string.err_game_fields_empty))
        }
        if (
            title.length !in 2..120 ||
            hasControlChars(title) ||
            title.none { it.isLetter() } ||
            !GAME_TITLE_REGEX.matches(title)
        ) {
            return ValidationResult.Invalid(context.getString(R.string.err_game_title_invalid))
        }
        if (
            platform.length !in 2..60 ||
            hasControlChars(platform) ||
            platform.count { it.isLetter() } < 2 ||
            !PLATFORM_REGEX.matches(platform)
        ) {
            return ValidationResult.Invalid(context.getString(R.string.err_game_platform_invalid))
        }
        if (
            developer.length !in 2..100 ||
            hasControlChars(developer) ||
            developer.count { it.isLetter() } < 2 ||
            !DEVELOPER_REGEX.matches(developer)
        ) {
            return ValidationResult.Invalid(context.getString(R.string.err_game_developer_invalid))
        }
        val year = yearText.toIntOrNull()
        if (!YEAR_REGEX.matches(yearText) || year == null || year !in 1970..maxYear) {
            return ValidationResult.Invalid(context.getString(R.string.err_game_year_range, maxYear))
        }
        if (
            synopsis.isNotEmpty() && (
                    synopsis.length > 2000 ||
                            synopsis.count { it.isLetter() } < 3 ||
                            hasControlChars(synopsis, allowMultiline = true) ||
                            hasForbiddenProseChars(synopsis)
                    )
        ) {
            return ValidationResult.Invalid(context.getString(R.string.err_game_synopsis_too_long))
        }

        return ValidationResult.Valid(
            ValidatedGameInput(
                genreId = genreId,
                title = title,
                platform = platform,
                releaseYear = year,
                developer = developer,
                synopsis = synopsis
            )
        )
    }
}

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

        val entryTitle = InputValidator.normalizeSpaces(entryTitleRaw)
        if (entryTitle.isEmpty()) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_title_empty))
        }
        if (entryTitle.length > 120) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_title_too_long))
        }
        if (!InputValidator.isValidJournalTitle(entryTitle)) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_title_invalid))
        }

        val reviewContent = reviewContentRaw.trim()
        if (reviewContent.isEmpty()) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_review_empty))
        }
        if (
            reviewContent.length !in 10..5000 ||
            reviewContent.count { it.isLetter() } < 3 ||
            InputValidator.hasControlChars(reviewContent, allowMultiline = true) ||
            InputValidator.hasForbiddenProseChars(reviewContent)
        ) {
            return JournalValidationResult.Invalid(context.getString(R.string.err_journal_review_invalid))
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