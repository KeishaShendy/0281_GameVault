package com.example.gamevault.utils

import android.content.Context
import com.example.gamevault.R
import java.io.File

sealed class FileNameValidationResult {
    data class Valid(val normalizedFileName: String) : FileNameValidationResult()
    data class Invalid(val message: String) : FileNameValidationResult()
}

object LocalFileValidator {
    private const val MAX_FILE_NAME_LENGTH = 80
    private const val MAX_CONTENT_BYTES = 512_000
    private val ILLEGAL_CHARS = charArrayOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')
    private val SAFE_BASE_REGEX = Regex("^[a-zA-Z0-9](?:[a-zA-Z0-9._ -]*[a-zA-Z0-9_-])?$")
    private val RESERVED_NAMES = setOf(
        "CON", "PRN", "AUX", "NUL",
        "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9",
        "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9"
    )

    fun validateAndNormalize(context: Context, rawInput: String): FileNameValidationResult {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            return FileNameValidationResult.Invalid(context.getString(R.string.err_local_filename_empty))
        }

        if (trimmed.contains("..")) {
            return FileNameValidationResult.Invalid(context.getString(R.string.err_local_filename_traversal))
        }

        if (trimmed.any { it in ILLEGAL_CHARS || it.code < 32 || it.code == 127 }) {
            return FileNameValidationResult.Invalid(context.getString(R.string.err_local_filename_illegal))
        }

        val rawBase = if (trimmed.lowercase().endsWith(".txt")) {
            trimmed.dropLast(4).trim()
        } else {
            trimmed
        }

        val baseName = InputValidator.normalizeSpaces(rawBase)
        if (baseName.isEmpty()) {
            return FileNameValidationResult.Invalid(context.getString(R.string.err_local_filename_empty))
        }

        if (baseName.uppercase() in RESERVED_NAMES) {
            return FileNameValidationResult.Invalid(context.getString(R.string.err_local_filename_reserved))
        }

        if (!SAFE_BASE_REGEX.matches(baseName)) {
            return FileNameValidationResult.Invalid(context.getString(R.string.err_local_filename_format))
        }

        val finalName = "$baseName.txt"
        if (finalName.length > MAX_FILE_NAME_LENGTH) {
            return FileNameValidationResult.Invalid(context.getString(R.string.err_local_filename_too_long))
        }

        return FileNameValidationResult.Valid(finalName)
    }

    fun validateContent(context: Context, rawContent: String): String? {
        if (rawContent.isBlank()) {
            return context.getString(R.string.err_local_content_empty)
        }
        if (rawContent.toByteArray(Charsets.UTF_8).size > MAX_CONTENT_BYTES) {
            return context.getString(R.string.err_local_content_too_large)
        }
        return null
    }

    fun isSafeChildFile(parentDir: File, candidateFile: File): Boolean {
        return try {
            val parentCanonical = parentDir.canonicalFile
            val childCanonical = candidateFile.canonicalFile
            childCanonical.parentFile == parentCanonical
        } catch (e: Exception) {
            false
        }
    }
}