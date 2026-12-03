package com.helpshift.liteyagami.ui.screens.userHubScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PermIdentity
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Token
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.helpshift.liteyagami.ui.components.SDKInfoTitle
import com.helpshift.liteyagami.ui.theme.AppBackground
import com.helpshift.liteyagami.ui.theme.Highlight
import com.helpshift.liteyagami.ui.theme.White
import java.util.Calendar

@Composable
fun UserHubLoginScreen(
    viewModel: UserHubLoginViewModel,
    modifier: Modifier
) {
    val uiState by viewModel
        .uiState
        .collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .background(AppBackground)
            .padding(8.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppBackground),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = uiState.enterManualDataMode,
                    onClick = {
                        viewModel.onUpdateMode(true)
                    },
                )

                Text(
                    text = "Enter Data Manually",
                    modifier = Modifier.clickable {
                        viewModel.onUpdateMode(true)
                    }
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = !uiState.enterManualDataMode,
                    onClick = {
                        viewModel.onUpdateMode(false)
                    }
                )

                Text(
                    text = "Paste JWT Token",
                    modifier = Modifier.clickable {
                        viewModel.onUpdateMode(false)
                    }
                )
            }
        }

        if (uiState.enterManualDataMode) {
            CollectIdentityDataCard(viewModel, uiState)
            Spacer(modifier = Modifier.height(8.dp))
            SecretKeyPlaceHolderCard(viewModel, uiState)
            Spacer(modifier = Modifier.height(8.dp))
            CollectMetaDataCard(uiState, viewModel)
        } else {
            CollectJWTTokenCard(viewModel, uiState)
        }

        Spacer(modifier = Modifier.height(8.dp))
        CollectLoginDataCard(uiState, viewModel)
        Spacer(modifier = Modifier.height(8.dp))
        if (uiState.loginStatus.isNotBlank()) {
            Text(
                text = uiState.loginStatus,
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
        ShowButtonRow(viewModel)
    }
}

@Composable
fun CollectIdentityDataCard(
    viewModel: UserHubLoginViewModel,
    uiState: UserHubLoginUiState
) {
    SDKInfoTitle(
        "Identity Fields",
        Icons.Default.PermIdentity,
        "collect identity card",
    ) {

        Column() {

            IdentityRow(
                title = "Identifier",
                value = uiState.identifierKey,
                placeholder = "Add identifier",
                onValueChange = viewModel::onIdentifierChange
            )


            IdentityRow(
                title = "Value",
                value = uiState.identifierValue,
                placeholder = "Add value",
                onValueChange = viewModel::onValueChange
            )


            IatRow(
                date = uiState.iat.toDisplayDate(),
                onDateSelected = viewModel::updateIatDate,
                onAddIdentityClick = viewModel::addIdentity
            )

            HorizontalDivider()

            SelectionContainer {
                Text(
                    text = uiState.identitiesPreview,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Black,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
fun CollectMetaDataCard(
    uiState: UserHubLoginUiState,
    viewModel: UserHubLoginViewModel
) {
    SDKInfoTitle(
        "Meta Data",
        Icons.Default.Info,
        "CollectMetaData"
    ) {
        Column() {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                TextField(
                    value = uiState.metaDataKey,
                    onValueChange = viewModel::onMetaDataKeyChanged,
                    placeholder = {
                        Text(
                            text = "Key"
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White
                    )
                )

                TextField(
                    value = uiState.metaDataValue,
                    onValueChange = viewModel::onMetaDataValChanged,
                    placeholder = {
                        Text(
                            text = "Value"
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White
                    )
                )

                Button(
                    onClick = viewModel::addMetaData,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Highlight,
                        contentColor = White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Add",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }


            SelectionContainer {
                Text(
                    text = uiState.metadataPreview,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Black,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun IdentityRow(
    title: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.SemiBold
        )

        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(placeholder)
            },
            modifier = Modifier
                .weight(1.4f)
                .height(48.dp),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White
            )
        )
    }
}


@Composable
private fun IatRow(
    date: String,
    onDateSelected: (
        year: Int,
        month: Int,
        day: Int
    ) -> Unit,
    onAddIdentityClick: () -> Unit
) {

    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = "IAT",
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            text = date,
            style = MaterialTheme.typography.bodyLarge
        )

        Button(
            onClick = {
                val calendar = Calendar.getInstance()
                android.app.DatePickerDialog(
                    context,
                    { _, year, month, day ->

                        onDateSelected(
                            year,
                            month,
                            day
                        )
                    },
                    with(calendar) { get(Calendar.YEAR) },
                    with(calendar) { get(Calendar.MONTH) },
                    with(calendar) { get(Calendar.DAY_OF_MONTH) }
                ).show()
            },
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Highlight,
                contentColor = White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Change")
        }


        Button(
            onClick = onAddIdentityClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = Highlight,
                contentColor = White
            ),
            contentPadding = PaddingValues(0.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Add Identity")
        }
    }
}

@Composable
fun CollectJWTTokenCard(
    viewModel: UserHubLoginViewModel,
    uiState: UserHubLoginUiState
) {

    SDKInfoTitle(
        "JWT Token",
        Icons.Default.Token,
        "jwt token login"
    ) {

        TextField(
            value = uiState.jwtToken,
            onValueChange = viewModel::onChangeJwtToken,
            placeholder = {
                Text(
                    text = "Enter JWT Token here"
                )
            },
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            maxLines = 4,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White
            )
        )

    }
}

@Composable
fun SecretKeyPlaceHolderCard(
    viewModel: UserHubLoginViewModel,
    uiState: UserHubLoginUiState
) {
    SDKInfoTitle(
        "Secret Key",
        Icons.Default.Security,
        "Secret key info"
    ) {
        TextField(
            value = uiState.secretKey,
            onValueChange = viewModel::onSecretKeyChange,
            placeholder = {
                Text(
                    text = "Enter Secret key from dashboard"
                )
            },
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
                .height(48.dp),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White
            )
        )
    }
}


@Composable
fun CollectLoginDataCard(
    uiState: UserHubLoginUiState,
    viewModel: UserHubLoginViewModel
) {
    SDKInfoTitle(
        "Login Data",
        Icons.Default.Person,
        "loginData"
    ) {
        Column() {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                TextField(
                    value = uiState.loginDataKey,
                    onValueChange = viewModel::onLoginDataKeyChanged,
                    placeholder = {
                        Text(
                            text = "Key"
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White
                    )
                )

                TextField(
                    value = uiState.loginDataValue,
                    onValueChange = viewModel::onLoginDataValChanged,
                    placeholder = {
                        Text(
                            text = "Value"
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White
                    )
                )

                Button(
                    onClick = viewModel::addLoginData,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Highlight,
                        contentColor = White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Add",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

            }

            SelectionContainer {
                Text(
                    text = uiState.loginDataPreview,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Black,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }

}

@Composable
fun ShowButtonRow(
    viewModel: UserHubLoginViewModel
) {
    Row(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Button(
            onClick = viewModel::loginWithIdentity,
            colors = ButtonDefaults.buttonColors(
                containerColor = Highlight,
                contentColor = White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = "Login")
        }

        Button(
            onClick = viewModel::resetData,
            colors = ButtonDefaults.buttonColors(
                containerColor = Highlight,
                contentColor = White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = "Reset Data")
        }

        Button(
            onClick = viewModel::anonIdentityLogin,
            colors = ButtonDefaults.buttonColors(
                containerColor = Highlight,
                contentColor = White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = "Anon Login")
        }
    }
}

