package com.helpshift.liteyagami.util

object LoadingConfigUtil {
    const val GRADIENT_COLORS = "gradientColors"
    const val ICON_COLOR = "iconColor"
    const val ACTION_COLOR = "actionColor"

    val colorKeys = listOf(
        ICON_COLOR,
        ACTION_COLOR,
        GRADIENT_COLORS
    )

    private val defaultValues = mapOf(
        GRADIENT_COLORS to listOf("#B0C9FF", "#457CF1"),
        ICON_COLOR to "#0003a3",
        ACTION_COLOR to "#830ceb"
    )
    private val uiValues = mutableMapOf<String, Any>()

    fun buildConfig(): MutableMap<String, Any> {
        val config = defaultValues.toMutableMap()

        colorKeys.forEach { key ->
            get(key)?.let {
                config[key] = it
            }
        }
        listOf("portraitImageSrc", "landscapeImageSrc").forEach { key ->
            get(key)?.let {
                config[key] = it
            }
        }
        return config
    }

    fun putFromUi(key: String, value: Any) {
        uiValues[key] = value
    }

    fun get(key: String): Any? = uiValues[key]

    fun removeFromUi(key: String) {
        uiValues.remove(key)
    }

    fun hasConfig(): Boolean {
        return buildConfig().isNotEmpty()
    }

    fun reset() {
        uiValues.clear()
    }
}
