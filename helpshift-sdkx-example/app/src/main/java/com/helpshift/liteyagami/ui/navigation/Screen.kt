package com.helpshift.liteyagami.ui.navigation

sealed class Screen (val route : String){
    object UserTypeSelectionScreen : Screen("userTypeSelection")
    object EmailUserIdLoginScreen : Screen("EmailUidLoginBaseScreen")
    object UserIdentityLoginScreen : Screen("UserIdentityLogin")
    object HomeScreen : Screen("homeScreen")
    object SplashScreen : Screen("splashScreen")
    object MainScreen: Screen("mainScreen")
}