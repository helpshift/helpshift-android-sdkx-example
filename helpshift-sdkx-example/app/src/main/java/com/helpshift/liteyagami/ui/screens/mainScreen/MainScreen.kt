package com.helpshift.liteyagami.ui.screens.mainScreen

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.helpshift.liteyagami.MainActivityKotlin
import com.helpshift.liteyagami.ui.components.BottomAppBar
import com.helpshift.liteyagami.ui.components.CustomAlertDialog
import com.helpshift.liteyagami.ui.components.MainAppBar
import com.helpshift.liteyagami.ui.navigation.BottomNavScreen
import com.helpshift.liteyagami.ui.screens.configScreen.ConfigScreen
import com.helpshift.liteyagami.ui.screens.homeScreen.DeviceSDKVersionInfoSection
import com.helpshift.liteyagami.ui.screens.homeScreen.HomeScreen
import com.helpshift.liteyagami.ui.screens.notifScreen.NotificationScreen
import com.helpshift.liteyagami.ui.screens.userScreen.UserScreen
import com.helpshift.liteyagami.ui.theme.AppTypography

@Composable
fun MainScreen(
    viewModel: MainScreenViewModel
) {
    val bottomNavController = rememberNavController()
    val context = LocalContext.current
    var showSdkInfoDialog by rememberSaveable { mutableStateOf(false) }
    val navBackStackEntry = bottomNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    LaunchedEffect(viewModel) {
        viewModel.event.collect { event ->
            when (event) {
                MainScreenEvents.Logout -> {
                    navigateToUserTypeSelectionScreen(context)
                }

                MainScreenEvents.NavigateHome -> {
                    bottomNavController.navigate(BottomNavScreen.Home.route) {
                        popUpTo(bottomNavController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                MainScreenEvents.NavigateUser -> {
                    bottomNavController.navigate(BottomNavScreen.User.route) {
                        popUpTo(bottomNavController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                MainScreenEvents.NavigateConfig -> {
                    bottomNavController.navigate(BottomNavScreen.Config.route) {
                        popUpTo(bottomNavController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                MainScreenEvents.NavigateNotif -> {
                    bottomNavController.navigate(BottomNavScreen.Notification.route) {
                        popUpTo(bottomNavController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            MainAppBar(
                viewModel,
                currentRoute
            ) {
                showSdkInfoDialog = true
            }
        },
        bottomBar = { BottomAppBar(viewModel) }
    ) { padding ->

        NavHost(
            navController = bottomNavController,
            startDestination = BottomNavScreen.Home.route,
            modifier = Modifier.padding(padding)
        ) {

            composable(
                BottomNavScreen.Home.route
            ) {
                HomeScreen(
                    viewModel = viewModel()
                )
            }

            composable(
                BottomNavScreen.User.route
            ) {
                UserScreen(
                    viewModel = viewModel()
                )
            }

            composable(
                BottomNavScreen.Config.route
            ) {
                ConfigScreen(
                    viewModel = viewModel()
                )
            }

            composable(
                BottomNavScreen.Notification.route
            ) {
                NotificationScreen()
            }

        }

        CustomAlertDialog(
            showDialog = showSdkInfoDialog,
            onDismissRequest = {
                showSdkInfoDialog = false
            },
            confirmTitle = "Close",
            onConfirm = {
                showSdkInfoDialog = false
            }
        ) {
            Column {
                Text(
                    text = "SDK Defaults Info",
                    style = AppTypography.titleLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                DeviceSDKVersionInfoSection()
            }
        }
    }
}

fun navigateToUserTypeSelectionScreen(context: Context) {

    val intent = Intent(
        context,
        getLaunchActivityClass()
    ).apply {
        flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
    context.startActivity(intent)
}

private fun getLaunchActivityClass(): Class<*> {
    //This is added as for internal build InternalActivityKotlin remove MainActivity kotlin
    //from androidManifest result in class not found exception
    return try {
        Class.forName("com.helpshift.liteyagami.InternalActivityKotlin")
    } catch (_: ClassNotFoundException) {
        MainActivityKotlin::class.java
    }
}