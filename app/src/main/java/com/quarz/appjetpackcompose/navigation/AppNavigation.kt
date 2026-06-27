package com.quarz.appjetpackcompose.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.quarz.appjetpackcompose.pages.AddPage
import com.quarz.appjetpackcompose.pages.CategorySettingsPage
import com.quarz.appjetpackcompose.pages.HistoryPage
import com.quarz.appjetpackcompose.pages.HomePage
import com.quarz.appjetpackcompose.pages.ReportPage
import com.quarz.appjetpackcompose.pages.SettingsPage
import com.quarz.appjetpackcompose.pages.SplashScreen
import com.quarz.appjetpackcompose.pages.TestSettingsPage
import com.quarz.appjetpackcompose.presentation.balance.BalanceViewModel
import com.quarz.appjetpackcompose.presentation.transactionlist.TransactionViewModel

/**
 * Created by Henry Miranda Choque on 3/04/2026.
 */

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavigationHost(
    navController: NavHostController,
    viewModelTransaction: TransactionViewModel,
    viewModelMonthBalance: BalanceViewModel,
    modifier: Modifier
){

    NavHost(navController = navController,
        startDestination = Items_menu.HomeItem.route){
        composable(Items_menu.SplashScreenItem.route){
            SplashScreen(navController)
        }
        composable(Items_menu.HomeItem.route){
            HomePage(navController, viewModelTransaction, viewModelMonthBalance, modifier)
        }
        composable(Items_menu.HistoryItem.route){
            HistoryPage(navController, viewModelTransaction, modifier)
        }
        composable(Items_menu.AddItem.route){
            AddPage(navController, viewModelTransaction, viewModelMonthBalance, modifier)
        }
        composable(Items_menu.ReportItem.route){
            ReportPage(viewModelMonthBalance, viewModelTransaction, modifier)
        }
        composable(Items_menu.SettingsItem.route){
            SettingsPage(navController, modifier)
        }
        composable(Items_menu.CategorySettingsItem.route){
            CategorySettingsPage(navController, modifier)
        }
        composable(Items_menu.TestSettingsItem.route){
            TestSettingsPage(navController, viewModelMonthBalance, modifier)
        }
    }
}