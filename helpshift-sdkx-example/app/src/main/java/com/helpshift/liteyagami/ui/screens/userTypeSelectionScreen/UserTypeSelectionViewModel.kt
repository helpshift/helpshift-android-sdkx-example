package com.helpshift.liteyagami.ui.screens.userTypeSelectionScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.helpshift.liteyagami.user.LoginType
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class UserTypeSelectionViewModel : ViewModel() {

    private val _selectedLoginType =
        MutableStateFlow(LoginType.USER_IDENTITY)

    val selectedLoginType =
        _selectedLoginType.asStateFlow()

    private val _navigationEvent =
        Channel<UserTypeNavigationEvent>()

    val navigationEvent =
        _navigationEvent.receiveAsFlow()

    fun onLoginTypeSelected(loginType: LoginType) {
        _selectedLoginType.value = loginType
    }

    fun onContinueClick() {
        viewModelScope.launch {
            when (_selectedLoginType.value) {

                LoginType.EMAIL_UID -> {
                    _navigationEvent.send(
                        UserTypeNavigationEvent.NavigateToEmail
                    )
                }

                LoginType.USER_IDENTITY -> {
                    _navigationEvent.send(
                        UserTypeNavigationEvent.NavigateToUserIdentity
                    )
                }

                LoginType.ANONYMOUS -> {
                    _navigationEvent.send(
                        UserTypeNavigationEvent.NavigateToHome
                    )
                }
            }
        }
    }
}