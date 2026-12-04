package com.helpshift.liteyagami.config

import android.util.Log
import com.helpshift.liteyagami.BuildConfig
import com.helpshift.liteyagami.InstanceProvider
import com.helpshift.liteyagami.R
import com.helpshift.liteyagami.storage.StorageConstants
import com.helpshift.util.ConfigValues
import com.helpshift.util.JsonUtils
import org.json.JSONException
import org.json.JSONObject


object SampleAppConfig {
    // pointed this to production - Gayatri domain - Lite SDK production App
    const val DOMAIN: String = BuildConfig.DOMAIN
    const val PLATFORM_ID: String = BuildConfig.PLATFORM_ID
    const val CHANNEL_ID: String = "LITE_SDK_CHANNEL"
    const val PRO_ACTIVE_SUPPORT_CHANNEL_ID: String = "PROACTIVE_SUPPORT_SDK_CHANNEL"
    const val PRO_ACTIVE_ENGAGEMENT_CHANNEL_ID: String = "PROACTIVE_ENGAGEMENT_SDK_CHANNEL"

    // set this flag to true if want to test the delayed install call
    const val IS_INSTALL_CALL_DELAYED: Boolean = false
    const val DOMAIN_KEY: String = "domain"
    const val PLATFORM_ID_KEY: String = "platformId"

    @JvmStatic
    val storedCIFAsConfig: Map<String, Any>
        get() {
            val config: MutableMap<String, Any> = HashMap()
            try {
                val storage = InstanceProvider.getInstance().appStorage
                config["cifs"] = JsonUtils.toMap(JSONObject(storage.storageGet(StorageConstants.KEY_CIFS, "{}")))
            } catch (e: JSONException) {
                Log.e("Helpshift", "Error reading stored CIFs", e)
            }
            return config
        }

    @JvmStatic
    val installConfig: Map<String, Any>
        get() {
            val config: MutableMap<String, Any> = HashMap()
            config["enableLogging"] = true
            config["notificationSoundId"] = R.raw.custom_notification
            config["notificationIcon"] = R.drawable.hs__chat_icon
            config["notificationChannelId"] = CHANNEL_ID
            config["notificationLargeIcon"] = R.drawable.airplane

            // Uncomment to use lock screen orientation config
            //config.put("screenOrientation", ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            if (IS_INSTALL_CALL_DELAYED) {
                config[ConfigValues.MANUAL_LIFECYCLE_TRACKING] = true
            }
            return config
        }

    @JvmStatic
    fun defaultCIFs(): Map<String, Any> {
        val cifMap: MutableMap<String, Any> = HashMap()

        cifMap["joining_date"] = createMap("date", 1505927361535L)
        cifMap["stock_level"] = createMap("number", "1505")
        cifMap["employee_name"] = createMap("singleline", "Bugs helpshift")
        cifMap["is_pro"] = createMap("checkbox", "true")

        return cifMap
    }

    val proactivePushNotificationDefaults: Map<String, Any>
        get() {
            val defaults: MutableMap<String, Any> = HashMap()

            defaults["largeNotificationIconId"] = R.drawable.proactive_large_notification_id
            defaults["notificationIconId"] = R.drawable.proactive_icon
            defaults["soundId"] = R.raw.proactive_default_sound
            defaults["proactiveSupportChannelId"] = PRO_ACTIVE_SUPPORT_CHANNEL_ID
            defaults["proactiveEngageChannelId"] = PRO_ACTIVE_ENGAGEMENT_CHANNEL_ID

            return defaults
        }

    private fun createMap(type: String, value: Any): Map<String, Any> {
        val map: MutableMap<String, Any> = HashMap()
        map["type"] = type
        map["value"] = value
        return map
    }
}
