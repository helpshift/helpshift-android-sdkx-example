package com.helpshift.liteyagami.ui.screens.emailUidLoginScreen

data class EmailUidLoginUiState(
    val generatedToken: String = "",
    val enableAuth: Boolean = false,
    val isLoading: Boolean = false
)