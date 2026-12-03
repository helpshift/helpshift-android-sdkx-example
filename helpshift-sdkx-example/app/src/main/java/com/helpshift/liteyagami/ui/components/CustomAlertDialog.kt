package com.helpshift.liteyagami.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.helpshift.liteyagami.ui.theme.AppTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomAlertDialog(showDialog: Boolean,
                      onDismissRequest: () -> Unit,
                      modifier: Modifier = Modifier,
                      dismissTitle: String = "",
                      confirmTitle: String = "Confirm",
                      onConfirm: () -> Unit,
                      content: @Composable () -> Unit) {

    if (!showDialog) return

    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        Card(shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()) {

            Column(verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start,
                modifier = Modifier.fillMaxWidth().padding(20.dp)) {

                content()

                Spacer(modifier = Modifier.padding(top = 24.dp))

                Row(horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()) {

                    Button(onClick = onDismissRequest,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier.padding(end = 2.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(dismissTitle, style = AppTypography.bodyLarge,
                            color = Color.Gray,
                            fontSize = 14.sp)
                    }

                    Button(onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier.padding(end = 2.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)) {
                        Text(confirmTitle, style = AppTypography.bodyLarge,
                            color = Color.Gray,
                            fontSize = 14.sp)
                    }
                }
            }
        }
    }
}