package com.helpshift.liteyagami

import android.app.Application
import android.os.Build
import android.text.TextUtils
import android.util.Log
import com.helpshift.Helpshift
import com.helpshift.UnsupportedOSVersionException
import com.helpshift.liteyagami.config.SampleAppConfig
import com.helpshift.liteyagami.eventlistener.EventsListener
import com.helpshift.liteyagami.eventlistener.HelpshiftEventsFlow
import com.helpshift.liteyagami.proactive_engagement.ProactiveLocalAPIConfigProvider
import com.helpshift.liteyagami.util.createChannel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

open class MainApplication: Application() {

    companion object {
        const val TAG = "MainApplication"
        val appCoroutineScope = CoroutineScope(Dispatchers.Default)
    }

    override fun onCreate() {
        super.onCreate()
        InstanceProvider.initInstance(this)

        //creating notification channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createChannel(
                this, SampleAppConfig.CHANNEL_ID,
                R.raw.custom_notification, "Lite SDK Channel"
            )
            createChannel(
                this, SampleAppConfig.PRO_ACTIVE_SUPPORT_CHANNEL_ID,
                R.raw.proactive_channel_sound, "Proactive Support Notifications Channel"
            )
            createChannel(
                this, SampleAppConfig.PRO_ACTIVE_ENGAGEMENT_CHANNEL_ID,
                R.raw.proactive_channel_sound, "Proactive Engagement Notifications Channel"
            )
        }

        val storage = InstanceProvider.getInstance().appStorage
        var domain: String? = storage.storageGet(SampleAppConfig.DOMAIN_KEY)
        var platformId: String? = storage.storageGet(SampleAppConfig.PLATFORM_ID_KEY)

        if (TextUtils.isEmpty(domain) || TextUtils.isEmpty(platformId)) {
            domain = SampleAppConfig.DOMAIN.trim()
            platformId = SampleAppConfig.PLATFORM_ID.trim()
        }

        if (!SampleAppConfig.IS_INSTALL_CALL_DELAYED) {
            try {
                Helpshift.install(this, platformId?: "", domain?: "", SampleAppConfig.installConfig)
            } catch (e: UnsupportedOSVersionException) {
                Log.e(TAG, "install() called on the OS version: " + Build.VERSION.SDK_INT + " is not supported")
            }
        }


        Helpshift.setHelpshiftEventsListener(EventsListener())
        HelpshiftEventsFlow.startCollectingEvents()
        Helpshift.setProactivePushNotificationDefaults(SampleAppConfig.proactivePushNotificationDefaults)
        Helpshift.setHelpshiftProactiveConfigCollector(ProactiveLocalAPIConfigProvider())
    }
}