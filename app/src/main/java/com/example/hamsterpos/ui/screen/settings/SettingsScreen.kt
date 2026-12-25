// Path: app/src/main/java/com/example/hamsterpos/ui/screen/settings/SettingsScreen.kt
package com.example.hamsterpos.ui.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.hamsterpos.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            item {
                Text(
                    text = stringResource(R.string.settings_section_management),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item {
                SettingsMenuItem(
                    icon = Icons.Outlined.Inventory2,
                    title = stringResource(R.string.settings_products_title),
                    subtitle = stringResource(R.string.settings_products_subtitle),
                    // [EDITED] เพิ่ม onClick
                    onClick = {
                        navController.navigate(com.example.hamsterpos.ui.screen.main.MainScreenTab.ProductManagement.route)
                    }
                )
            }
            item {
                SettingsMenuItem(
                    icon = Icons.Outlined.ReceiptLong,
                    title = stringResource(R.string.settings_expenses_title),
                    subtitle = stringResource(R.string.settings_expenses_subtitle),
                    onClick = {
                        navController.navigate(com.example.hamsterpos.ui.screen.main.MainScreenTab.ExpenseManagement.route)
                    }
                )
            }

            item { Divider(modifier = Modifier.padding(vertical = 8.dp)) }

            item {
                Text(
                    text = stringResource(R.string.settings_section_account),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item {
                SettingsMenuItem(
                    icon = Icons.Outlined.Store,
                    title = stringResource(R.string.settings_shop_title),
                    subtitle = stringResource(R.string.settings_shop_subtitle),
                    onClick = {
                        navController.navigate(com.example.hamsterpos.ui.screen.main.MainScreenTab.ShopSettings.route)
                    }
                )
            }
            item {
                SettingsMenuItem(
                    icon = Icons.Outlined.WorkspacePremium,
                    title = stringResource(R.string.settings_premium_title),
                    subtitle = stringResource(R.string.settings_premium_subtitle),
                    isPremium = true
                )
            }
            item {
                SettingsMenuItem(
                    icon = Icons.Outlined.Info,
                    title = stringResource(R.string.settings_about_title),
                    subtitle = stringResource(R.string.settings_about_subtitle),
                    onClick = {
                        navController.navigate(com.example.hamsterpos.ui.screen.main.MainScreenTab.About.route)
                    }
                )
            }
        }
    }
}
