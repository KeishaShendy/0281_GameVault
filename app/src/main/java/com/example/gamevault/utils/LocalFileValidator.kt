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
    private val ILLEGAL_CHARS = charArrayOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')

    fun validateAndNormalize(context: Context, rawInput: String): FileNameValidationResult {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            return FileNameValidationResult.Invalid(context.getString(R.string.err_local_filename_empty))
        }

        if (trimmed.contains("..")) {
            return FileNameValidationResult.Invalid(context.getString(R.string.err_local_filename_traversal))
        }

        if (trimmed.any { it in ILLEGAL_CHARS || it.code < 32 }) {
            return FileNameValidationResult.Invalid(context.getString(R.string.err_local_filename_illegal))
        }

        val baseName = if (trimmed.lowercase().endsWith(".txt")) {
            trimmed.dropLast(4).trim()
        } else {
            trimmed
        }

        if (baseName.isEmpty()) {
            return FileNameValidationResult.Invalid(context.getString(R.string.err_local_filename_empty))
        }

        val finalName = "$baseName.txt"
        if (finalName.length > MAX_FILE_NAME_LENGTH) {
            return FileNameValidationResult.Invalid(context.getString(R.string.err_local_filename_too_long))
        }

        return FileNameValidationResult.Valid(finalName)
    }

    fun isSafeChildFile(parentDir: File, candidateFile: File): Boolean {
        return try {
            val parentPath = parentDir.canonicalPath
            val childPath = candidateFile.canonicalPath
            childPath.startsWith(parentPath + File.separator)
        } catch (e: Exception) {
            false
        }
    }
}