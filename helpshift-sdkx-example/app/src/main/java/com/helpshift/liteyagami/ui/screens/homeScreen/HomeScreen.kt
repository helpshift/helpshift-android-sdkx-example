package com.helpshift.liteyagami.ui.screens.homeScreen

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ContactSupport
import androidx.compose.material.icons.automirrored.filled.HelpCenter
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.HelpCenter
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsPaused
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.PermIdentity
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.helpshift.Helpshift
import com.helpshift.liteyagami.R
import com.helpshift.liteyagami.ui.components.ActionItemWithCheckBoxRow
import com.helpshift.liteyagami.ui.components.ActionItemWithInput
import com.helpshift.liteyagami.ui.components.ActionItems
import com.helpshift.liteyagami.ui.components.CustomAlertDialog
import com.helpshift.liteyagami.ui.components.SDKDataRowItemView
import com.helpshift.liteyagami.ui.components.SDKInfoTitle
import com.helpshift.liteyagami.ui.components.SDKUserPushInformation
import com.helpshift.liteyagami.ui.components.ShowInputTextBox
import com.helpshift.liteyagami.ui.screens.configScreen.GenericDropDown
import com.helpshift.liteyagami.ui.theme.AppBackground
import com.helpshift.liteyagami.ui.theme.AppTypography
import com.helpshift.util.ApplicationUtil

@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModel
) {
    val uiState = viewModel.uiState.collectAsState().value
    val rememberState = rememberLazyListState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(8.dp)
    ) {

        LazyColumn(
            state = rememberState,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                QuickActionCard(viewModel)
            }
            item {
                FAQActionCard(viewModel)
            }
            item {
                ShowLanguageCard(viewModel, uiState)
            }
            item {
                ShowBreadcrumbsCard(viewModel)
            }
            item {
                ShowSetLogsCard(viewModel, uiState)
            }
            item {
                NotificationActionCard(viewModel, uiState)
            }
            item {
                SDKUserPushInformation(viewModel)
            }
        }
    }

    UnreadCountDialog(
        uiState = uiState,
        onDismiss = viewModel::dismissUnreadCountDialog
    )
}

@Composable
fun DeviceSDKVersionInfoSection() {
    val appContext = LocalContext.current.applicationContext
    val viewModel: HomeScreenViewModel = viewModel()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {

        SDKDataRowItemView(
            "SDK Version", "Id",
            titleIcon = Icons.Filled.Numbers,
            Helpshift.getSDKVersion(),
            topBorderRadius = 4.dp
        )

        SDKDataRowItemView(
            "App Language", "app language",
            titleIcon = Icons.Filled.Language,
            ApplicationUtil.getLanguage(appContext)
        )

        SDKDataRowItemView(
            "Login User Type", "user type",
            titleIcon = Icons.Filled.Person,
            viewModel.getActiveUerType()
        )
    }
}

@Composable
fun QuickActionCard(viewModel: HomeScreenViewModel) {
    SDKInfoTitle(
        "Conversation",
        icon = Icons.Default.SupportAgent
    ) {
        ChatAndHelpcenterInteraction(viewModel)
    }
}

@Composable
fun ChatAndHelpcenterInteraction(viewModel: HomeScreenViewModel) {
    val activity = LocalContext.current as Activity
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionItems(
            "Chat",
            icon = Icons.AutoMirrored.Filled.Chat
        ) {
            viewModel.showConversation(activity)
        }

        ActionItems(
            "HelpCenter",
            icon = Icons.AutoMirrored.Filled.HelpCenter
        ) {
            viewModel.showHelpCenter(activity)
        }
    }
}

@Composable
fun FAQActionCard(viewModel: HomeScreenViewModel) {
    SDKInfoTitle(
        "FAQs",
        icon = Icons.AutoMirrored.Filled.HelpCenter
    ) {
        FAQsInteraction(viewModel)
    }
}

@Composable
fun FAQsInteraction(viewModel: HomeScreenViewModel) {
    val activity = LocalContext.current as Activity
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
    ) {
        ActionItemWithInput(
            title = "FAQ Section",
            icon = Icons.Default.HelpCenter,
            value = viewModel.faqSectionId,
            label = "Section id",
            onValueChange = viewModel::onFaqSectionIdChanged,
            onClick = {
                viewModel.showFaqSection(
                    activity,
                    viewModel.faqSectionId
                )
            }
        )

        Spacer(modifier = Modifier.height(4.dp))

        ActionItemWithInput(
            title = "Single FAQ",
            icon = Icons.Default.PermIdentity,
            value = viewModel.faqId,
            label = "FAQ id",
            onValueChange = viewModel::onFaqIdChanged,
            onClick = {
                viewModel.showSingleFaq(
                    activity,
                    viewModel.faqId
                )
            }
        )
    }
}

@Composable
fun ShowLanguageCard(viewModel: HomeScreenViewModel, uiState: HomeScreenUIState) {
    SDKInfoTitle(
        "SDK Language",
        icon = Icons.Default.Language
    ) {
        ShowSetLanguageCardComponent(uiState, viewModel)
    }
}

