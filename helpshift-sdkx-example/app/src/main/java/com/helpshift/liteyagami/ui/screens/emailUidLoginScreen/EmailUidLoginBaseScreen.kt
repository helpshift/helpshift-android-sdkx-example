package com.helpshift.liteyagami.ui.screens.emailUidLoginScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.helpshift.liteyagami.ui.components.AppBar
import com.helpshift.liteyagami.ui.theme.AppBackground

@Composable
fun EmailUidLoginBaseScreen(
    viewModel: EmailUidLoginViewModel
) {
    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            AppBar(
                title = "Email & Uid Login",
                onBackPressed = { viewModel.onBackPressed() }
            )
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppBackground)
                .padding(paddingValues)
                .padding(top = 8.dp, start = 8.dp, end = 8.dp)
        ) {
            LazyColumn(
                state = listState
            ) {
                item {
                    EmailUserIdLoginScreen(viewModel)
                }
            }
        }
    }
}
