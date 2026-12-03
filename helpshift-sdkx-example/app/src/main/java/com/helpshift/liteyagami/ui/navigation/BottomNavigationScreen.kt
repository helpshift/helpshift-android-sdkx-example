package com.helpshift.liteyagami.ui.navigation

sealed class BottomNavScreen(
    val route: String,
) {
    object Home : BottomNavScreen(
        "home",
    )

    object User : BottomNavScreen(
        "user",
    )

    object Config : BottomNavScreen(
        "config",
    )

    object Notification : BottomNavScreen(
        "notif",
    )
}