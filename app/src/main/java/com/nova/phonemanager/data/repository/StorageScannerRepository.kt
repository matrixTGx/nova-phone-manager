package com.nova.phonemanager.data.repository

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.security.MessageDigest

data class ScannedFile(
    val uri: Uri,
    val name: String,
    val sizeBytes: Long,
    val mimeType: String,
    val dateModifiedSec: Long
)

data class DuplicateGroup(
    val sha256: String,
    val sizeBytes: Long,
    val files: List<ScannedFile>
)

class StorageScannerRepository(private val context: Context) {

    suspend fun findLargeFiles(minSizeBytes: Long): List<ScannedFile> = withContext(Dispatchers.IO) {
        val results = mutableListOf<ScannedFile>()
        val collection = MediaStore.Files.getContentUri("external")
        val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.MIME_TYPE,
            MediaStore.Files.FileColumns.DATE_MODIFIED
        )
        val selection = "${MediaStore.Files.FileColumns.SIZE} >= ?"
        val args = arrayOf(minSizeBytes.toString())
        val sort = "${MediaStore.Files.FileColumns.SIZE} DESC"

        context.contentResolver.query(collection, projection, selection, args, sort)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MIME_TYPE)
            val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_MODIFIED)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                results.add(
                    ScannedFile(
                        uri = ContentUris.withAppendedId(collection, id),
                        name = cursor.getString(nameCol) ?: "Unknown",
                        sizeBytes = cursor.getLong(sizeCol),
                        mimeType = cursor.getString(mimeCol) ?: "application/octet-stream",
                        dateModifiedSec = cursor.getLong(dateCol)
                    )
                )
            }
        }
        results
    }

    suspend fun findDuplicates(minSizeBytes: Long = 100_000L): List<DuplicateGroup> =
        withContext(Dispatchers.IO) {
            val allFiles = findLargeFiles(minSizeBytes)
            val sizeGroups = allFiles.groupBy { it.sizeBytes }.filterValues { it.size > 1 }
            val duplicateGroups = mutableListOf<DuplicateGroup>()

            for ((size, candidates) in sizeGroups) {
                val hashMap = mutableMapOf<String, MutableList<ScannedFile>>()
                for (file in candidates) {
                    val hash = computeSha256(file.uri) ?: continue
                    hashMap.getOrPut(hash) { mutableListOf() }.add(file)
                }
                hashMap.filterValues { it.size > 1 }.forEach { (hash, files) ->
                    duplicateGroups.add(DuplicateGroup(hash, size, files))
                }
            }
            duplicateGroups.sortedByDescending { it.sizeBytes * it.files.size }
        }

    private fun computeSha256(uri: Uri): String? {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(64 * 1024)
            context.contentResolver.openInputStream(uri)?.use { raw ->
                BufferedInputStream(raw).use { input ->
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        digest.update(buffer, 0, read)
                    }
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            null
        }
    }

    fun getAppCacheBytes(): Long {
        fun dirSize(dir: File?): Long =
            dir?.walkTopDown()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L
        return dirSize(context.cacheDir) + dirSize(context.externalCacheDir)
    }

    fun clearAppCache(): Long {
        val before = getAppCacheBytes()
        context.cacheDir?.deleteRecursively()
        context.externalCacheDir?.deleteRecursively()
        return (before - getAppCacheBytes()).coerceAtLeast(0L)
    }
}
