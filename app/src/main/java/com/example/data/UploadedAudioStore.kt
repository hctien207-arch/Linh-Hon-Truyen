package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream

/**
 * Persists uploaded MP3/WAV audio files into app-private storage so creator-attached episode
 * recordings stay playable across app restarts without relying on temporary document URI grants.
 */
class UploadedAudioStore(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("dem_linh_uploaded_audio_v1", Context.MODE_PRIVATE)

    private val uploadsDir: File by lazy {
        File(context.filesDir, "episode_uploads").apply { mkdirs() }
    }

    fun saveUploadedAudio(episodeId: String, sourceUri: Uri): File? {
        return runCatching {
            val safeName = resolveFileName(sourceUri)
                ?.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                ?.take(48)
                ?.ifBlank { "audio.mp3" } ?: "audio.mp3"
            val target = File(uploadsDir, "${episodeId}_$safeName")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(target).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            if (!target.exists() || target.length() == 0L) return null
            prefs.edit().putString(keyFor(episodeId), target.absolutePath).apply()
            target
        }.getOrNull()
    }

    fun getUploadedFile(episodeId: String): File? {
        val path = prefs.getString(keyFor(episodeId), null) ?: return null
        val file = File(path)
        return file.takeIf { it.exists() && it.length() > 0L }
    }

    fun removeUploadedAudio(episodeId: String) {
        val path = prefs.getString(keyFor(episodeId), null)
        if (path != null) {
            runCatching { File(path).delete() }
            prefs.edit().remove(keyFor(episodeId)).apply()
        }
    }

    private fun keyFor(episodeId: String): String = "ep_audio_$episodeId"

    private fun resolveFileName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) {
                    cursor.getString(nameIndex)
                } else null
            }
        }.getOrNull()
    }
}
