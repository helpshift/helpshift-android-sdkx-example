package com.helpshift.liteyagami.ui.navigation

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.helpshift.liteyagami.ui.screens.emailUidLoginScreen.EmailUidLoginBaseScreen
import com.helpshift.liteyagami.ui.screens.userTypeSelectionScreen.UserTypeSelectionScreen
import com.helpshift.liteyagami.ui.screens.userTypeSelectionScreen.UserTypeNavigationEvent
import com.helpshift.liteyagami.ui.screens.userTypeSelectionScreen.UserTypeSelectionViewModel
import com.helpshift.liteyagami.ui.screens.emailUidLoginScreen.EmailUidLoginEvent
import com.helpshift.liteyagami.ui.screens.emailUidLoginScreen.EmailUidLoginViewModel
import com.helpshift.liteyagami.ui.screens.mainScreen.HomeActivity
import com.helpshift.liteyagami.ui.screens.splashScreen.SplashScreen
import com.helpshift.liteyagami.ui.screens.splashScreen.SplashScreenNavigationEvents
import com.helpshift.liteyagami.ui.screens.splashScreen.SplashScreenViewModel
import com.helpshift.liteyagami.ui.screens.userHubScreen.UserHubLoginBaseScreen
import com.helpshift.liteyagami.ui.screens.userHubScreen.UserHubLoginEvent
import com.helpshift.liteyagami.ui.screens.userHubScreen.UserHubLoginViewModel

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = Screen.SplashScreen.route
    ) {

        composable(
            route = Screen.UserTypeSelectionScreen.route
        ) { UserTypeSelectionRoute(navController, context) }

        composable(
            route = Screen.EmailUserIdLoginScreen.route
        ) {
            EmailUidLoginRoute(navController, context)
        }

        composable(
            route = Screen.UserIdentityLoginScreen.route
        ) {
            UserHubLoginScreenRoute(navController, context)
        }

        composable(
            route = Screen.SplashScreen.route
        ) {
            SplashScreenRoute(navController, context)
        }
    }
}

@Composable
fun SplashScreenRoute(navController: NavController, context: Context) {
    val viewModel: SplashScreenViewModel = viewModel()
    SplashScreen(viewModel)

    LaunchedEffect(viewModel) {
        viewModel.event.collect { event ->
            when (event) {
                SplashScreenNavigationEvents.NavigateToHomeScreen -> {
                    navigateToMainScreen(context)
                }

                SplashScreenNavigationEvents.NavigateToUserTypeSelectionScreen -> {
                    navController.navigate(
                        Screen.UserTypeSelectionScreen.route
                    ) {
                        popUpTo(Screen.SplashScreen.route) {
                            inclusive = true
                        }
                    }
                }
            }

        }
    }
}

@Composable
fun UserTypeSelectionRoute(navController: NavController, context: Context) {
    val viewModel: UserTypeSelectionViewModel = viewModel()

    LaunchedEffect(viewModel) {
        viewModel.navigationEvent.collect { event ->

            when (event) {
                UserTypeNavigationEvent.NavigateToEmail -> {
                    navController.navigate(
                        Screen.EmailUserIdLoginScreen.route
                    )
                }

                UserTypeNavigationEvent.NavigateToUserIdentity -> {
                    navController.navigate(
                        Screen.UserIdentityLoginScreen.route
                    )
                }

                UserTypeNavigationEvent.NavigateToHome -> {
                    navigateToMainScreen(context)
                }
            }
        }
    }

    UserTypeSelectionScreen(
        viewModel = viewModel
    )
}

@Composable
fun UserHubLoginScreenRoute(navController: NavController, context: Context) {
    val viewModel: UserHubLoginViewModel = viewModel()

    LaunchedEffect(viewModel) {

        viewModel.event.collect { event ->

            when (event) {
                UserHubLoginEvent.LoginSuccess -> {
                    navigateToMainScreen(context)
                }

                UserHubLoginEvent.NavigateBack -> {
                    navController.popBackStack()
                }

                is UserHubLoginEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }

                is UserHubLoginEvent.LoginFailed -> {
                    Toast.makeText(
                        context,
                        event.reason,
                        Toast.LENGTH_LONG
                    ).show()
                }

            }
        }
    }

    UserHubLoginBaseScreen(
        viewModel = viewModel
    )
}

@Composable
fun EmailUidLoginRoute(navController: NavController, context: Context) {
    val viewModel: EmailUidLoginViewModel = viewModel()

    LaunchedEffect(viewModel) {

        viewModel.event.collect { event ->

            when (event) {

                EmailUidLoginEvent.LoginSuccess -> {
                    navigateToMainScreen(context)
                }

                EmailUidLoginEvent.NavigateBack -> {
                    navController.popBackStack()
                }

                is EmailUidLoginEvent.ShowToast -> {
                    Toast.makeText(
                        context,
                        event.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }

            }
        }
    }

    EmailUidLoginBaseScreen(
        viewModel = viewModel
    )
}

fun navigateToMainScreen(context: Context) {
    val intent = Intent(context, HomeActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK
    }

    context.startActivity(intent)
}