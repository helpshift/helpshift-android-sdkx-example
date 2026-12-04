package com.helpshift.liteyagami.ui.screens.mainScreen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.helpshift.liteyagami.ui.theme.HelpshiftTheme

class HomeActivity : ComponentActivity() {
    private val viewModel: MainScreenViewModel by viewModels()

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)
        setContent {
            HelpshiftTheme {
                MainScreen(viewModel)
            }
        }
    }
}