@Composable
fun ShowSetLanguageCardComponent(
    uiState: HomeScreenUIState,
    viewModel: HomeScreenViewModel
) {
    val languageList = stringArrayResource(R.array.language).toList()
    val languageCodes = stringArrayResource(R.array.language_values).toList()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GenericDropDown(
            selectedValue = uiState.languageCode,
            options = languageList,
            label = "Language",
            modifier = Modifier
                .weight(1.4f)
                .height(48.dp)
        ) { selectedType ->
            viewModel.onLanguageCodeChange(
                getLanguageCode(
                    selectedType,
                    languageList,
                    languageCodes
                )
            )
        }
        ShowInputTextBox(
            uiState.languageCode,
            "lang code",
            modifier = Modifier
                .weight(1.2f)
                .height(48.dp)
        ) {
            viewModel.onLanguageCodeChange(it)
        }
        ActionItems("Set Language", Icons.Default.Language) {
            viewModel.setLanguage(uiState.languageCode)
        }
    }
}

@Composable
fun ShowBreadcrumbsCard(
    viewModel: HomeScreenViewModel
) {
    SDKInfoTitle(
        "Breadcrumb",
        Icons.Filled.Bookmark
    ) {
        ShowBreadcrumbsCardComponent(viewModel)
    }

}

@Composable
fun ShowBreadcrumbsCardComponent(
    viewModel: HomeScreenViewModel
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ActionItemWithInput(
            title = "Leave Crumb",
            icon = Icons.Default.Bookmark,
            value = viewModel.breadcrumbId,
            label = "Breadcrumb",
            onValueChange = viewModel::onBreadcrumbChange,
            onClick = {
                viewModel.leaveBreadCrumb()
            }
        )

        ActionItems(
            "Clear Crumb",
            Icons.Default.ClearAll,
            singleLine = true,
        ) {
            viewModel.clearBreadCrumbs()
        }
    }
}

@Composable
fun ShowSetLogsCard(viewModel: HomeScreenViewModel, uiState: HomeScreenUIState) {
    SDKInfoTitle(
        "Debug Logs", Icons.Filled.BugReport, "Debug logs"
    ) {
        ShowDebugLogsComponent(viewModel, uiState)
    }
}

@Composable
fun ShowDebugLogsComponent(viewModel: HomeScreenViewModel, uiState: HomeScreenUIState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        ShowDebugLogsInputComponent(viewModel, uiState)
        ShowDebugLogsButtonComponent(viewModel, uiState)
    }
}

@Composable
fun ShowDebugLogsButtonComponent(viewModel: HomeScreenViewModel, uiState: HomeScreenUIState) {
    ActionItems(
        "Add Debug Logs",
        Icons.Default.BugReport,
        singleLine = true
    ) {
        viewModel.handleAddDebugLog(uiState.debugLevel)
    }
}

@Composable
fun ShowDebugLogsInputComponent(viewModel: HomeScreenViewModel, uiState: HomeScreenUIState) {
    val debugLevelList = stringArrayResource(R.array.LogLevels).toList()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GenericDropDown(
            selectedValue = uiState.debugLevel,
            options = debugLevelList,
            label = "Level",
            modifier = Modifier
                .weight(0.8f)
                .height(48.dp)
        ) { selectedType ->
            viewModel.onDebugLevelChange(
                selectedType
            )
        }

        ShowInputTextBox(
            viewModel.tag,
            "Tag",
            modifier = Modifier
                .weight(0.8f)
                .height(48.dp)
        ) {
            viewModel.onTagChange(it)
        }

        ShowInputTextBox(
            viewModel.message,
            "Message",
            modifier = Modifier
                .weight(1.2f)
                .height(48.dp)
        ) {
            viewModel.onMessageChange(it)
        }
    }
}

@Composable
fun NotificationActionCard(
    viewModel: HomeScreenViewModel,
    uiState: HomeScreenUIState) {

    SDKInfoTitle(
        "Notification API's",
        Icons.Default.Notifications,
        "notification apis"
    ) {
        ShowNotificationApis(viewModel, uiState)
    }
}

@Composable
fun ShowNotificationApis(
    viewModel: HomeScreenViewModel,
    uiState: HomeScreenUIState) {

    Column (
        modifier = Modifier.padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ActionItemWithCheckBoxRow(
            "Pause in-app notif",
            "Should pause in-app notifications?",
            Icons.Default.NotificationsPaused,
            uiState.isInAppPaused,
            viewModel::onInappFlagChanged,
            viewModel::pauseDisplayInAppNotification
        )
        ActionItemWithCheckBoxRow(
            "Unread msg count",
            "Should fetch msg cnt from remote?",
            Icons.Default.Refresh,
            uiState.shouldFetchNotifFromServer,
            viewModel::onFetchNotificationFlagChanged,
            viewModel::unreadMessageCount
        )
    }
}

fun getLanguageCode(
    language: String, languageList: List<String>, languageCodes: List<String>
): String {
    val index = languageList.indexOfFirst {
        it.equals(language, ignoreCase = true)
    }
    return if (index >= 0) languageCodes[index] else ""
}

@Composable
fun UnreadCountDialog(
    uiState: HomeScreenUIState,
    onDismiss: () -> Unit
) {

    CustomAlertDialog(
        showDialog = uiState.showUnreadCountDialog,
        onDismissRequest = onDismiss,
        confirmTitle = "OK",
        onConfirm = onDismiss
    ) {

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Unread Messages",
                style = AppTypography.titleLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "count: ${uiState.unreadCount}",
                style = AppTypography.bodyLarge
            )

            Text(
                text = "fromCache: ${!uiState.shouldFetchNotifFromServer}",
                style = AppTypography.bodyLarge
            )
        }
    }
}