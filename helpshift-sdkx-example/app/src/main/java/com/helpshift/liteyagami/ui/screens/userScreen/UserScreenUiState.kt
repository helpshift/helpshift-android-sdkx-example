package com.helpshift.liteyagami.ui.screens.userScreen


data class UserScreenUiState (
    val showUserHubActions: Boolean = true,

    val masterAttributeState: AttributeSectionState =
        AttributeSectionState(),
    val appAttributeState: AttributeSectionState =
        AttributeSectionState(),
    val stateHolder: Boolean = true
)