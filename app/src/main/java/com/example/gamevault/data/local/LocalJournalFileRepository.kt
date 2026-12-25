package com.example.gamevault.data.local

import android.content.Context
import com.example.gamevault.R
import com.example.gamevault.data.remote.JournalDto
import com.example.gamevault.utils.FileNameValidationResult
import com.example.gamevault.utils.LocalFileValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LocalRecapFile(
    val fileName: String,
    val sizeBytes: Long,
    val lastModifiedMillis: Long
)

data class LocalRecapDetail(
    val fileName: String,
    val content: String,
    val sizeBytes: Long,
    val lastModifiedMillis: Long
)

sealed class LocalFileResult<out T> {
    data class Success<T>(val data: T, val message: String = "") : LocalFileResult<T>()
    data class Error(val message: String) : LocalFileResult<Nothing>()
}

class LocalJournalFileRepository(private val context: Context) {

    private fun getUserDir(userId: Int): File {
        val dir = File(context.filesDir, "journals_user_$userId")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    // CREATE / EKSPOR (REQ-35, REQ-40, B.3.25)
    suspend fun exportJournals(
        userId: Int,
        gamerDisplayName: String,
        rawFileName: String,
        journals: List<JournalDto>
    ): LocalFileResult<LocalRecapFile> = withContext(Dispatchers.IO) {
        if (userId <= 0) {
            return@withContext LocalFileResult.Error(context.getString(R.string.err_local_user_invalid))
        }
        if (journals.isEmpty()) {
            return@withContext LocalFileResult.Error(
                context.getString(R.string.err_local_export_empty_journals)
            )
        }

        val fileName = when (val v = LocalFileValidator.validateAndNormalize(context, rawInput = rawFileName)) {
            is FileNameValidationResult.Invalid -> return@withContext LocalFileResult.Error(v.message)
            is FileNameValidationResult.Valid -> v.normalizedFileName
        }

        try {
            val userDir = getUserDir(userId)
            val targetFile = File(userDir, fileName)
            if (!LocalFileValidator.isSafeChildFile(userDir, targetFile)) {
                return@withContext LocalFileResult.Error(
                    context.getString(R.string.err_local_filename_traversal)
                )
            }
            if (targetFile.exists()) {
                return@withContext LocalFileResult.Error(
                    context.getString(R.string.err_local_file_duplicate, fileName)
                )
            }

            val exportedAt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            val content = buildString {
                appendLine("============================================")
                appendLine("GAMEVAULT - REKAP JURNAL & REVIEW BERMAIN")
                appendLine("============================================")
                appendLine("Pemilik        : $gamerDisplayName (User ID: $userId)")
                appendLine("Waktu Ekspor   : $exportedAt")
                appendLine("Total Jurnal   : ${journals.size}")
                appendLine("============================================")
                appendLine()
                journals.forEachIndexed { index, j ->
                    appendLine("${index + 1}. ${j.entryTitle}")
                    appendLine("   Game        : ${j.gameTitle}${j.gamePlatform?.let { " ($it)" } ?: ""}")
                    appendLine("   Status      : ${j.playStatus}")
                    appendLine("   Rating      : ${j.rating}/5")
                    appendLine("   Durasi      : ${String.format(Locale.US, "%.1f", j.playHours)} jam")
                    appendLine("   Tanggal     : ${j.playedDate}")
                    appendLine("   Ulasan      :")
                    appendLine("   ${j.reviewContent}")
                    appendLine("--------------------------------------------")
                }
            }

            targetFile.writeText(content, Charsets.UTF_8)
            val meta = LocalRecapFile(
                fileName = targetFile.name,
                sizeBytes = targetFile.length(),
                lastModifiedMillis = targetFile.lastModified()
            )
            LocalFileResult.Success(
                data = meta,
                message = context.getString(R.string.msg_export_success, fileName)
            )
        } catch (e: Exception) {
            LocalFileResult.Error(context.getString(R.string.err_local_file_io))
        }
    }

    // READ LIST + SEARCH CASE-INSENSITIVE (REQ-36, REQ-39, B.3.26, B.3.29)
    suspend fun listFiles(
        userId: Int,
        searchQuery: String = ""
    ): LocalFileResult<List<LocalRecapFile>> = withContext(Dispatchers.IO) {
        if (userId <= 0) {
            return@withContext LocalFileResult.Error(context.getString(R.string.err_local_user_invalid))
        }
        try {
            val userDir = getUserDir(userId)
            val keyword = searchQuery.trim().lowercase(Locale.getDefault())
            val files = userDir.listFiles { file ->
                file.isFile &&
                        file.name.lowercase(Locale.getDefault()).endsWith(".txt") &&
                        (keyword.isEmpty() || file.name.lowercase(Locale.getDefault()).contains(keyword))
            }?.sortedByDescending { it.lastModified() }
                ?.map {
                    LocalRecapFile(
                        fileName = it.name,
                        sizeBytes = it.length(),
                        lastModifiedMillis = it.lastModified()
                    )
                } ?: emptyList()

            LocalFileResult.Success(files)
        } catch (e: Exception) {
            LocalFileResult.Error(context.getString(R.string.err_local_file_io))
        }
    }

    // READ DETAIL OFFLINE (REQ-36, REQ-40, B.3.26)
    suspend fun readFile(userId: Int, fileName: String): LocalFileResult<LocalRecapDetail> =
        withContext(Dispatchers.IO) {
            if (userId <= 0) {
                return@withContext LocalFileResult.Error(context.getString(R.string.err_local_user_invalid))
            }
            val safeName = when (val v = LocalFileValidator.validateAndNormalize(context, fileName)) {
                is FileNameValidationResult.Invalid -> return@withContext LocalFileResult.Error(v.message)
                is FileNameValidationResult.Valid -> v.normalizedFileName
            }
            try {
                val userDir = getUserDir(userId)
                val targetFile = File(userDir, safeName)
                if (!LocalFileValidator.isSafeChildFile(userDir, targetFile)) {
                    return@withContext LocalFileResult.Error(
                        context.getString(R.string.err_local_filename_traversal)
                    )
                }
                if (!targetFile.exists() || !targetFile.isFile) {
                    return@withContext LocalFileResult.Error(
                        context.getString(R.string.err_local_file_not_found, safeName)
                    )
                }
                val content = targetFile.readText(Charsets.UTF_8)
                LocalFileResult.Success(
                    LocalRecapDetail(
                        fileName = targetFile.name,
                        content = content,
                        sizeBytes = targetFile.length(),
                        lastModifiedMillis = targetFile.lastModified()
                    )
                )
            } catch (e: Exception) {
                LocalFileResult.Error(context.getString(R.string.err_local_file_io))
            }
        }

    // UPDATE NAMA & ISI LOKAL TANPA UBAH DB (REQ-37, REQ-40, B.3.27)
    suspend fun updateFile(
        userId: Int,
        originalFileName: String,
        newRawFileName: String,
        newContent: String
    ): LocalFileResult<LocalRecapDetail> = withContext(Dispatchers.IO) {
        if (userId <= 0) {
            return@withContext LocalFileResult.Error(context.getString(R.string.err_local_user_invalid))
        }
        val safeOriginal = when (val v = LocalFileValidator.validateAndNormalize(context, originalFileName)) {
            is FileNameValidationResult.Invalid -> return@withContext LocalFileResult.Error(v.message)
            is FileNameValidationResult.Valid -> v.normalizedFileName
        }
        val safeTarget = when (val v = LocalFileValidator.validateAndNormalize(context, newRawFileName)) {
            is FileNameValidationResult.Invalid -> return@withContext LocalFileResult.Error(v.message)
            is FileNameValidationResult.Valid -> v.normalizedFileName
        }

        try {
            val userDir = getUserDir(userId)
            val originalFile = File(userDir, safeOriginal)
            val targetFile = File(userDir, safeTarget)

            if (
                !LocalFileValidator.isSafeChildFile(userDir, originalFile) ||
                !LocalFileValidator.isSafeChildFile(userDir, targetFile)
            ) {
                return@withContext LocalFileResult.Error(
                    context.getString(R.string.err_local_filename_traversal)
                )
            }
            if (!originalFile.exists() || !originalFile.isFile) {
                return@withContext LocalFileResult.Error(
                    context.getString(R.string.err_local_file_not_found, safeOriginal)
                )
            }

            val isRenaming = !safeOriginal.equals(safeTarget, ignoreCase = false)
            if (isRenaming && targetFile.exists()) {
                return@withContext LocalFileResult.Error(
                    context.getString(R.string.err_local_file_duplicate, safeTarget)
                )
            }

            if (isRenaming) {
                if (!originalFile.renameTo(targetFile)) {
                    return@withContext LocalFileResult.Error(context.getString(R.string.err_local_file_io))
                }
            }

            targetFile.writeText(newContent, Charsets.UTF_8)
            LocalFileResult.Success(
                data = LocalRecapDetail(
                    fileName = targetFile.name,
                    content = newContent,
                    sizeBytes = targetFile.length(),
                    lastModifiedMillis = targetFile.lastModified()
                ),
                message = context.getString(R.string.msg_local_file_updated, targetFile.name)
            )
        } catch (e: Exception) {
            LocalFileResult.Error(context.getString(R.string.err_local_file_io))
        }
    }

    // DELETE LOKAL TANPA UBAH DB (REQ-38, REQ-40, B.3.28)
    suspend fun deleteFile(userId: Int, fileName: String): LocalFileResult<Unit> =
        withContext(Dispatchers.IO) {
            if (userId <= 0) {
                return@withContext LocalFileResult.Error(context.getString(R.string.err_local_user_invalid))
            }
            val safeName = when (val v = LocalFileValidator.validateAndNormalize(context, fileName)) {
                is FileNameValidationResult.Invalid -> return@withContext LocalFileResult.Error(v.message)
                is FileNameValidationResult.Valid -> v.normalizedFileName
            }
            try {
                val userDir = getUserDir(userId)
                val targetFile = File(userDir, safeName)
                if (!LocalFileValidator.isSafeChildFile(userDir, targetFile)) {
                    return@withContext LocalFileResult.Error(
                        context.getString(R.string.err_local_filename_traversal)
                    )
                }
                if (!targetFile.exists() || !targetFile.isFile) {
                    return@withContext LocalFileResult.Error(
                        context.getString(R.string.err_local_file_not_found, safeName)
                    )
                }
                if (targetFile.delete()) {
                    LocalFileResult.Success(
                        data = Unit,
                        message = context.getString(R.string.msg_local_file_deleted, safeName)
                    )
                } else {
                    LocalFileResult.Error(context.getString(R.string.err_local_file_io))
                }
            } catch (e: Exception) {
                LocalFileResult.Error(context.getString(R.string.err_local_file_io))
            }
        }
}