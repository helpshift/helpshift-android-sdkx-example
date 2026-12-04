package com.helpshift.liteyagami.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.helpshift.liteyagami.ui.theme.AppTypography

@Composable
fun SDKInfoTitle(
    title: String,
    icon: ImageVector,
    iconDescription: String = "Icon",
    action: @Composable (() -> Unit)? = null,
    content: @Composable (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Row(
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = iconDescription,
                    tint = Color.Blue,
                    modifier = Modifier.size(24.dp)
                )

                Text(
                    text = title,
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                    color = Color.Black,
                    style = AppTypography.titleMedium
                )
                action?.invoke()
            }
            content?.invoke()
        }
    }
}

@Composable
fun ShowInputTextBox(
    textFieldValue: String,
    label: String,
    modifier: Modifier,
    enableField: Boolean = true,
    onValueChange: (String) -> Unit,
) {

    TextField(
        value = textFieldValue,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = { Text(label) },
        modifier = modifier,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White
        ),
        enabled = enableField
    )
}