package com.helpshift.liteyagami.ui.screens.emailUidLoginScreen

sealed class EmailUidLoginEvent {

    object LoginSuccess :
        EmailUidLoginEvent()

    data class ShowToast(
        val message: String
    ) : EmailUidLoginEvent()

    object NavigateBack :
        EmailUidLoginEvent()

}