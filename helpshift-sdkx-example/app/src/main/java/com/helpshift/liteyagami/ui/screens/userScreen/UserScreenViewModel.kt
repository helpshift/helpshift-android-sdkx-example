package com.helpshift.liteyagami.ui.screens.userScreen

import androidx.lifecycle.ViewModel
import com.helpshift.Helpshift
import com.helpshift.liteyagami.InstanceProvider
import com.helpshift.liteyagami.storage.AppStorage
import com.helpshift.liteyagami.util.StorageConstants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class UserScreenViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(UserScreenUiState())
    val uiState = _uiState.asStateFlow()
    var masterAttributeData: AttributeData = AttributeData()
    var appAttributeData: AttributeData = AttributeData()
    var appStorage: AppStorage = InstanceProvider.getInstance().appStorage

    init {
        val isUserHubUser = isUserHubUser()

        _uiState.update {
            it.copy(
                showUserHubActions = isUserHubUser
            )
        }
    }

    fun onMasterAttributeKeyChanged(value: String) {
        _uiState.update {
            it.copy(
                masterAttributeState = it.masterAttributeState.copy(
                    attributeKey = value
                )
            )
        }
    }

    fun onMasterAttributeValueChanged(value: String) {
        _uiState.update {
            it.copy(
                masterAttributeState = it.masterAttributeState.copy(
                    attributeValue = value
                )
            )
        }
    }

    fun onMasterCufKeyChanged(value: String) {
        _uiState.update {
            it.copy(
                masterAttributeState = it.masterAttributeState.copy(
                    cufKey = value
                )
            )
        }
    }

    fun onMasterCufValueChanged(value: String) {
        _uiState.update {
            it.copy(
                masterAttributeState = it.masterAttributeState.copy(
                    cufValue = value
                )
            )
        }
    }

    fun addMasterAttribute() {
        val state = uiState.value.masterAttributeState
        if (state.attributeKey.isBlank()) {
            return
        }
        if (state.attributeKey.equals("null", true)) {
            _uiState.update { it.copy(masterAttributeState = state.copy(attributeKey = "")) }
            return
        }
        val updatedAttributes =
            masterAttributeData.attributes.toMutableMap()
        updatedAttributes[state.attributeKey] =
            state.attributeValue

        _uiState.update {
            it.copy(
                masterAttributeState = state.copy(
                    attributeKey = "",
                    attributeValue = ""
                )
            )
        }
        masterAttributeData.attributes = updatedAttributes
    }

    fun addMasterCuf() {
        val state = uiState.value.masterAttributeState
        if (state.cufKey.isBlank() || state.cufValue.isBlank()) {
            return
        }
        val updatedCufs =
            masterAttributeData.customAttributeUserFields.toMutableMap()

        updatedCufs[state.cufKey] =
            state.cufValue

        _uiState.update {
            it.copy(
                masterAttributeState = state.copy(
                    cufKey = "",
                    cufValue = ""
                )
            )
        }
        masterAttributeData.customAttributeUserFields = updatedCufs
    }

    fun updateMasterAttributes() {

        val payload =
            masterAttributeData.attributes.toMutableMap()

        if (masterAttributeData.customAttributeUserFields.isNotEmpty()) {
            payload["custom_user_fields"] =
                masterAttributeData.customAttributeUserFields
        }

        Helpshift.updateMasterAttributes(payload)
        masterAttributeData = AttributeData()
    }

    fun resetMasterAttributesData() {
        masterAttributeData = AttributeData()
        _uiState.update { it.copy(stateHolder = !uiState.value.stateHolder) }
    }

    //App Attribute Helper Methods
    fun onAppAttributeKeyChanged(value: String) {
        _uiState.update {
            it.copy(
                appAttributeState = it.appAttributeState.copy(
                    attributeKey = value
                )
            )
        }
    }

    fun onAppAttributeValueChanged(value: String) {
        _uiState.update {
            it.copy(
                appAttributeState = it.appAttributeState.copy(
                    attributeValue = value
                )
            )
        }
    }

    fun onAppCufKeyChanged(value: String) {
        _uiState.update {
            it.copy(
                appAttributeState = it.appAttributeState.copy(
                    cufKey = value
                )
            )
        }
    }

    fun onAppCufValueChanged(value: String) {
        _uiState.update {
            it.copy(
                appAttributeState = it.appAttributeState.copy(
                    cufValue = value
                )
            )
        }
    }

    fun addAppAttribute() {

        val state = uiState.value.appAttributeState
        if (state.attributeKey.isBlank()) {
            return
        }
        if (state.attributeKey.equals("null", true)) {
            _uiState.update { it.copy(masterAttributeState = state.copy(attributeKey = "")) }
            return
        }
        val updated = appAttributeData.attributes.toMutableMap()

        updated[state.attributeKey] = state.attributeValue

        _uiState.update {
            it.copy(
                appAttributeState = state.copy(
                    attributeKey = "",
                    attributeValue = ""
                )
            )
        }
        appAttributeData.attributes = updated
    }

    fun addAppCuf() {
        val state = uiState.value.appAttributeState
        val updated = appAttributeData.customAttributeUserFields.toMutableMap()

        if (state.cufKey.isBlank() || state.cufValue.isBlank()) {
            return
        }

        updated[state.cufKey] =
            state.cufValue

        _uiState.update {
            it.copy(
                appAttributeState = state.copy(
                    cufKey = "",
                    cufValue = ""
                )
            )
        }
        appAttributeData.customAttributeUserFields = updated
    }

    fun updateAppAttributes() {

        val payload =
            appAttributeData.attributes.toMutableMap()

        if (appAttributeData.customAttributeUserFields.isNotEmpty()) {
            payload["custom_user_fields"] =
                appAttributeData.customAttributeUserFields
        }

        Helpshift.updateAppAttributes(payload)
        appAttributeData = AttributeData()
    }

    fun resetAppAttributesData() {
        appAttributeData = AttributeData()
        _uiState.update { it.copy(stateHolder = !uiState.value.stateHolder) }
    }

    private fun isUserHubUser(): Boolean {
        return appStorage.storageGetBoolean(StorageConstants.IS_USER_HUB_USER, true)
    }
}