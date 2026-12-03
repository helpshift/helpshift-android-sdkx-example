package com.helpshift.liteyagami.mockUserJWTTokenServer

import android.util.Log
import com.helpshift.util.JsonUtils
import com.helpshift.util.Utils
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.Jwts.SIG
import java.util.Calendar
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

object MockBackendUserJWTTokenServer {
    private const val TAG = "MckBckndUsrJWTSrvr"
    private var secretKey: String? = null

    /**
     * Secret key is supposed to be stored in backend only but since we are mocking in demo app
     * we need to update it here from the app UI
     * @param secret
     */
    @JvmStatic
    fun initSecretKey(secret: String?) {
        secretKey = secret
    }

    @JvmStatic
    fun generateJWTForUser(userIdentityJSON: String?, calendarInstance: Calendar?): String {
        try {
            if (Utils.isEmpty(userIdentityJSON)) {
                Log.d(TAG, "No identities added.")
                return ""
            }

            val identities = JsonUtils.jsonStringToMap(userIdentityJSON)

            /**
             * Validate Identities for the user in the actual backend of your application and only
             * generate the JWT token
             */

            // IAT date should be within 24 hrs of current time. If not set, then set it now.
            val calendar = calendarInstance?: Calendar.getInstance()
            calendar.setTimeInMillis(System.currentTimeMillis() - 60 * 60 * 1000)

            val hashedSecretKey: SecretKey = SecretKeySpec(secretKey?.toByteArray(), "HmacSHA256")
            val jwtHeader = Jwts.header().add("alg", "HS256").add("typ", "JWT").build()
            val identityJWTToken: String = Jwts.builder().header().add(jwtHeader).and().claims(identities)
                .issuedAt(calendar.time).signWith(hashedSecretKey, SIG.HS256).compact()

            Log.d(TAG, "identity JWT Token: $identityJWTToken")
            return identityJWTToken
        } catch (e: Exception) {
            Log.e(TAG, "No Such Algorithm Found", e)
        }
        return ""
    }
}
