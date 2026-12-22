package com.example.rentnear.ui.addproperty.utils

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
suspend fun savePropertyImages(
    context: Context,
    propertyId: String,
    images: List<String>
): List<String> = withContext(Dispatchers.IO) {

    val directory = File(
        context.filesDir,
        "property_images/$propertyId"
    )

    if (!directory.exists() && !directory.mkdirs()) {
        throw IOException("Unable to create image directory")
    }

    images.mapIndexed { index, image ->

        val uri = Uri.parse(image)

        val mimeType = context.contentResolver.getType(uri)

        val extension = MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(mimeType)
            ?: "jpg"

        val destination = File(
            directory,
            "image_$index.$extension"
        )

        val inputStream = context.contentResolver
            .openInputStream(uri)
            ?: throw IOException("Unable to read selected image")

        inputStream.use { input ->
            destination.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        Uri.fromFile(destination).toString()
    }
}