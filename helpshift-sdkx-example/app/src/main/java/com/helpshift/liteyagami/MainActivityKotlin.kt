package com.helpshift.liteyagami

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.ComponentActivity
import com.helpshift.liteyagami.ui.navigation.AppNavigation
import com.helpshift.liteyagami.ui.theme.HelpshiftTheme

open class MainActivityKotlin : ComponentActivity() {
    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)
        setContent {
            HelpshiftTheme {
                AppNavigation()
            }
        }
    }
}