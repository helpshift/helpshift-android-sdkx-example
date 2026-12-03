package com.helpshift.liteyagami.ui.screens.configScreen

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.helpshift.liteyagami.InstanceProvider
import com.helpshift.liteyagami.storage.AppStorage
import com.helpshift.liteyagami.storage.StorageConstants
import com.helpshift.liteyagami.storage.StorageConstants.CONVERSATION_PREFILL_TEXT
import com.helpshift.liteyagami.storage.StorageConstants.FIRST_USER_MESSAGE
import com.helpshift.liteyagami.storage.StorageConstants.INITIATE_CHAT_ON_LOAD
import com.helpshift.liteyagami.storage.StorageConstants.KEY_CIFS
import com.helpshift.liteyagami.storage.StorageConstants.KEY_ENABLE_FULL_PRIVACY
import com.helpshift.liteyagami.storage.StorageConstants.KEY_ISSUE_TAGS
import com.helpshift.log.HSLogger
import com.helpshift.util.JsonUtils
import com.helpshift.liteyagami.util.LoadingImageUtil
import com.helpshift.liteyagami.util.LoadingConfigUtil
import com.helpshift.liteyagami.util.Utils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONObject

class ConfigScreenViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            ConfigScreenUIState()
        )

    val uiState =
        _uiState.asStateFlow()

    //UI data
    var tags by mutableStateOf("")
    var userMessage by mutableStateOf("")
    var conversationPrefilledText by mutableStateOf("")
    var isFullPrivacySelected by mutableStateOf(false)
    var isChatOnLoadSelected by mutableStateOf(false)
    var customConfigKey by mutableStateOf("")
    var customConfigValue by mutableStateOf("")
    var cifKey by mutableStateOf("")
    var cifValue by mutableStateOf("")
    var appStorage: AppStorage = InstanceProvider.getInstance().appStorage

    //Business Data
    private val genericConfigs =
        mutableMapOf<String?, Any?>()
    private val cifs =
        mutableMapOf<String?, Any?>()

    init {
        restoreStoredData()
        updatePreview()
    }


    fun onTagsValueChange(changedTags: String) {
        tags = changedTags
        updatePreview()
        appStorage.storageSet(KEY_ISSUE_TAGS, tags)
    }

    fun onUserMessageChange(changedUserMsg: String) {
        userMessage = changedUserMsg
        updatePreview()
        appStorage.storageSet(FIRST_USER_MESSAGE, userMessage)
    }

    fun onConversationPrefilledTextChange(changedConversationPrefilledText: String) {
        conversationPrefilledText = changedConversationPrefilledText
        updatePreview()
        appStorage.storageSet(CONVERSATION_PREFILL_TEXT, conversationPrefilledText)
    }

    fun onChatOnLoadChange(check: Boolean) {
        isChatOnLoadSelected = check
        updatePreview()
        appStorage.storageSet(INITIATE_CHAT_ON_LOAD, isChatOnLoadSelected)
    }

    fun onFullPrivacyCheckChange(check: Boolean) {
        isFullPrivacySelected = check
        updatePreview()
        appStorage.storageSet(KEY_ENABLE_FULL_PRIVACY, isFullPrivacySelected)
    }

    fun onConfigKeyChange(it: String) {
        customConfigKey = it
        updatePreview()
    }

    fun onConfigValueChange(it: String) {
        customConfigValue = it
        updatePreview()
    }

    fun onCifKeyChange(it: String) {
        cifKey = it
        updatePreview()
    }

    fun onCifValueChange(it: String) {
        cifValue = it
        updatePreview()
    }

    fun onAttributeTypeChanged(attribute: String) {
        _uiState.update {
            it.copy(
                attributeType = attribute
            )
        }
        updatePreview()
    }

    fun onLoadingImageTypeChanged(context: Context, type: String) {
        val key = uiState.value.loadingImageKey
        val source = uiState.value.loadingImageSource
        if (key.isBlank()) {
            _uiState.update { it.copy(loadingImageType = type) }
            return
        }
        _uiState.update { it.copy(loadingImageType = type) }
        val pickedUri = LoadingConfigUtil.get(sourceKey(key)) as? Uri
        setLoadingImage(
            key,
            type,
            LoadingImageUtil.readImage(
                context,
                source,
                type,
                pickedUri,
                uiState.value.loadingImageAssetName,
                uiState.value.loadingDrawableName,
                uiState.value.loadingImagePath
            )
        )
    }

    fun onLoadingImageKeyChanged(key: String) {
        _uiState.update {
            it.copy(
                loadingImageKey = key,
                loadingImageSource = "",
                loadingImageType = "",
                loadingImageAssetName = "",
                loadingDrawableName = "",
                loadingImagePath = "",
                loadingImageValue = ""
            )
        }
        updatePreview()
    }

    fun onLoadingImageSourceChanged(source: String) {
        _uiState.update {
            it.copy(
                loadingImageSource = source,
                loadingImageType = if (source == LoadingImageUtil.PATH_SOURCE) {
                    LoadingImageUtil.PATH
                } else {
                    ""
                },
                loadingImageAssetName = "",
                loadingDrawableName = "",
                loadingImagePath = "",
                loadingImageValue = ""
            )
        }
    }

    fun onLoadingImageAssetNameChanged(context: Context, name: String) {
        _uiState.update { it.copy(loadingImageAssetName = name) }
        val state = uiState.value
        if (
            state.loadingImageKey.isNotBlank() &&
            state.loadingImageType.isNotBlank()
        ) {
            setLoadingImage(
                state.loadingImageKey,
                state.loadingImageType,
                LoadingImageUtil.readImage(
                    context,
                    state.loadingImageSource,
                    state.loadingImageType,
                    LoadingConfigUtil.get(sourceKey(state.loadingImageKey)) as? Uri,
                    name,
                    state.loadingDrawableName,
                    state.loadingImagePath
                )
            )
        }
    }

    fun onLoadingDrawableNameChanged(context: Context, name: String) {
        _uiState.update { it.copy(loadingDrawableName = name) }
        val state = uiState.value
        if (
            state.loadingImageKey.isNotBlank() &&
            state.loadingImageType.isNotBlank()
        ) {
            setLoadingImage(
                state.loadingImageKey,
                state.loadingImageType,
                LoadingImageUtil.readImage(
                    context,
                    state.loadingImageSource,
                    state.loadingImageType,
                    LoadingConfigUtil.get(sourceKey(state.loadingImageKey)) as? Uri,
                    state.loadingImageAssetName,
                    name,
                    state.loadingImagePath
                )
            )
        }
    }

    fun onLoadingImagePathChanged(context: Context, path: String) {
        _uiState.update {
            it.copy(
                loadingImagePath = path,
                loadingImageType = LoadingImageUtil.PATH
            )
        }
        val state = uiState.value
        if (path.isBlank()) {
            if (state.loadingImageKey.isNotBlank()) {
                LoadingConfigUtil.removeFromUi(state.loadingImageKey)
            }
            _uiState.update { it.copy(loadingImageValue = "") }
            updatePreview()
            return
        }
        if (
            state.loadingImageKey.isNotBlank() &&
            state.loadingImageType.isNotBlank()
        ) {
            setLoadingImage(
                state.loadingImageKey,
                LoadingImageUtil.PATH,
                LoadingImageUtil.readImage(
                    context,
                    state.loadingImageSource,
                    LoadingImageUtil.PATH,
                    LoadingConfigUtil.get(sourceKey(state.loadingImageKey)) as? Uri,
                    state.loadingImageAssetName,
                    state.loadingDrawableName,
                    path
                )
            )
        }
    }

    fun setPickedLoadingImage(context: Context, uri: Uri) {
        val key = uiState.value.loadingImageKey
        val type = uiState.value.loadingImageType
        if (key.isBlank() || uiState.value.loadingImageSource.isBlank()) {
            return
        }
        LoadingConfigUtil.putFromUi(sourceKey(key), uri)
        if (type.isBlank()) {
            setLoadingImage(key, LoadingImageUtil.URI, uri)
            return
        }
        setLoadingImage(
            key,
            type,
            LoadingImageUtil.readImage(
                context,
                uiState.value.loadingImageSource,
                type,
                uri,
                uiState.value.loadingImageAssetName,
                uiState.value.loadingDrawableName
            )
        )
    }

    fun resetLoadingImage() {
        LoadingConfigUtil.reset()
        _uiState.update {
            it.copy(
                loadingImageKey = "",
                loadingImageSource = "",
                loadingImageType = "",
                loadingImageAssetName = "",
                loadingDrawableName = "",
                loadingImagePath = "",
                loadingImageValue = "",
                loadingConfigKey = "",
                loadingConfigColor = "",
                loadingGradientColors = emptyList()
            )
        }
        updatePreview()
    }

    private fun setLoadingImage(key: String, type: String, image: Any?) {
        if (image == null) {
            return
        }
        LoadingConfigUtil.putFromUi(key, image)
        _uiState.update {
            it.copy(
                loadingImageKey = key,
                loadingImageType = type,
                loadingImageValue = Utils.displayValue(image)
            )
        }
        updatePreview()
    }

    private fun sourceKey(key: String): String = "$key.source"

    fun onLoadingConfigKeyChanged(key: String) {
        val storedValue = LoadingConfigUtil.buildConfig(
        )[key]
        _uiState.update {
            it.copy(
                loadingConfigKey = key,
                loadingConfigColor = if (storedValue is String) storedValue else "",
                loadingGradientColors = if (storedValue is List<*>) {
                    storedValue.filterIsInstance<String>()
                } else {
                    emptyList()
                }
            )
        }
    }

    fun onLoadingConfigColorChanged(color: String) {
        _uiState.update { it.copy(loadingConfigColor = color) }
    }

    fun addLoadingConfigColor() {
        val key = uiState.value.loadingConfigKey
        val color = uiState.value.loadingConfigColor.trim()
        if (!Utils.isValidColor(color)) {
            return
        }
        if (key == "gradientColors") {
            val colors = uiState.value.loadingGradientColors + color
            LoadingConfigUtil.putFromUi(key, colors)
            _uiState.update { it.copy(loadingGradientColors = colors, loadingConfigColor = "") }
        } else {
            LoadingConfigUtil.putFromUi(key, color)
        }
        updatePreview()
    }

    fun removeLoadingConfigColor(color: String) {
        val colors = uiState.value.loadingGradientColors - color
        if (colors.isEmpty()) {
            LoadingConfigUtil.removeFromUi("gradientColors")
        } else {
            LoadingConfigUtil.putFromUi("gradientColors", colors)
        }
        _uiState.update { it.copy(loadingGradientColors = colors) }
        updatePreview()
    }

    fun addCif() {
        if (
            cifKey.isBlank() ||
            cifValue.isBlank() ||
            uiState.value.attributeType.isBlank()
        ) {
            return
        }

        if (uiState.value.attributeType.equals("null", true)) {
            _uiState.update { it.copy(attributeType = "") }
            return
        }

        val value: Any =
            if (uiState.value.attributeType == "date") {
                cifValue.toLongOrNull() ?: return
            } else {
                cifValue
            }

        val currentCif = mapOf<String, Any>(
            "type" to uiState.value.attributeType,
            "value" to value
        )

        cifs[cifKey] = currentCif

        cifKey = ""
        cifValue = ""
        _uiState.update {
            it.copy(
                attributeType = ""
            )
        }
        persistCIFMap(cifs)
        updatePreview()
    }

    fun addCustomConfig() {

        if (
            customConfigKey.isBlank() ||
            customConfigValue.isBlank()
        ) {
            return
        }

        genericConfigs[customConfigKey] =
            parseValue(customConfigValue)

        customConfigKey = ""
        customConfigValue = ""

        persistGenericConfig(genericConfigs)
        updatePreview()
    }

    fun resetConfig() {

        tags = ""
        appStorage.storageSet(StorageConstants.KEY_ISSUE_TAGS, "");

        userMessage = ""
        appStorage.storageSet(StorageConstants.FIRST_USER_MESSAGE, "");

        conversationPrefilledText = ""
        appStorage.storageSet(StorageConstants.CONVERSATION_PREFILL_TEXT, "");

        isFullPrivacySelected = false
        appStorage.storageSet(KEY_ENABLE_FULL_PRIVACY, isFullPrivacySelected)

        isChatOnLoadSelected = false
        appStorage.storageSet(INITIATE_CHAT_ON_LOAD, isChatOnLoadSelected)

        customConfigKey = ""
        customConfigValue = ""

        cifKey = ""
        cifValue = ""

        genericConfigs.clear()
        cifs.clear()

        _uiState.value = ConfigScreenUIState()
        LoadingConfigUtil.reset()

        resetStoredConfigData()
        updatePreview()
    }

    private fun updatePreview() {

        val config = mutableMapOf<String, Any>()
        config.putAll(
            genericConfigs.filterKeys { it != null }
                .filterValues { it != null }
                .mapKeys { it.key!! }
                .mapValues { it.value!! }
        )
        config["fullPrivacy"] = isFullPrivacySelected
        config["initiateChatOnLoad"] = isChatOnLoadSelected
        if (tags.isNotBlank()) {
            config["tags"] =
                tags.split(",")
                    .map { it.trim() }
                    .toTypedArray()
        }
        config["initialUserMessage"] = userMessage.trim()
        config["conversationPrefillText"] = conversationPrefilledText.trim()
        if (cifs.isNotEmpty()) { config["cifs"] = cifs }
        val loadingPreview = LoadingConfigUtil.buildConfig(
        )
            .mapValues { (key, value) ->
                if (key == "portraitImageSrc" || key == "landscapeImageSrc") {
                    HSLogger.d("ConfigScreen" , "value $value")
                    if (value is Uri){
                        Utils.displayValue(value)
                    } else {
                        Utils.displayValue(value)
                    }
                } else {
                    value
                }
            }
            .toMutableMap()
        config["loadingConfig"] = loadingPreview

        val configPreview: String =
            JSONObject(config as Map<*, *>)
                .toString(4)
        updateUIConfigPreview(configPreview)
    }

    private fun parseValue(value: String): Any {
        val parseValue = value.trim()
        return when {
            parseValue.equals("true", ignoreCase = true) -> true
            parseValue.equals("false", ignoreCase = true) -> false

            parseValue.toIntOrNull() != null ->
                parseValue.toInt()

            parseValue.toLongOrNull() != null ->
                parseValue.toLong()

            parseValue.toDoubleOrNull() != null ->
                parseValue.toDouble()

            else -> parseValue
        }
    }

    private fun updateUIConfigPreview(preview: String) {
        _uiState.update {
            it.copy(configPreview = preview)
        }
    }

    private fun resetStoredConfigData() {
        genericConfigs.clear()
        persistGenericConfig(genericConfigs)

        cifs.clear()
        persistCIFMap(cifs)
    }

    private fun persistCIFMap(cifs: MutableMap<String?, Any?>) {
        val json: String? = if (cifs.isEmpty()) {
            "{}"
        } else {
            JsonUtils.mapToJsonString<String?, Any?>(cifs)
        }

        appStorage.storageSet(KEY_CIFS, json)
    }

    private fun getConfigJsonString(config: MutableMap<String?, Any?>): String {
        val jsonObject = JSONObject(config)
        return jsonObject.toString()
    }

    private fun persistGenericConfig(genericConfig: MutableMap<String?, Any?>) {
        appStorage.storageSet(StorageConstants.GENERIC_CONFIG, getConfigJsonString(genericConfig))
    }

    private fun restoreStoredData() {

        tags = appStorage.storageGet(KEY_ISSUE_TAGS, "") ?: ""
        userMessage = appStorage.storageGet(FIRST_USER_MESSAGE, "") ?: ""
        conversationPrefilledText = appStorage.storageGet(CONVERSATION_PREFILL_TEXT, "") ?: ""
        isFullPrivacySelected = appStorage.storageGetBoolean(KEY_ENABLE_FULL_PRIVACY)
        isChatOnLoadSelected = appStorage.storageGetBoolean(INITIATE_CHAT_ON_LOAD, false)

        try {
            val genericConfigData = appStorage.storageGet(StorageConstants.GENERIC_CONFIG, "{}") ?: "{}"

            val genericJson = JSONObject(genericConfigData)
            genericJson.keys().forEach { key -> genericConfigs[key] = genericJson.get(key) }

            val cifData = appStorage.storageGet(KEY_CIFS,"{}") ?: "{}"
            val cifJson = JSONObject(cifData)
            cifs.putAll(JsonUtils.toMap(cifJson))

        } catch (e: Exception) {
            HSLogger.d("ConfigScreenViewModel", "Unable to restore stored data form storage $e.toString()")
        }
    }
}