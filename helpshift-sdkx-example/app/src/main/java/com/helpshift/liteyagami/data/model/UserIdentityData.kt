package com.helpshift.liteyagami.data.model

data class UserIdentityData(
    val identities: List<Map<String, Any>> = emptyList(),
    val metadata: Map<String, Any> = emptyMap(),
    val loginData: Map<String, Any> = emptyMap(),
    val userIdentity: Map<String, Any> = emptyMap(),
    val identityToken: String = ""
)