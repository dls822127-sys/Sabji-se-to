package com.example.core

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

object ImageStorage {
    suspend fun savePickedImage(context: Context, uri: Uri, prefix: String): String? =
        withContext(Dispatchers.IO) {
            try {
                val dir = File(context.filesDir, "sabzi_photos").apply { mkdirs() }
                val dest = File(dir, "${prefix}_${UUID.randomUUID()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                } ?: return@withContext null
                dest.absolutePath
            } catch (_: Exception) {
                null
            }
        }
}
