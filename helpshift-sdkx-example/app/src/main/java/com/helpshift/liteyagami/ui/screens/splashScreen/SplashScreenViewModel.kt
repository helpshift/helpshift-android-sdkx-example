package com.helpshift.liteyagami.ui.screens.splashScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.helpshift.liteyagami.InstanceProvider
import com.helpshift.liteyagami.storage.AppStorage
import com.helpshift.liteyagami.util.StorageConstants
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class SplashScreenViewModel : ViewModel() {

    private val _event =
        Channel<SplashScreenNavigationEvents>()
    val event =
        _event.receiveAsFlow()

    var appStorage: AppStorage = InstanceProvider.getInstance().appStorage

    fun navigateToDestinationScreen() {
        val isLoggedIn = getLoginStatus()
        viewModelScope.launch {
            if (!isLoggedIn) {
                _event.send(
                    SplashScreenNavigationEvents.NavigateToUserTypeSelectionScreen
                )
            } else {
                _event.send(
                    SplashScreenNavigationEvents.NavigateToHomeScreen
                )
            }
        }
    }

    fun getLoginStatus(): Boolean {
        return appStorage.storageGetBoolean(StorageConstants.IS_LOGGED_IN, false)
    }
}