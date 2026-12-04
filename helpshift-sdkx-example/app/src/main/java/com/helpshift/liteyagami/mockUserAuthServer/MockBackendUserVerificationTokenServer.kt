package com.helpshift.liteyagami.mockUserAuthServer

import android.util.Base64
import android.util.Log
import com.helpshift.util.Utils
import java.nio.charset.StandardCharsets
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * A mock class to generate user authentication token.
 * This logic/code should be a backend service and should NOT be included in the app's code.
 * The Secret Key should reside on your backend so that it is secure and can be rotated whenever needed.
 */
object MockBackendUserVerificationTokenServer {
    /**
     * Logic to generate user auth token with given data.
     * This logic should be on the backend service of the app and should NOT be included with the app's code
     * @param userId
     * @param email
     * @param appSecretKey This key should reside on your backend. We have used it here only for demo purposes.
     * @return
     */
    @JvmStatic
    fun generateHMAC(userId: String?, email: String?, appSecretKey: String): String {
        var parameter = ""

        if (Utils.isNotEmpty(userId)) {
            parameter += userId
        }
        if (Utils.isNotEmpty(email)) {
            parameter += email
        }

        try {
            val secretKey = SecretKeySpec(appSecretKey.toByteArray(StandardCharsets.UTF_8), "HmacSHA256")
            val mac = Mac.getInstance("HmacSHA256")
            mac.init(secretKey)
            val hmacData = mac.doFinal(parameter.toByteArray(StandardCharsets.UTF_8))
            return Base64.encodeToString(hmacData, Base64.NO_WRAP)
        } catch (e: Exception) {
            Log.e("Helpshift", "Error generating token", e)
        }
        return ""
    }
}
