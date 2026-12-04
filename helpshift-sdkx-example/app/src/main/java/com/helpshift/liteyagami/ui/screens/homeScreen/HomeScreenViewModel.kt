package com.helpshift.liteyagami.ui.screens.homeScreen

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.helpshift.HSDebugLog
import com.helpshift.Helpshift
import com.helpshift.HelpshiftEvent
import com.helpshift.liteyagami.InstanceProvider
import com.helpshift.liteyagami.config.SampleAppConfig
import com.helpshift.liteyagami.eventlistener.EventsListener
import com.helpshift.liteyagami.eventlistener.DemoAppEventsListener
import com.helpshift.liteyagami.storage.AppStorage
import com.helpshift.liteyagami.storage.StorageConstants
import com.helpshift.liteyagami.util.copyToClipboard
import com.helpshift.liteyagami.util.LoadingConfigUtil
import com.helpshift.log.HSLogger
import com.helpshift.util.JsonUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject

class HomeScreenViewModel : ViewModel() {

    var faqId by mutableStateOf("")
    var faqSectionId by mutableStateOf("")
    var breadcrumbId by mutableStateOf("")
    var tag by mutableStateOf("")
    var message by mutableStateOf("")
    var pauseInAppFlag by mutableStateOf(false)
    var fetchFromRemote by mutableStateOf(false)
    val appStorage: AppStorage = InstanceProvider.getInstance().appStorage
    var shouldShowUnreadDialog: Boolean = false
    private val _uiState = MutableStateFlow(HomeScreenUIState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            EventsListener.eventsFlow.collect { event ->

                if (event.eventName ==
                    HelpshiftEvent.RECEIVED_UNREAD_MESSAGE_COUNT
                ) {

                    val count = event.data?.get(HelpshiftEvent.DATA_MESSAGE_COUNT)?.toString()?.toIntOrNull() ?: 0

                    if (shouldShowUnreadDialog) {
                        _uiState.update {
                            it.copy(
                                unreadCount = count,
                                showUnreadCountDialog = true
                            )
                        }
                        shouldShowUnreadDialog = false
                    } else {
                        _uiState.update {
                            it.copy(unreadCount = count)
                        }
                    }
                }
            }
        }

        viewModelScope.launch {
            DemoAppEventsListener.tokenFlow.collect { token ->
                _uiState.update { it.copy(pushToken = token) }
            }
        }

