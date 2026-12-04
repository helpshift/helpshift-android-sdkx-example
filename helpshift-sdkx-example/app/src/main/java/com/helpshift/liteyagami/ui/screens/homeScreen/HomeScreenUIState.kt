package com.helpshift.liteyagami.ui.screens.homeScreen

data class HomeScreenUIState (
    var languageCode: String = "",
    var debugLevel: String = "",
    var isInAppPaused: Boolean = false,
    var shouldFetchNotifFromServer: Boolean = false,
    val unreadCount: Int = 0,
    val showUnreadCountDialog: Boolean = false,
    var pushToken: String = ""
)