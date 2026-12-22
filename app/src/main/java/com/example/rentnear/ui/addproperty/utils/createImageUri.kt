package com.example.rentnear.ui.addproperty.utils

import android.content.Context
import androidx.core.content.FileProvider
import java.io.File

fun createImageUri(
    context: Context
): android.net.Uri {
    val directory = File(
        context.cacheDir,
        "property_camera"
    )
    directory.mkdirs()


    val imageFile = File.createTempFile(
        "property_",
        ".jpg",
        directory
    )
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        imageFile
    )

}