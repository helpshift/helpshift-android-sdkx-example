package com.helpshift.liteyagami

import com.helpshift.liteyagami.storage.AppStorage
import com.helpshift.liteyagami.storage.StorageConstants
import com.helpshift.log.HSLogger
import com.helpshift.util.Utils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class NotificationRepository(private val appStorage: AppStorage) {
    fun addPayload(jsonObj: JSONObject?) {
        val existing = appStorage.storageGet(StorageConstants.PUSH_PAYLOAD_KEY)
        val jsonArray: JSONArray

        try {
            jsonArray = if (Utils.isEmpty(existing)) JSONArray() else JSONArray(existing)

            jsonObj?.put("time", System.currentTimeMillis())
            jsonArray.put(jsonObj)
            appStorage.storageSet(
                StorageConstants.PUSH_PAYLOAD_KEY,
                jsonArray.toString()
            )
            MainApplication.appCoroutineScope.launch {
                _notificationsFlow.emit(jsonObj)
            }
        } catch (e: JSONException) {
            HSLogger.e(TAG, "Error in adding payload to storage", e)
        }
    }

    companion object {
        private const val TAG = "NotificationRepository"
        private val _notificationsFlow = MutableSharedFlow<JSONObject?>()
        val notificationsFlow = _notificationsFlow.asSharedFlow()
    }
}
