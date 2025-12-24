package com.ponsiv.infrastructure.support

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhotoStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val baseDirectory = File(context.filesDir, "PonsivMedia").apply { mkdirs() }

    fun persistTemporaryImage(source: File, preferredName: String): String {
        val subdirectory = if (preferredName.startsWith("avatar_")) "Avatars" else "Looks"
        val sanitized = preferredName.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val filename = if (sanitized.isBlank()) UUID.randomUUID().toString() else sanitized
        val ext = source.extension.ifBlank { "jpg" }
        val dir = File(baseDirectory, subdirectory).apply { mkdirs() }
        val destination = File(dir, "$filename.$ext")
        if (destination.exists()) destination.delete()
        source.copyTo(destination, overwrite = true)
        return "file://${destination.absolutePath}"
    }

    fun delete(path: String) {
        if (!path.startsWith("file:")) return
        val normalized = path.removePrefix("file:")
        val file = if (normalized.startsWith("//")) {
            File(normalized.removePrefix("//"))
        } else {
            File(baseDirectory, normalized)
        }
        if (file.exists()) file.delete()
    }
}
