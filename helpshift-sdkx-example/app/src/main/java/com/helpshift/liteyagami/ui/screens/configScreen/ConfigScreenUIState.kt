package com.helpshift.liteyagami.ui.screens.configScreen

data class ConfigScreenUIState (
    var isLoading: Boolean = false,
    var configPreview: String = "{}",
    var attributeType: String = "",
    var loadingImageKey: String = "",
    var loadingImageSource: String = "",
    var loadingImageType: String = "",
    var loadingImageAssetName: String = "",
    var loadingDrawableName: String = "",
    var loadingImagePath: String = "",
    var loadingImageValue: String = "",
    var loadingConfigKey: String = "",
    var loadingConfigColor: String = "",
    var loadingGradientColors: List<String> = emptyList(),
)