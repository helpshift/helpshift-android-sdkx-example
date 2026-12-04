package com.helpshift.liteyagami.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CopyAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Token
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.helpshift.liteyagami.R
import com.helpshift.liteyagami.ui.screens.configScreen.GenericDropDown
import com.helpshift.liteyagami.ui.screens.homeScreen.HomeScreenViewModel
import com.helpshift.liteyagami.ui.screens.userScreen.AttributeData
import com.helpshift.liteyagami.ui.screens.userScreen.AttributeSectionState
import com.helpshift.liteyagami.ui.screens.userScreen.UserScreenViewModel
import com.helpshift.liteyagami.ui.theme.AppTypography
import com.helpshift.liteyagami.ui.theme.PurplePrimary
import org.json.JSONObject

@Composable
fun ActionItems(
    title: String,
    icon: ImageVector,
    singleLine: Boolean = false,
    onClick: () -> Unit
) {
    val maxi = if (singleLine) 264 else 128
    Card(
        modifier = Modifier
            .padding(end = 16.dp)
            .background(color = Color.White)
            .heightIn(min = 36.dp, max = 96.dp)
            .widthIn(min = 48.dp, max = maxi.dp)
            .clickable {
                onClick.invoke()
            },
        shape = RoundedCornerShape(4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .background(color = Color.White)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = icon, "Icon",
                tint = Color.Blue,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                title,
                style = AppTypography.titleMedium,
                overflow = TextOverflow.Visible
            )
        }
    }
}

@Composable
fun ActionItemWithInput(
    title: String,
    icon: ImageVector,
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShowInputTextBox(
            textFieldValue = value,
            onValueChange = onValueChange,
            label = label,
            modifier = Modifier.weight(1.0f),
            enableField = true
        )

        ActionItems(
            title = title,
            icon = icon,
            onClick = onClick
        )
    }
}

@Composable
fun MasterAttributeCard(
    state: AttributeSectionState,
    viewModel: UserScreenViewModel,
    enableField: Boolean,
    modifier: Modifier = Modifier
) {
    val attributeList = stringArrayResource(R.array.masterAttributes).toList()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enableField) 1f else 0.7f),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Master Attribute",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 4.dp)
        )

        AttributeSection(
            title = "Master Attributes",
            attributeList = attributeList,
            onAttributeClick = viewModel::onMasterAttributeKeyChanged,
            onAttributeValueChange = viewModel::onMasterAttributeValueChanged,
            addAttribute = viewModel::addMasterAttribute,
            state = state,
            enableField = enableField
        )

        CustomUserFieldSection(
            subtitle = "Add custom key-value pairs in Master attributes",
            onCufKeyChange = viewModel::onMasterCufKeyChanged,
            onCufValueChange = viewModel::onMasterCufValueChanged,
            buttonClick = viewModel::addMasterCuf,
            state = state,
            enableField = enableField
        )

        PreviewSection(
            buttonText = "Update Master Attributes",
            data = viewModel.masterAttributeData,
            enableField,
            onResetClick = { viewModel.resetMasterAttributesData() },
            onUpdateClick = { viewModel.updateMasterAttributes() }
        )

    }
}

private fun buildPreviewJson(
    data: AttributeData,
): String {

    val payload = mutableMapOf<String, Any>()

    payload.putAll(data.attributes)

    if (data.customAttributeUserFields.isNotEmpty()) {
        payload["custom_user_fields"] = data.customAttributeUserFields
    }

    return JSONObject(payload as Map<*, *>)
        .toString(4)
}

@Composable
private fun ConfigSectionHeader(
    title: String,
    subtitle: String,
    icon: ImageVector,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PurplePrimary,
            modifier = Modifier.size(22.dp)
        )

        Column(
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Text(text = title, style = AppTypography.titleMedium)
            Text(text = subtitle, style = AppTypography.bodySmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AttributeSection(
    attributeList: List<String>,
    title: String,
    onAttributeClick: (String) -> Unit,
    onAttributeValueChange: (String) -> Unit,
    addAttribute: () -> Unit,
    state: AttributeSectionState,
    enableField: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color.LightGray),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            ConfigSectionHeader(
                title = title,
                subtitle = "Predefined Helpshift attributes",
                icon = Icons.Default.Person
            )
            Spacer(
                modifier = Modifier.height(4.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GenericDropDown(
                    selectedValue = state.attributeKey,
                    options = attributeList,
                    label = "Attribute",
                    modifier = Modifier.weight(1f),
                ) {
                    onAttributeClick(it)
                }
                ShowInputTextBox(
                    textFieldValue = state.attributeValue,
                    onValueChange = onAttributeValueChange,
                    label = "Value",
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    enableField = enableField
                )

                Button(
                    onClick = addAttribute,
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                    modifier = Modifier.weight(0.7f),
                    enabled = enableField
                ) { Text("Add", color = Color.White, style = MaterialTheme.typography.titleSmall) }
            }
        }
    }
}

