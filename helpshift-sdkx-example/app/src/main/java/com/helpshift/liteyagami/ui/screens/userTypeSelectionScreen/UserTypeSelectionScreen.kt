package com.helpshift.liteyagami.ui.screens.userTypeSelectionScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.helpshift.liteyagami.ui.components.UserTypeSelectionCard
import com.helpshift.liteyagami.ui.components.LoginTypeCard
import com.helpshift.liteyagami.ui.theme.AppBackground
import com.helpshift.liteyagami.ui.theme.Highlight
import com.helpshift.liteyagami.ui.theme.Surface
import com.helpshift.liteyagami.ui.theme.TextPrimary
import com.helpshift.liteyagami.ui.theme.White
import com.helpshift.liteyagami.user.LoginType

@Composable
fun UserTypeSelectionScreen(
    viewModel: UserTypeSelectionViewModel
) {
    val selectedLoginType by viewModel
        .selectedLoginType
        .collectAsState()

    val listState = rememberLazyListState()

    Scaffold(
        containerColor = AppBackground,
        bottomBar = {
            Button(
                onClick = viewModel::onContinueClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    )
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Highlight,
                    contentColor = White
                )
            ) {
                Text(
                    text = "Continue",
                    color = Surface,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

    ) { innerPadding ->

        LazyColumn(
            state = listState,

            modifier = Modifier
                .fillMaxSize()
                .background(AppBackground)
                .padding(innerPadding),

            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 100.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))

                UserTypeSelectionCard()

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Choose login type",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                LoginTypeCard(
                    title = "User Identity",
                    description = "JWT-based login with identifier and metadata",
                    selected = selectedLoginType == LoginType.USER_IDENTITY,
                    onClick = {
                        viewModel.onLoginTypeSelected(
                            LoginType.USER_IDENTITY
                        )
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                LoginTypeCard(
                    title = "Email & User ID",
                    description = "Login using email, name and user ID",
                    selected = selectedLoginType == LoginType.EMAIL_UID,
                    onClick = {
                        viewModel.onLoginTypeSelected(
                            LoginType.EMAIL_UID
                        )
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                LoginTypeCard(
                    title = "Anonymous User",
                    description = "Continue without credentials",
                    selected = selectedLoginType == LoginType.ANONYMOUS,
                    onClick = {
                        viewModel.onLoginTypeSelected(
                            LoginType.ANONYMOUS
                        )
                    }
                )
            }
        }
    }
}