package com.helpshift.liteyagami.ui.screens.userTypeSelectionScreen

sealed class UserTypeNavigationEvent {

    object NavigateToEmail :
        UserTypeNavigationEvent()

    object NavigateToUserIdentity :
        UserTypeNavigationEvent()

    object NavigateToHome :
        UserTypeNavigationEvent()
}