        uiState.value.pushToken = getPushToken()
    }

    fun onFaqSectionIdChanged(it: String) {
        faqSectionId = it
    }

    fun onFaqIdChanged(it: String) {
        faqId = it
    }

    fun onBreadcrumbChange(it: String) {
        breadcrumbId = it
    }

    fun onTagChange(it: String) {
        tag = it
    }

    fun onMessageChange(it: String) {
        message = it
    }

    fun onLanguageCodeChange(languageCode: String) {
        _uiState.update {
            it.copy(
                languageCode = languageCode
            )
        }
    }

    fun onDebugLevelChange(level: String) {
        _uiState.update {
            it.copy(
                debugLevel = level
            )
        }
    }

    fun onInappFlagChanged(flag: Boolean) {
        pauseInAppFlag = flag
        _uiState.update {
            it.copy(
                isInAppPaused = flag
            )
        }
    }

    fun onFetchNotificationFlagChanged(flag: Boolean) {
        fetchFromRemote = flag
        _uiState.update {
            it.copy(
                shouldFetchNotifFromServer = flag
            )
        }
    }

    fun showConversation(activity: Activity) {
        Helpshift.showConversation(activity, getHelpshiftConfig(activity))
    }

    fun showHelpCenter(activity: Activity) {
        Helpshift.showFAQs(activity, getHelpshiftConfig(activity))
    }

    fun showFaqSection(activity: Activity, sectionId: String) {
        if(faqSectionId.isBlank()) {
            return
        }
        Helpshift.showFAQSection(activity, sectionId, getHelpshiftConfig(activity))
        faqSectionId = ""
    }

    fun showSingleFaq(activity: Activity, publishId: String) {
        if(faqId.isBlank()) {
            return
        }
        Helpshift.showSingleFAQ(activity, publishId, getHelpshiftConfig(activity))
        faqId = ""
    }

    fun setLanguage(language: String) {
        if(language.isBlank() || language.equals("null", true)) {
            _uiState.update { it.copy(languageCode = "") }
            return
        }
        Helpshift.setLanguage(language)
        _uiState.update {
            it.copy(
                languageCode = ""
            )
        }
    }

    fun leaveBreadCrumb() {
        if (breadcrumbId.isBlank()) {
            return
        }
        Helpshift.leaveBreadCrumb(breadcrumbId)
        breadcrumbId = ""
    }

    fun clearBreadCrumbs() {
        Helpshift.clearBreadCrumbs()
    }

    fun handleAddDebugLog(level: String) {
        if (tag.isBlank() || message.isBlank()) {
            return
        }

        when (level) {
            "Verbose" -> HSDebugLog.v(tag, message)
            "Debug" -> HSDebugLog.d(tag, message)
            "Info" -> HSDebugLog.i(tag, message)
            "Warn" -> HSDebugLog.w(tag, message)
            "Error" -> HSDebugLog.e(tag, message)
            else -> {}
        }

        tag = ""
        message = ""
    }

    fun pauseDisplayInAppNotification() {
        Helpshift.shouldPauseInAppNotification(pauseInAppFlag)
    }

    fun unreadMessageCount() {
        shouldShowUnreadDialog = true
        Helpshift.requestUnreadMessageCount(fetchFromRemote)
    }

    private fun getHelpshiftConfig(context: Context): Map<String, Any> {
        val config = mutableMapOf<String, Any>()

        try {
            val genericConfigData =
                appStorage.storageGet(StorageConstants.GENERIC_CONFIG, "{}") ?: "{}"
            val genericJson = JSONObject(genericConfigData)

            genericJson.keys().forEach { key ->
                config[key] = genericJson[key]
            }
        } catch (e: Exception) {
            HSLogger.d("HomeScreenViewModel", "Failed to restore generic config: ${e.message}")
        }

        config["fullPrivacy"] =
            appStorage.storageGetBoolean(StorageConstants.KEY_ENABLE_FULL_PRIVACY)
        config["initiateChatOnLoad"] =
            appStorage.storageGetBoolean(StorageConstants.INITIATE_CHAT_ON_LOAD, false)
        config["initialUserMessage"] =
            appStorage.storageGet(StorageConstants.FIRST_USER_MESSAGE, "") ?: ""
        config["conversationPrefillText"] =
            appStorage.storageGet(StorageConstants.CONVERSATION_PREFILL_TEXT, "") ?: ""
        config["loadingConfig"] = buildLoadingConfig()

        val tags = appStorage.storageGet(StorageConstants.KEY_ISSUE_TAGS, "") ?: ""

        if (tags.isNotBlank()) {
            config["tags"] =
                tags.split(",")
                    .map { it.trim() }
                    .toTypedArray()
        }

        try {
            val cifData = appStorage.storageGet(StorageConstants.KEY_CIFS, "{}") ?: "{}"
            val cifMap = JsonUtils.toMap(JSONObject(cifData))
            if (cifMap.isNotEmpty()) {
                config["cifs"] = cifMap
            } else {
                config["cifs"] = SampleAppConfig.defaultCIFs()
            }

        } catch (e: Exception) {
            HSLogger.d("HomeScreenViewModel", "Failed to restore CIFs: ${e.message}")
        }

        return config
    }

    fun dismissUnreadCountDialog() {
        _uiState.update {
            it.copy(showUnreadCountDialog = false)
        }
    }

    fun getPushToken(): String {
        return appStorage.storageGet(StorageConstants.PUSH_TOKEN, "Not available") ?: "Not available"
    }

    fun copyContentToClipboard(context: Context, data: String) {
        copyToClipboard(context, data)
    }

    fun getActiveUerType(): String {
        return appStorage.storageGet(com.helpshift.liteyagami.util.StorageConstants.LOGIN_USER_TYPE)
            .orEmpty()
            .ifBlank { "Legacy Anon" }
    }

    private fun buildLoadingConfig(): Map<String, Any> {
        return LoadingConfigUtil.buildConfig()
    }
}