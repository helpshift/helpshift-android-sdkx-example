package com.helpshift.liteyagami.ui.screens.userHubScreen

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


fun Long.toDisplayDate(): String {

    val formatter = SimpleDateFormat(
        "dd-MM-yyyy",
        Locale.getDefault()
    )

    return formatter.format(Date(this))
}

/** Status / error strings for UserHub login */
object UserHubLoginValidationMessages {
    const val NO_IDENTITIES = "No identities added."
    const val SECRET_KEY_EMPTY = "Secret key is empty"
    const val ERROR_GENERATING_TOKEN = "Error generating token..."
    const val SECRET_OR_TOKEN_FAILED = "Secret might be empty or token generation failed"
    const val PASTE_TOKEN_REQUIRED = "Enter JWT token"
    const val IDENTITY_FIELDS_REQUIRED = "Identifier and value are required"
    const val METADATA_FIELDS_REQUIRED = "Metadata key and value are required"
    const val LOGIN_DATA_KEY_REQUIRED = "Login data key is required"
    const val LOGIN_IN_PROGRESS = "In progress..."
    const val LOGIN_SUCCESS = "User login with identity successful"

    fun tokenFailureMessage(manualMode: Boolean, hasIdentities: Boolean): String {
        return when {
            manualMode && hasIdentities -> SECRET_OR_TOKEN_FAILED
            manualMode -> NO_IDENTITIES
            else -> PASTE_TOKEN_REQUIRED
        }
    }
}
