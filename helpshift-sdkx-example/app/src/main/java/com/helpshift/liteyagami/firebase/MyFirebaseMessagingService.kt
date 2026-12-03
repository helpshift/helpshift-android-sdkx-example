package com.helpshift.liteyagami.firebase

import android.text.TextUtils
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.helpshift.Helpshift
import com.helpshift.liteyagami.InstanceProvider
import com.helpshift.liteyagami.eventlistener.DemoAppEventsListener
import com.helpshift.liteyagami.NotificationRepository
import com.helpshift.log.HSLogger
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MyFirebaseMessagingService: FirebaseMessagingService() {

    companion object {
        const val TAG = "HelpshiftSDK_Push"
    }

    private var repository: NotificationRepository? = null

    override fun onMessageReceived(message: RemoteMessage) {
        repository = InstanceProvider.getInstance().notificationRepository

        // Handling push notification from Helpshift.
        // This handling is for notifications sent from Helpshift when agent replies to an issue from Helpshift dashboard.
        if ("helpshift" == message.data["origin"]) {
            Helpshift.handlePush(message.data)
        }

        //Adding current time in copy of data to show Push Notifications
        //Note : data is modified by adding time
        HSLogger.d(TAG, "Payload from push notification. \n ${message.data}")
        addTime(message.data)
        repository?.addPayload(JSONObject(message.data as MutableMap<Any?, Any?>))
    }

    override fun onNewToken(token: String) {
        HSLogger.d(TAG, "Push token received: $token")

        val appStorage = InstanceProvider.getInstance().appStorage
        val pushToken = appStorage.storageGet(com.helpshift.liteyagami.storage.StorageConstants.PUSH_TOKEN, "")

        if (TextUtils.isEmpty(pushToken) || !pushToken.equals(token)) {
            appStorage.storageSet(com.helpshift.liteyagami.storage.StorageConstants.PUSH_TOKEN, token)
            Helpshift.registerPushToken(token)
            DemoAppEventsListener.onPushTokenReceived(token)
        }
    }

    private fun addTime(obj: MutableMap<String, String> ) {
        obj["time"] = System.currentTimeMillis().toString()
    }
}