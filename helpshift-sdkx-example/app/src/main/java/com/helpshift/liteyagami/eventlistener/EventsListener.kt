package com.helpshift.liteyagami.eventlistener

import android.util.Log
import com.helpshift.Helpshift
import com.helpshift.HelpshiftAuthenticationFailureReason
import com.helpshift.HelpshiftEvent
import com.helpshift.HelpshiftEventsListener
import com.helpshift.liteyagami.InstanceProvider
import com.helpshift.liteyagami.MainApplication
import com.helpshift.liteyagami.mockUserJWTTokenServer.MockBackendUserJWTTokenServer
import com.helpshift.liteyagami.user.ReloginIdentityListener
import com.helpshift.liteyagami.util.StorageConstants.JWT_SECRET_KEY
import com.helpshift.liteyagami.util.StorageConstants.LOGIN_DATA_KEY
import com.helpshift.liteyagami.util.StorageConstants.USER_IDENTITIES_KEY
import com.helpshift.util.JsonUtils
import com.helpshift.util.Utils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class EventsListener: HelpshiftEventsListener {

    companion object {
        private val _eventsFlow = MutableSharedFlow<HelpshiftEventData>()
        val eventsFlow = _eventsFlow.asSharedFlow()
        const val TAG = "DemoEventsListener"
    }

    override fun onEventOccurred(eventName: String, data: MutableMap<String, Any>?) {
        val eventData = HelpshiftEventData(eventName, data?.toMap(), System.currentTimeMillis())
        MainApplication.appCoroutineScope.launch {
            _eventsFlow.emit(eventData)
        }

        if (HelpshiftEvent.USER_SESSION_EXPIRED == eventName) {
            reloginUser();
        }
    }

    override fun onUserAuthenticationFailure(authFailureReason: HelpshiftAuthenticationFailureReason?) {
        Log.e(TAG, "Error in user authentication: " + authFailureReason?.name)

        val eventData = HelpshiftEventData(authFailureReason?.name, HashMap(), System.currentTimeMillis())
        MainApplication.appCoroutineScope.launch {
            _eventsFlow.emit(eventData)
        }
    }

    private fun reloginUser() {
        Log.d(TAG, "Trying to relogin user");

        Utils.executeWithDelay({
            val storage = InstanceProvider.getInstance().appStorage
            val userIdentityJson = storage.storageGet(USER_IDENTITIES_KEY, "")
            val loginDataJson = storage.storageGet(LOGIN_DATA_KEY, "")

            val userIdentities = JsonUtils.jsonStringToMap(userIdentityJson)
            val loginConfig = JsonUtils.jsonStringToMap(loginDataJson)
            val secret = storage.storageGet(JWT_SECRET_KEY)

            MockBackendUserJWTTokenServer.initSecretKey(secret)
            try {
                // Add some delay to imitate server latency
                Thread.sleep(2000)
            }
            catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
            }

            // If empty identities then it will be an anonymous login
            if (Utils.isEmpty(userIdentities)) {
                Log.d(TAG, "Relogin: Anonymous user");
                Helpshift.loginWithIdentity("", loginConfig, ReloginIdentityListener())
                return@executeWithDelay
            }

            // Remove iat since last used may have expired.
            userIdentities.remove("iat");

            val latestUserIdentityJson = JsonUtils.mapToJsonString(userIdentities);
            val calendarInstance = Calendar.getInstance();
            calendarInstance.setTimeInMillis(System.currentTimeMillis() - 60 * 60 * 1000);
            val token = MockBackendUserJWTTokenServer.generateJWTForUser(latestUserIdentityJson, calendarInstance);

            Log.d(TAG, "Relogin: JWT user");
            Helpshift.loginWithIdentity(token, loginConfig, ReloginIdentityListener());
        }, 1000);
    }
}