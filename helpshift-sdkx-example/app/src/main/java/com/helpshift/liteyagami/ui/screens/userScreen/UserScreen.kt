package com.helpshift.liteyagami.ui.screens.userScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.helpshift.liteyagami.ui.components.AppAttributeCard
import com.helpshift.liteyagami.ui.components.MasterAttributeCard
import com.helpshift.liteyagami.ui.theme.AppBackground

@Composable
fun UserScreen(
    viewModel: UserScreenViewModel
) {

    val rememberState = LazyListState()
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(8.dp)
    ) {

        LazyColumn(
            state = rememberState,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                MasterAttributeCard(
                    uiState.masterAttributeState,
                    viewModel,
                    uiState.showUserHubActions,
                    Modifier
                )
            }
            item {
                AppAttributeCard(
                    uiState.appAttributeState,
                    viewModel,
                    uiState.showUserHubActions,
                    Modifier
                )
            }
        }
    }
}