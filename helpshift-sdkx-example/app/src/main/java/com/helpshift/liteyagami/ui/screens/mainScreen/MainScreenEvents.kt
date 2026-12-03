package com.helpshift.liteyagami.ui.screens.mainScreen

sealed class MainScreenEvents {
    object NavigateHome : MainScreenEvents()
    object NavigateUser : MainScreenEvents()
    object NavigateConfig: MainScreenEvents()
    object NavigateNotif: MainScreenEvents()
    object Logout: MainScreenEvents()
}
