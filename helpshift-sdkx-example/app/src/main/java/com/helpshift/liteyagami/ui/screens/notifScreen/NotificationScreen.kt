package com.helpshift.liteyagami.ui.screens.notifScreen

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.helpshift.liteyagami.eventlistener.HelpshiftEventData
import com.helpshift.liteyagami.ui.components.CustomAlertDialog
import com.helpshift.liteyagami.ui.theme.AppBackground
import com.helpshift.liteyagami.ui.theme.AppTypography
import com.helpshift.liteyagami.util.copyToClipboard
import com.helpshift.util.JsonUtils
import com.helpshift.util.Utils
import org.json.JSONObject

@Composable
fun NotificationScreen() {
    val context = LocalContext.current
    val viewModel: NotificationViewModel = viewModel()
    val eventsList = viewModel.eventList.collectAsState()
    val selectedEventData = remember { mutableStateOf<HelpshiftEventData?>(null) }
    val selectedNotificationData = remember { mutableStateOf<JSONObject?>(null) }

    val notifsList = viewModel.notificationsList.collectAsState()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .weight(1f),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ) {
                NotificationTitleRow("Notifications",
                    subtitle = "Push Notifications",
                    icon = Icons.Default.Notifications)

                EventsCardHolder {
                    NotificationsList(notifsList, selectedNotificationData)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(top = 12.dp)
                    .weight(1f),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ) {
                NotificationTitleRow(title = "Events",
                    subtitle = "Events from Helpshift",
                    icon = Icons.Default.Event)

                EventsCardHolder {
                    EventsList(eventsList, selectedEventData)
                }
            }
        }
    }

    EventDetailDialog(selectedEventData)
    NotificationDetailDialog(context, selectedNotificationData)
}

@Composable
fun EventsCardHolder(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(size = 8.dp),
        border = BorderStroke(width = 1.dp, color = Color.LightGray)
    ) {
        content()
    }
}

@Composable
fun NotificationsList(
    notifsList: State<List<JSONObject?>>,
    selectedNotificationData: MutableState<JSONObject?>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        items(items = (notifsList.value as Iterable<JSONObject?>).reversed()) {
            val type = it?.optString("type", "Message") ?: "Message"
            val icon = if (type.equals("Message", true)) Icons.Default.Message
            else Icons.Default.NotificationsActive
            val timestamp = it?.optLong("time", 0L) ?: 0L

            NotificationItemRow(
                title = type,
                subtitle = it?.toString() ?: "Empty body",
                icon = icon,
                timeTitle = formatDateToHHMMSS(timestamp),
                onViewClick = {
                    selectedNotificationData.value = it ?: JSONObject()
                })
        }
    }
}

@Composable
fun EventsList(
    eventsList: State<List<HelpshiftEventData>>,
    selectedEventData: MutableState<HelpshiftEventData?>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        items(items = (eventsList.value as Iterable<HelpshiftEventData>).reversed()) {
            NotificationItemRow(
                title = it.eventName ?: "Empty",
                subtitle = JsonUtils.mapToJsonString(it.data),
                icon = Icons.Default.EventRepeat,
                timeTitle = formatDateToHHMMSS(it.time),
                onViewClick = {
                    selectedEventData.value = it
                })
        }
    }
}


@Composable
fun NotificationTitleRow(title: String,
                         subtitle: String = "",
                         icon: ImageVector,
                         viewActionTitle: String = "",
                         onViewClick: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Absolute.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = icon,
                "Icon",
                modifier = Modifier.size(24.dp),
                tint = Color.Blue.copy(alpha = 0.8f)
            )
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    title,
                    style = AppTypography.titleMedium
                )
                Text(
                    subtitle,
                    style = AppTypography.bodySmall
                )
            }
        }

        if (viewActionTitle.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .background(Color.Transparent)
                    .clickable {
                        onViewClick.invoke()
                    }) {
                Text(
                    viewActionTitle,
                    style = AppTypography.titleMedium,
                    color = Color.Blue.copy(alpha = 0.8f),
                    modifier = Modifier.padding(4.dp)
                )
            }
        }
    }
}

@Composable
fun NotificationItemRow(title: String,
                        subtitle: String = "",
                        icon: ImageVector,
                        timeTitle: String = "",
                        onViewClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 4.dp, start = 12.dp, end = 12.dp)
            .clickable { onViewClick.invoke() },
        horizontalArrangement = Arrangement.Absolute.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(4f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = icon,
                "Icon",
                modifier = Modifier.size(24.dp),
                tint = Color.Blue.copy(alpha = 0.8f)
            )
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    title,
                    style = AppTypography.titleSmall
                )
                Text(
                    subtitle,
                    style = AppTypography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            timeTitle,
            style = AppTypography.bodyMedium,
            color = Color.Blue.copy(alpha = 0.8f),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            textAlign = TextAlign.End
        )
    }
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.LightGray)
    )
}

@Composable
fun EventDetailDialog(selectedEventData: MutableState<HelpshiftEventData?>) {
    selectedEventData.value?.let {
        CustomAlertDialog(
            showDialog = selectedEventData.value != null,
            onDismissRequest = {
                selectedEventData.value = null
            },
            confirmTitle = "",
            onConfirm = {}) {

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    selectedEventData.value?.eventName ?: "Empty",
                    style = AppTypography.titleLarge,
                    modifier = Modifier.padding(12.dp)
                )
                Text(Utils.prettyFormatHashMap(selectedEventData.value?.data, 2))
            }
        }
    }
}

@Composable
fun NotificationDetailDialog(context: Context,
                             selectedNotificationData: MutableState<JSONObject?>) {
    selectedNotificationData.value?.let {
        CustomAlertDialog(
            showDialog = selectedNotificationData.value != null,
            onDismissRequest = {
                selectedNotificationData.value = null
            },
            confirmTitle = "Copy",
            onConfirm = {
                copyToClipboard(context, it.toString())
            }) {

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    it.optString("type", "Message") ?: "Message",
                    style = AppTypography.titleLarge,
                    modifier = Modifier.padding(12.dp)
                )
                Text(it.toString(2),
                    modifier = Modifier
                        .heightIn(min = 100.dp, max = 400.dp)
                        .verticalScroll(rememberScrollState()))
            }
        }
    }
}

fun formatDateToHHMMSS(time: Long) = DateFormat.format("hh:mm:ss", time).toString()