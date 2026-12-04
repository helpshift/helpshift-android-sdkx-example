package com.helpshift.liteyagami.ui.screens.splashScreen

sealed class SplashScreenNavigationEvents {

    object NavigateToUserTypeSelectionScreen : SplashScreenNavigationEvents()

    object NavigateToHomeScreen : SplashScreenNavigationEvents()
}