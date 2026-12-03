package com.helpshift.liteyagami.ui.screens.mainScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.helpshift.Helpshift
import com.helpshift.liteyagami.InstanceProvider
import com.helpshift.liteyagami.storage.AppStorage
import com.helpshift.liteyagami.util.StorageConstants
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class MainScreenViewModel: ViewModel() {

    val appStorage: AppStorage = InstanceProvider.getInstance().appStorage
    private val _event = Channel<MainScreenEvents>()
    val event = _event.receiveAsFlow()

    fun onEvent(navigationEvent: MainScreenEvents) {
        viewModelScope.launch {
            _event.send(
                navigationEvent
            )
        }
    }

    fun logout() {
        Helpshift.logout()
        appStorage.storageSet(StorageConstants.IS_LOGGED_IN, false)
        appStorage.storageSet(StorageConstants.LOGIN_USER_TYPE, "")
        appStorage.storageSet(StorageConstants.IS_USER_HUB_USER, false)
        viewModelScope.launch {
            _event.send(MainScreenEvents.Logout)
        }
    }

    fun isUserNavEnabled(): Boolean {
        return appStorage.storageGetBoolean(StorageConstants.IS_USER_HUB_USER, true)
    }
}