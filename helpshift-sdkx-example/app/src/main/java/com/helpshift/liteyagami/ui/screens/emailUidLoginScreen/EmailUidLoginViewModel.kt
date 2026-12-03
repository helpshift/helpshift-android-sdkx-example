package com.helpshift.liteyagami.ui.screens.emailUidLoginScreen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.helpshift.Helpshift
import com.helpshift.liteyagami.data.model.LegacyLoginData
import com.helpshift.liteyagami.InstanceProvider
import com.helpshift.liteyagami.mockUserAuthServer.MockBackendUserVerificationTokenServer.generateHMAC
import com.helpshift.liteyagami.storage.AppStorage
import com.helpshift.liteyagami.util.StorageConstants
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EmailUidLoginViewModel : ViewModel() {

    var userName by mutableStateOf("")
    var userId by mutableStateOf("")
    var email by mutableStateOf("")
    var secretKey by mutableStateOf("")
    val appStorage: AppStorage = InstanceProvider.getInstance().appStorage

    fun getUserLoginData(): LegacyLoginData {
        return LegacyLoginData(
            userName = userName,
            userId = userId,
            email = email
        )
    }

    private val _uiState =
        MutableStateFlow(
            EmailUidLoginUiState()
        )

    val uiState =
        _uiState.asStateFlow()

    private val _event =
        Channel<EmailUidLoginEvent>()

    val event =
        _event.receiveAsFlow()

    fun onEnableAuthChanged(value: Boolean) {
        _uiState.update {
            it.copy(
                enableAuth = value
            )
        }
    }

    fun generateToken() {

        val legacyLoginData : LegacyLoginData = getUserLoginData()

        if (legacyLoginData.userId.isBlank()) {
            sendToast("User ID required")
            return
        }

        if (secretKey.isBlank()) {
            sendToast("Secret Key required")
            return
        }

        val token = generateHMAC(
            legacyLoginData.userId,
            legacyLoginData.email,
            secretKey
        )

        _uiState.update {
            it.copy(
                generatedToken = token
            )
        }

        sendToast("Token Generated")
    }

    fun login() {

        val state = _uiState.value
        val legacyLoginData : LegacyLoginData = getUserLoginData()
        val loginMap = HashMap<String, String>()

        loginMap["userName"] =
            legacyLoginData.userName

        loginMap["userId"] =
            legacyLoginData.userId

        loginMap["userEmail"] =
            legacyLoginData.email

        if (state.enableAuth) {
            if (state.generatedToken.isBlank()) {
                sendToast(
                    "Generate token first"
                )
                return
            }

            loginMap["userAuthToken"] =
                state.generatedToken
        }

        val loginSuccess =
            Helpshift.login(loginMap)

        viewModelScope.launch {
            if (loginSuccess) {
                saveLegacyUserSession()
                _event.send(
                    EmailUidLoginEvent.LoginSuccess
                )
            } else {
                _event.send(
                    EmailUidLoginEvent.ShowToast(
                        "Login Failed"
                    )
                )
            }
        }
    }

    fun clearAnonUser() {
        Helpshift.clearAnonymousUserOnLogin()
        sendToast(
            "Clear AnonymousUserOnLogin Called"
        )
    }

    fun onBackPressed() {
        viewModelScope.launch {
            _event.send(
                EmailUidLoginEvent.NavigateBack
            )
        }
    }

    private fun sendToast(
        message: String
    ) {
        viewModelScope.launch {
            _event.send(
                EmailUidLoginEvent.ShowToast(
                    message
                )
            )
        }
    }

    fun saveLegacyUserSession() {
        appStorage.storageSet(StorageConstants.IS_LOGGED_IN, true)
        appStorage.storageSet(StorageConstants.LOGIN_USER_TYPE, "Legacy")
    }
}