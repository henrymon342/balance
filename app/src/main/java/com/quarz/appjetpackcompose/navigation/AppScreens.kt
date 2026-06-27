package com.quarz.appjetpackcompose.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Created by Henry Miranda Choque on 3/04/2026.
 */

/**
sealed class AppScreens(val route: String) {
    object MainScreen:AppScreens("main")
    object HomeScreen: AppScreens("home")
    object HistoryScreen: AppScreens("history")
    object AddScreen: AppScreens("add")
    object ReportScreen: AppScreens("report")
}
*/

sealed class Items_menu(
    val icon: ImageVector,
    val title: String,
    val route: String
){
    object SplashScreenItem: Items_menu(Icons.Default.Settings, "splashscreen", "splashscreen")
    object MainItem: Items_menu(Icons.Default.Settings, "main", "main")
    object HomeItem: Items_menu(Icons.Default.Home, "Home", "home")
    object HistoryItem: Items_menu(Icons.Default.List, "History", "history")
    object AddItem: Items_menu(Icons.Default.Add, "Add", "add")
    object ReportItem: Items_menu(Icons.Default.Info, "Report", "report")
    object SettingsItem: Items_menu(Icons.Default.Settings, "Settings", "settings")
    object CategorySettingsItem: Items_menu(Icons.Default.Settings, "Categories Settings", "categorysettings")
    object TestSettingsItem: Items_menu(Icons.Default.Settings, "Test Settings", "testsettings")
}