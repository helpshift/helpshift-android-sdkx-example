package com.helpshift.liteyagami.ui.components

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PermIdentity
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.helpshift.liteyagami.ui.screens.mainScreen.MainScreenEvents
import com.helpshift.liteyagami.ui.screens.mainScreen.MainScreenViewModel
import com.helpshift.liteyagami.ui.theme.AppBarContainer
import com.helpshift.liteyagami.ui.theme.AppColorScheme

data class BottomAppbarItemData(
    val icon: ImageVector,
    val title: String,
    val enabled: Boolean = true,
    val onClick: () -> Unit
)

var dynamicBottomBarItem: BottomAppbarItemData? = null

fun setBottomAppBarItem(item: BottomAppbarItemData) {
    dynamicBottomBarItem = item
}

fun addItemToBottomAppBar(item: BottomAppbarItemData) {
    dynamicBottomBarItem = item
}

@Composable
fun BottomAppBar(viewModel: MainScreenViewModel) {
    val items = buildList {
        add(
            BottomAppbarItemData(
                Icons.Default.Home,
                "Home"
            ) {
                viewModel.onEvent(MainScreenEvents.NavigateHome)
            }
        )

        add(
            BottomAppbarItemData(
                Icons.Default.PermIdentity,
                "User",
                enabled = viewModel.isUserNavEnabled()
            ) {
                viewModel.onEvent(MainScreenEvents.NavigateUser)
            }
        )

        add(
            BottomAppbarItemData(
                Icons.Default.ConfirmationNumber,
                "Config"
            ) {
                viewModel.onEvent(MainScreenEvents.NavigateConfig)
            }
        )

        add(
            BottomAppbarItemData(
                Icons.Default.Notifications,
                "Notif"
            ) {
                viewModel.onEvent(MainScreenEvents.NavigateNotif)
            }
        )

        dynamicBottomBarItem?.let {
            add(it)
        }
    }

    BottomAppBar(
        modifier = Modifier.height(90.dp),
        actions = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (item in items) {
                    BottomBarTitle(icon = item.icon, label = item.title, enabled = item.enabled, onClick = {
                        if(item.enabled) {
                            item.onClick?.invoke()
                        }
                    })
                }
            }
        },
        containerColor = AppColorScheme.primary
    )
}

@Composable
fun BottomBarTitle(
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    onClick: (Context) -> Unit
) {
    val context = LocalContext.current
    val contentColor = if (enabled) {
        Color.White
    } else {
        Color.White.copy(alpha = 0.38f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        IconButton(onClick = { onClick(context) }) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor
            )
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor
        )
    }
}