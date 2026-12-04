package com.helpshift.liteyagami.ui.screens.userHubScreen

data class UserHubLoginUiState(
    val enterManualDataMode: Boolean = true,

    val identifierKey: String = "",
    val identifierValue: String = "",

    val metaDataKey: String = "",
    val metaDataValue: String = "",

    val loginDataKey: String = "",
    val loginDataValue: String = "",

    val jwtToken: String = "",
    val secretKey: String = "",

    val iat: Long = System.currentTimeMillis(),

    val identitiesPreview: String = "{}",
    val loginDataPreview: String = "{}",
    val metadataPreview: String = "{}",

    val loginStatus: String = "",
)