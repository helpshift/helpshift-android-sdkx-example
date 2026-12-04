package com.helpshift.liteyagami.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.helpshift.liteyagami.ui.navigation.BottomNavScreen
import com.helpshift.liteyagami.ui.screens.mainScreen.MainScreenViewModel
import com.helpshift.liteyagami.ui.theme.AppColorScheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(
    title: String,
    showBackButton: Boolean = true,
    onBackPressed: () -> Unit = {},
    ) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title, style = MaterialTheme.typography.titleLarge,
                color = AppColorScheme.primaryContainer
            )
        },
        navigationIcon = {
            if(showBackButton) {
                IconButton(
                    onClick = onBackPressed
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AppColorScheme.primaryContainer,
                    )
                }
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = AppColorScheme.primary)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppBar(
    viewModel: MainScreenViewModel,
    currentRoute: String?,
    onSdkInfoClick: () -> Unit
) {
    TopAppBar(
        title = { Text(color = AppColorScheme.primaryContainer, text = "Lite Yagami") },
        actions = {
            Button(
                modifier = Modifier,
                onClick = viewModel::logout,
                content = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout, "Logout",
                        tint = AppColorScheme.primaryContainer,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                },
            )
            if (currentRoute == BottomNavScreen.Home.route) {
                HomeScreenDropDownMenu(onSdkInfoClick)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColorScheme.primary)
    )
}

@Composable
private fun HomeScreenDropDownMenu(
    onSdkInfoClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(
            onClick = { expanded = true }
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More",
                tint = AppColorScheme.primaryContainer
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            DropdownMenuItem(
                text = {
                    Text("SDK Defaults Info")
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.PhoneAndroid,
                        contentDescription = null
                    )
                },
                onClick = {
                    expanded = false
                    onSdkInfoClick()
                }
            )
        }
    }
}