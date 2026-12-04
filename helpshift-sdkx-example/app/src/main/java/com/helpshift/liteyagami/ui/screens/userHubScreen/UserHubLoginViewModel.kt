package com.helpshift.liteyagami.ui.screens.userHubScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.helpshift.Helpshift
import com.helpshift.HelpshiftUserLoginEventsListener
import com.helpshift.liteyagami.InstanceProvider
import com.helpshift.liteyagami.data.model.UserIdentityData
import com.helpshift.liteyagami.mockUserJWTTokenServer.MockBackendUserJWTTokenServer
import com.helpshift.liteyagami.mockUserJWTTokenServer.MockBackendUserJWTTokenServer.generateJWTForUser
import com.helpshift.liteyagami.storage.AppStorage
import com.helpshift.liteyagami.util.StorageConstants
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Calendar

class UserHubLoginViewModel : ViewModel() {

    val TAG: String = "UserHubLogin Screen"

    private val _uiState = MutableStateFlow(
        UserHubLoginUiState(
            iat = (System.currentTimeMillis() - 60 * 60 * 1000)
        )
    )

    val uiState =
        _uiState.asStateFlow()

    private val _event =
        Channel<UserHubLoginEvent>()

    val event =
        _event.receiveAsFlow()

    private var userIdentityData = UserIdentityData()
    val appStorage: AppStorage = InstanceProvider.getInstance().appStorage

    init {
        restoreSecretKey()
    }

    fun onBackPressed() {
        viewModelScope.launch {
            _event.send(
                UserHubLoginEvent.NavigateBack
            )
        }
    }

    fun onUpdateMode(enterManualDataMode: Boolean) {
        _uiState.update {
            it.copy(enterManualDataMode = enterManualDataMode)
        }
    }

    fun onValueChange(value: String) {
        _uiState.update {
            it.copy(identifierValue = value)
        }
    }

    fun onIdentifierChange(identifierKey: String) {
        _uiState.update {
            it.copy(identifierKey = identifierKey)
        }
    }

    fun onChangeJwtToken(jwt: String) {
        _uiState.update {
            it.copy(jwtToken = jwt)
        }
    }

    fun addMetaData() {

        val key = uiState.value.metaDataKey.trim()
        val value = uiState.value.metaDataValue.trim()

        if (key.isBlank() || value.isBlank()) {
            showStatus(UserHubLoginValidationMessages.METADATA_FIELDS_REQUIRED)
            return
        }

        val updatedMetadata = userIdentityData.metadata + (key to value)
        userIdentityData = userIdentityData.copy(
            metadata = updatedMetadata
        )

        _uiState.update {
            it.copy(
                metaDataKey = "",
                metaDataValue = "",
                metadataPreview = JSONObject(updatedMetadata).toString(4)
            )
        }
    }

    fun onMetaDataKeyChanged(key: String) {
        _uiState.update {
            it.copy(metaDataKey = key)
        }
    }

    fun onMetaDataValChanged(value: String) {
        _uiState.update {
            it.copy(metaDataValue = value)
        }
    }

    fun onSecretKeyChange(key: String) {
        MockBackendUserJWTTokenServer.initSecretKey(key)
        _uiState.update {
            it.copy(secretKey = key)
        }
    }

    fun onLoginDataKeyChanged(key: String) {
        _uiState.update {
            it.copy(loginDataKey = key)
        }
    }

    fun onLoginDataValChanged(value: String) {
        _uiState.update {
            it.copy(loginDataValue = value)
        }
    }

    fun addLoginData() {

        val key = uiState.value.loginDataKey
        val value = uiState.value.loginDataValue

        if (key.isBlank()) {
            showStatus(UserHubLoginValidationMessages.LOGIN_DATA_KEY_REQUIRED)
            return
        }

        val parsedValue =
            when (value.lowercase()) {
                "true" -> true
                "false" -> false
                else -> value
            }

        val updated =
            userIdentityData.loginData + (key to parsedValue)
        userIdentityData = userIdentityData.copy(
            loginData = updated
        )

        _uiState.update {
            it.copy(
                loginDataKey = "",
                loginDataValue = "",
                loginDataPreview =
                    JSONObject(updated).toString(4)
            )
        }
    }

    fun resetData() {
        userIdentityData = UserIdentityData()
        val selectedMode = _uiState.value.enterManualDataMode
        _uiState.value =
            UserHubLoginUiState(
                enterManualDataMode = selectedMode,
                iat = System.currentTimeMillis() - 3600000
            )
    }

    fun anonIdentityLogin() {
        showStatus(UserHubLoginValidationMessages.LOGIN_IN_PROGRESS)
        Helpshift.loginWithIdentity(
            "",
            HashMap(userIdentityData.loginData),
            object : HelpshiftUserLoginEventsListener {

                override fun onLoginSuccess() {
                    saveUserHubSession("UserHub Anon")
                    showStatus(UserHubLoginValidationMessages.LOGIN_SUCCESS)
                    viewModelScope.launch {
                        _event.send(
                            UserHubLoginEvent.LoginSuccess
                        )
                    }
                }

                override fun onLoginFailure(
                    reason: String,
                    data: MutableMap<String?, String?>?
                ) {
                    showStatus(reason)
                    viewModelScope.launch {
                        _event.send(
                            UserHubLoginEvent.LoginFailed(reason)
                        )
                    }
                }
            }
        )
    }

