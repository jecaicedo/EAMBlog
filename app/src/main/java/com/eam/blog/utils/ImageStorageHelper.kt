package com.eam.blog.utils

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object ImageStorageHelper {

    private const val AUTHORITY = "com.eam.blog.provider"

    fun createTempImageUri(context: Context): Pair<Uri, File> {
        val tempDir = File(context.cacheDir, "camera_temp").also { it.mkdirs() }
        val tempFile = File(tempDir, "temp_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, AUTHORITY, tempFile)
        return Pair(uri, tempFile)
    }

    fun savePermanently(context: Context, tempFile: File): String? {
        return try {
            val permanentDir = File(context.filesDir, "post_images").also { it.mkdirs() }
            val permanentFile = File(permanentDir, "post_${System.currentTimeMillis()}.jpg")
            tempFile.copyTo(permanentFile, overwrite = true)
            tempFile.delete()
            permanentFile.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    fun deleteImage(imagePath: String?) {
        imagePath?.let {
            try { File(it).delete() } catch (_: Exception) {}
        }
    }

    fun imageExists(imagePath: String?): Boolean {
        return imagePath?.let { File(it).exists() } ?: false
    }
}
