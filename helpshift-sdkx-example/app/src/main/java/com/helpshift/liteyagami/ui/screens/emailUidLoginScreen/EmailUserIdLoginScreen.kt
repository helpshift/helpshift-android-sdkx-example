package com.helpshift.liteyagami.ui.screens.emailUidLoginScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Login
import androidx.compose.ui.unit.dp
import com.helpshift.liteyagami.ui.components.SDKInfoTitle
import com.helpshift.liteyagami.ui.theme.*

@Composable
fun EmailUserIdLoginScreen(
    viewModel: EmailUidLoginViewModel
) {

    val uiState by viewModel
        .uiState
        .collectAsState()

    SDKInfoTitle(
        "Legacy User Login",
        Icons.Default.Login,
        "Legacy Login"
    ) {


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Surface)
                .padding(18.dp)
        ) {
            OutlinedTextField(
                value = viewModel.userName,
                onValueChange = {
                    viewModel.userName = it
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("User Name") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = viewModel.userId,
                onValueChange = {
                    viewModel.userId = it
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("User ID") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = viewModel.email,
                onValueChange = {
                    viewModel.email = it
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email Address") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Checkbox(
                    checked = uiState.enableAuth,
                    onCheckedChange = {
                        viewModel.onEnableAuthChanged(it)
                    }
                )

                Text(
                    text = "Enable Identity Verification",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            if (uiState.enableAuth) {

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = viewModel.secretKey,
                        onValueChange = {
                            viewModel.secretKey = it
                        },
                        modifier = Modifier.weight(2f),
                        label = { Text("Secret Key") },
                        singleLine = true
                    )

                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Highlight,
                            contentColor = White
                        ),
                        onClick = {
                            viewModel.generateToken()
                        }
                    ) {
                        Text(
                            text = "Gnrate Token",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Secret key should be generated from backend in production.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (uiState.generatedToken.isNotBlank()) {
                    Text(
                        text = "Generated token is \n${uiState.generatedToken}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth()
            ) {

                Button(
                    onClick = {
                        viewModel.login()
                    },
                    modifier = Modifier
                        .height(40.dp)
                        .weight(1.0f, true),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Highlight,
                        contentColor = White
                    )
                ) {
                    Text(
                        text = "Login",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = {
                        viewModel.clearAnonUser()
                    },
                    modifier = Modifier
                        .height(40.dp)
                        .weight(1.0f, true),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Highlight,
                        contentColor = White
                    )
                ) {
                    Text(
                        text = "Clear Anon",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