    fun updateIatDate(
        year: Int,
        month: Int,
        day: Int
    ) {
        val calendar = Calendar.getInstance().apply {
            set(year, month, day)
        }

        _uiState.update {
            it.copy(
                iat = calendar.timeInMillis
            )
        }
    }

    fun addIdentity() {

        val key = uiState.value.identifierKey
        val value = uiState.value.identifierValue

        if (key.isBlank() || value.isBlank()) {
            showStatus(UserHubLoginValidationMessages.IDENTITY_FIELDS_REQUIRED)
            return
        }

        val identity =
            mutableMapOf<String, Any>(
                "identifier" to key,
                "value" to value
            )

        if (userIdentityData.metadata.isNotEmpty()) {
            identity["metadata"] =
                userIdentityData.metadata
        }

        val updated =
            userIdentityData.identities + identity

        userIdentityData = userIdentityData.copy(
            identities = updated,
            metadata = emptyMap()
        )

        _uiState.update {
            it.copy(
                metadataPreview = "{}",
                identifierKey = "",
                identifierValue = "",
                identitiesPreview = createIdentityPreview(updated)
            )
        }
    }

    fun loginWithIdentity() {
        showStatus(UserHubLoginValidationMessages.LOGIN_IN_PROGRESS)

        val token = getCurrentSelectedIdentityToken()

        if (token.isBlank()) {
            showStatus(
                UserHubLoginValidationMessages.tokenFailureMessage(
                    manualMode = _uiState.value.enterManualDataMode,
                    hasIdentities = userIdentityData.identities.isNotEmpty()
                )
            )
            return
        }

        val userIdentity = mapOf(
            "identities" to userIdentityData.identities
        )

        userIdentityData = userIdentityData.copy(
            userIdentity = userIdentity
        )

        userIdentityData = userIdentityData.copy(
            userIdentity = mapOf("identities" to userIdentityData.identities),
            identityToken = token
        )

        Helpshift.loginWithIdentity(
            token,
            HashMap(userIdentityData.loginData),
            object : HelpshiftUserLoginEventsListener {

                override fun onLoginSuccess() {

                    saveUserHubSession("UserHub")
                    showStatus(UserHubLoginValidationMessages.LOGIN_SUCCESS)
                    viewModelScope.launch {
                        _event.send(
                            UserHubLoginEvent.LoginSuccess
                        )
                    }
                }

                override fun onLoginFailure(
                    reason: String,
                    data: MutableMap<String?, String?>?
                ) {
                    val responseTxt = "Login with identity failed, reason: $reason data: $data"
                    showStatus(responseTxt)
                    viewModelScope.launch {
                        _event.send(
                            UserHubLoginEvent.LoginFailed(reason)
                        )
                    }
                }
            }
        )
    }

    private fun getCurrentSelectedIdentityToken(): String {
        return if (_uiState.value.enterManualDataMode) {
            createIdentityJwtToken()
        } else {
            _uiState.value.jwtToken
        }
    }

    private fun createIdentityJwtToken(): String {

        if (userIdentityData.identities.isEmpty()) {
            showStatus(UserHubLoginValidationMessages.NO_IDENTITIES)
            return ""
        }

        if (uiState.value.secretKey.isBlank()) {
            showStatus(UserHubLoginValidationMessages.SECRET_KEY_EMPTY)
            return ""
        }

        val payloadJson =
            JSONObject(
                mapOf(
                    "identities" to userIdentityData.identities
                )
            ).toString()

        val token = generateJWTForUser(
            payloadJson,
            Calendar.getInstance().apply {
                timeInMillis = uiState.value.iat
            }
        )
        if (token.isBlank()) {
            showStatus(UserHubLoginValidationMessages.ERROR_GENERATING_TOKEN)
            return ""
        }
        return token
    }

    private fun createIdentityPreview(
        identities: List<Map<String, Any>>
    ): String {

        val payload = mapOf(
            "identities" to identities,
            "iat" to uiState.value.iat / 1000
        )

        return JSONObject(payload).toString(4)
    }

    fun saveUserHubSession(userType: String) {
        appStorage.storageSet(StorageConstants.IS_LOGGED_IN, true)
        appStorage.storageSet(StorageConstants.LOGIN_USER_TYPE, userType)
        appStorage.storageSet(StorageConstants.IS_USER_HUB_USER, true)
    }

    private fun showStatus(message: String) {
        _uiState.update { it.copy(loginStatus = message) }
    }

    private fun restoreSecretKey() {
        val storedSecret = appStorage.storageGet(StorageConstants.JWT_SECRET_KEY).orEmpty()
        if (storedSecret.isBlank()) return
        MockBackendUserJWTTokenServer.initSecretKey(storedSecret)
        _uiState.update { it.copy(secretKey = storedSecret) }
    }
}
