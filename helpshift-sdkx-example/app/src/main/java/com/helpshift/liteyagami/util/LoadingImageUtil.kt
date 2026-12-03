package com.helpshift.liteyagami.util

import android.content.ContentValues
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.util.UUID

object LoadingImageUtil {
    const val BITMAP = "Bitmap"
    const val BYTE_ARRAY = "Byte array"
    const val URI = "URI"
    const val FILE = "File"
    const val FILE_URI = "File URI"
    const val FILE_URI_STRING = "File URI string"
    const val SCOPED_STORAGE = "Scoped storage URI"
    const val PATH = "Path"
    const val STRING = "URI string"
    const val PICKER_SOURCE = "System picker"
    const val ASSET_SOURCE = "Asset"
    const val DRAWABLE_SOURCE = "Drawable"
    const val PATH_SOURCE = "Path"
    const val DRAWABLE_ID = "Drawable ID"
    const val DRAWABLE_URI = "Drawable URI"
    val pickedImageTypes = listOf(
        BITMAP,
        BYTE_ARRAY,
        FILE,
        PATH,
        URI,
        STRING,
        FILE_URI,
        FILE_URI_STRING,
        SCOPED_STORAGE
    )
    val imageSources = listOf(
        PICKER_SOURCE,
        ASSET_SOURCE,
        DRAWABLE_SOURCE,
        PATH_SOURCE
    )

    fun readPickedImage(context: Context, uri: Uri, type: String): Any? {
        return when (type) {
            BITMAP -> context.contentResolver.openInputStream(uri)?.use(BitmapFactory::decodeStream)
            BYTE_ARRAY -> context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            URI -> uri
            STRING -> uri.toString()
            FILE -> copyToCacheFile(context, uri)
            PATH -> copyToCacheFile(context, uri)?.absolutePath
            FILE_URI -> copyToCacheFile(context, uri)?.let(Uri::fromFile)
            FILE_URI_STRING -> copyToCacheFile(context, uri)?.toURI()?.toString()
            SCOPED_STORAGE -> copyToMediaStore(context, uri)
            else -> null
        }
    }

    fun readImage(
        context: Context,
        source: String,
        type: String,
        pickedUri: Uri?,
        assetName: String = "",
        drawableName: String = "",
        imagePath: String = ""
    ): Any? {
        return when (source) {
            PICKER_SOURCE -> pickedUri?.let { readPickedImage(context, it, type) }
            ASSET_SOURCE -> when (type) {
                URI -> Uri.parse("asset:///$assetName")
                STRING -> "asset:///$assetName"
                else -> null
            }
            DRAWABLE_SOURCE -> when (type) {
                DRAWABLE_ID -> context.resources.getIdentifier(
                    drawableName,
                    "drawable",
                    context.packageName
                ).takeIf { it != 0 }
                DRAWABLE_URI -> context.resources.getIdentifier(
                    drawableName,
                    "drawable",
                    context.packageName
                ).takeIf { it != 0 }?.let {
                    Uri.parse("android.resource://${context.packageName}/$it")
                }
                else -> null
            }
            PATH_SOURCE -> readPathImage(imagePath, type)
            else -> null
        }
    }

    private fun readPathImage(path: String, type: String): Any? {
        if (path.isBlank()) {
            return null
        }
        val file = File(path)
        return try {
            when (type) {
                BITMAP -> BitmapFactory.decodeFile(path)
                BYTE_ARRAY -> file.readBytes()
                FILE -> file.takeIf(File::exists)
                PATH -> path
                URI, FILE_URI -> Uri.fromFile(file)
                STRING, FILE_URI_STRING -> file.toURI().toString()
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun copyToCacheFile(context: Context, uri: Uri): File? {
        val file = File(context.cacheDir, "helpshift-loading-${UUID.randomUUID()}.img")
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            file
        } catch (_: Exception) {
            file.delete()
            null
        }
    }

    private fun copyToMediaStore(context: Context, uri: Uri): Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return copyToCacheFile(context, uri)?.let(Uri::fromFile)
        }
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "helpshift-loading-${UUID.randomUUID()}.img")
            put(MediaStore.Images.Media.MIME_TYPE, "image/*")
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/Helpshift"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val destination = context.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        ) ?: return null
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                context.contentResolver.openOutputStream(destination)?.use { output ->
                    input.copyTo(output)
                } ?: error("Unable to open destination")
            } ?: error("Unable to open source")
            context.contentResolver.update(
                destination,
                ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                },
                null,
                null
            )
            destination
        } catch (_: Exception) {
            context.contentResolver.delete(destination, null, null)
            null
        }
    }
}
