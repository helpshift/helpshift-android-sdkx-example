package com.helpshift.liteyagami.util

import android.os.Build
import android.util.Log
import android.widget.TextView
import com.helpshift.liteyagami.InstanceProvider
import com.helpshift.util.Utils
import org.json.JSONObject

object UserUtils {
    const val TAG = "Helpshift_UserUtils"
    const val  USER_TYPE = "userType"
    const val  LOGIN_DATA = "loginData"

    @JvmStatic
    fun <V> storeUserInformation(userType: String, loginData: Map<String, V>) {
        try {
            val userInformation = JSONObject()
            removeEmptyValues(loginData)
            userInformation.apply {
                put(USER_TYPE, userType)
                put(LOGIN_DATA, loginData)
            }
            InstanceProvider.getInstance().appStorage.storageSet(StorageConstants.CURRENT_USER, userInformation.toString())
        } catch (e: Exception) {
            Log.e(TAG, "Failed to store sample user information", e)
            throw IllegalStateException(e)
        }
    }

    private fun <K, V> removeEmptyValues(map: Map<K, V>) {
        val iterator = map.entries.iterator() as MutableIterator
        while (iterator.hasNext()) {
            val value = iterator.next().value
            if (value is String && Utils.isEmpty(value)) {
                iterator.remove()
            }
        }
    }

    private fun getUserInformation(): Map<String, String> {
        val userInformation = HashMap<String, String>()

        try {
            val userInformationString = InstanceProvider.getInstance().appStorage.storageGet(StorageConstants.CURRENT_USER, "{}")
            val userInfoJSON = JSONObject(userInformationString)
            val userType = userInfoJSON.optString(USER_TYPE, "")
            val loginData = userInfoJSON.optString(LOGIN_DATA, "")

            userInformation.apply {
                put(USER_TYPE, userType)
                put(LOGIN_DATA, loginData)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get sample app user information", e)
        }

        return userInformation
    }

    @JvmStatic
    fun setUserInformation(userTypeTextView: TextView, userInformationTextView: TextView) {
        val userInformation = getUserInformation()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return

        try {
            userTypeTextView.text = Utils.getOrDefault(userInformation, USER_TYPE, "{}")
            val loginDataString = Utils.getOrDefault(userInformation, LOGIN_DATA, "{}")
            if (!Utils.isEmpty(loginDataString)) {
                userInformationTextView.text = JSONObject(loginDataString).toString()
            }

        } catch (e: Exception) {
            Log.e(TAG, "Failed to set sample app information in view", e)
        }
    }
}