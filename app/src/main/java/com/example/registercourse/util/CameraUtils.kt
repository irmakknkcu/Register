package com.example.registercourse.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

fun createImageFile(context: Context): File? {
    return try {
        val imageFileName = "JPEG_${System.currentTimeMillis()}_"
        val storageDir = context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES)
        File.createTempFile(imageFileName, ".jpg", storageDir)
    } catch (e: IOException) {
        null
    }
}

fun getImageUri(context: Context, file: File): Uri {
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}

fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val imageFile = createImageFile(context) ?: return null
        val outputStream = FileOutputStream(imageFile)
        
        inputStream?.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
        
        imageFile.absolutePath
    } catch (e: Exception) {
        null
    }
}
