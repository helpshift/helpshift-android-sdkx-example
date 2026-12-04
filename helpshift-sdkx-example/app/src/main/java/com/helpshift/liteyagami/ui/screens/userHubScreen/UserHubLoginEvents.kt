package com.helpshift.liteyagami.ui.screens.userHubScreen

sealed class UserHubLoginEvent {

    object NavigateBack : UserHubLoginEvent()

    object LoginSuccess : UserHubLoginEvent()

    data class LoginFailed(
        val reason: String
    ) : UserHubLoginEvent()

    data class ShowToast(
        val message: String
    ) : UserHubLoginEvent()

}