package com.helpshift.liteyagami.ui.screens.userHubScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.helpshift.liteyagami.ui.components.AppBar
import com.helpshift.liteyagami.ui.theme.AppBackground

@Composable
fun UserHubLoginBaseScreen(
    viewModel: UserHubLoginViewModel
) {
    Scaffold(
        topBar = {
            AppBar(
                title = "UserHub Login",
                onBackPressed = viewModel::onBackPressed
            )
        }
    ) { paddingValues ->

        UserHubLoginScreen(
            viewModel = viewModel,
            modifier = Modifier
                .fillMaxSize()
                .background(AppBackground)
                .padding(paddingValues)
        )
    }
}