@Composable
private fun CustomUserFieldSection(
    subtitle: String,
    onCufKeyChange: (String) -> Unit,
    onCufValueChange: (String) -> Unit,
    buttonClick: () -> Unit,
    state: AttributeSectionState,
    enableField: Boolean
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            1.dp,
            Color.LightGray
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            ConfigSectionHeader(
                title = "Custom User Fields",
                subtitle = subtitle,
                icon = Icons.Default.Edit
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShowInputTextBox(
                    textFieldValue = state.cufKey,
                    onValueChange = onCufKeyChange,
                    label = "Key",
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    enableField = enableField
                )

                ShowInputTextBox(
                    textFieldValue = state.cufValue,
                    onValueChange = onCufValueChange,
                    label = "Value",
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    enableField = enableField
                )

                Button(
                    onClick = buttonClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplePrimary
                    ),
                    enabled = enableField
                ) {
                    Text("Add", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun PreviewSection(
    buttonText: String,
    data: AttributeData,
    enableField: Boolean,
    onResetClick: () -> Unit,
    onUpdateClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            1.dp,
            Color.LightGray
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            ConfigSectionHeader(
                title = "Preview",
                subtitle = "Preview of update request",
                icon = Icons.Default.Code
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFFF7F7F7),
                        RoundedCornerShape(6.dp)
                    )
                    .padding(12.dp)
            ) {

                SelectionContainer {
                    Text(
                        text = buildPreviewJson(data),
                        fontFamily = FontFamily.Monospace,
                        style = AppTypography.bodySmall
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    modifier = Modifier.weight(0.6f),
                    onClick = onResetClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplePrimary
                    ),
                    enabled = enableField
                ) {
                    Text(
                        "Reset Config",
                        color = Color.White
                    )
                }

                Button(
                    modifier = Modifier.weight(1f),
                    onClick = onUpdateClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplePrimary
                    ),
                    enabled = enableField
                ) {
                    Text(
                        buttonText,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun AppAttributeCard(
    state: AttributeSectionState,
    viewModel: UserScreenViewModel,
    enableField: Boolean,
    modifier: Modifier = Modifier
) {
    val attributeList = stringArrayResource(R.array.appAttributes).toList()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enableField) 1f else 0.7f),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "App Attribute",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 4.dp)
        )

        AttributeSection(
            attributeList = attributeList,
            title = "App Attributes",
            onAttributeClick = viewModel::onAppAttributeKeyChanged,
            onAttributeValueChange = viewModel::onAppAttributeValueChanged,
            addAttribute = viewModel::addAppAttribute,
            state = state,
            enableField = enableField
        )

        CustomUserFieldSection(
            "Add custom key-value pairs in App attributes",
            onCufKeyChange = viewModel::onAppCufKeyChanged,
            onCufValueChange = viewModel::onAppCufValueChanged,
            buttonClick = viewModel::addAppCuf,
            state = state,
            enableField = enableField
        )

        PreviewSection(
            buttonText = "Update App Attributes",
            data = viewModel.appAttributeData,
            enableField,
            onResetClick = { viewModel.resetAppAttributesData() },
            onUpdateClick = { viewModel.updateAppAttributes() }
        )
    }
}

@Composable
fun SDKDataRowItemView(
    title: String,
    description: String = "",
    titleIcon: ImageVector,
    data: String,
    topBorderRadius: Dp = 0.dp,
    bottomBorderRadius: Dp = 0.dp
) {

    Row(
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .border(
                0.5.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(
                    topStart = topBorderRadius,
                    topEnd = topBorderRadius,
                    bottomStart = bottomBorderRadius,
                    bottomEnd = bottomBorderRadius
                )
            ),
    ) {

        Row(
            modifier = Modifier
                .weight(2f)
                .padding(8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = titleIcon, description,
                modifier = Modifier
                    .padding(4.dp)
                    .size(18.dp), tint = Color.Blue
            )

            Text(
                title, modifier = Modifier.padding(4.dp),
                style = AppTypography.titleMedium
            )
        }

        Spacer(
            modifier = Modifier
                .fillMaxHeight()
                .width(0.5.dp)
                .background(Color.LightGray)
        )
        Text(
            data, modifier = Modifier
                .weight(3f)
                .padding(4.dp)
        )
    }
}

@Composable
fun SDKUserPushInformation(viewModel: HomeScreenViewModel) {
    val uiState = viewModel.uiState.collectAsState()
    val context = LocalContext.current

    SDKInfoTitle(
        "Push Token",
        icon = Icons.Default.Token,
        "firebase push token"
    )
    {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            SelectionContainer(
                modifier = Modifier
                    .weight(7f)
            ) {
                Text(uiState.value.pushToken)
            }

            IconButton(
                onClick = {
                    viewModel.copyContentToClipboard(
                        context,
                        viewModel.getPushToken()
                    )
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.CopyAll,
                    "Copy",
                    tint = Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }

}

@Composable
fun ActionItemWithCheckBoxRow(
    title: String,
    checkBoxTitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        ActionItems(
            title,
            icon,
            onClick = onClick
        )
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange
            )

            Text(
                text = checkBoxTitle,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}