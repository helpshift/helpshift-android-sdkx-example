package com.helpshift.liteyagami.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color.alpha
import android.graphics.Color.blue
import android.graphics.Color.green
import android.graphics.Color.red
import androidx.core.graphics.toColorInt

object Utils {
    fun imageAssetNames(context: Context): List<String> {
        return context.assets.list("")
            ?.filter { it.substringAfterLast('.').lowercase() in setOf("png", "jpg", "jpeg", "webp") }
            .orEmpty()
    }

    fun drawableNames(context: Context): List<String> {
        return listOf(
            "airplane",
            "proactive_icon",
            "image_9_16",
            "ic_9_16"
        ).filter {
            context.resources.getIdentifier(it, "drawable", context.packageName) != 0
        }
    }

    fun colorChannels(value: String): IntArray {
        return try {
            val parsed = value.ifBlank { "#FFFFFFFF" }.toColorInt()
            intArrayOf(
                alpha(parsed),
                red(parsed),
                green(parsed),
                blue(parsed)
            )
        } catch (_: IllegalArgumentException) {
            intArrayOf(255, 255, 255, 255)
        }
    }

    fun argbHex(alpha: Int, red: Int, green: Int, blue: Int): String {
        return String.format("#%02X%02X%02X%02X", alpha, red, green, blue)
    }

    fun isValidColor(value: String): Boolean {
        return value.matches(Regex("#[0-9a-fA-F]{6}([0-9a-fA-F]{2})?"))
    }

    fun displayValue(value: Any?): String {
        return when (value) {
            is Bitmap -> "Bitmap (${value.width}x${value.height})"
            is ByteArray -> "Byte array (${value.size} bytes)"
            else -> value?.toString().orEmpty()
        }
    }
}
