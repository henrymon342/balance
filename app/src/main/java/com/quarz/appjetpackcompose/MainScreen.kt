package com.quarz.appjetpackcompose

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.quarz.appjetpackcompose.data.repository.AdmiMoneyRepository
import com.quarz.appjetpackcompose.navigation.NavigationHost
import com.quarz.appjetpackcompose.navigation.currentRoute
import com.quarz.appjetpackcompose.presentation.balance.BalanceViewModel
import com.quarz.appjetpackcompose.presentation.balance.BalanceViewModelFactory
import com.quarz.appjetpackcompose.presentation.transactionlist.TransactionViewModel
import com.quarz.appjetpackcompose.presentation.transactionlist.TransactionViewModelFactory

/**
 * Created by Henry Miranda Choque on 3/04/2026.
 */

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainScreen(repository: AdmiMoneyRepository) {
    val navController = rememberNavController()
    val navItemList = listOf(
        NavItem(label = "Inicio", Icons.Default.Home, "home"),
        NavItem(label = "Historial", Icons.Default.List,"history"),
        NavItem(label = "Añadir", Icons.Default.Add, "add"),
        NavItem(label = "Reportes", Icons.Default.Info, "report")
    )
    val viewModelTransaction: TransactionViewModel = viewModel(
        factory = TransactionViewModelFactory(repository)
    )
    val viewModelMonthBalance: BalanceViewModel = viewModel(
        factory = BalanceViewModelFactory(repository)
    )

    Scaffold(
        topBar = {
            HeaderApp(navController, navItemList)
        },
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            MyNavigationBar(navController, navItemList)
        }
    ) { innerPadding ->
        ContentScreen(modifier = Modifier
            .padding(innerPadding)
            .padding(8.dp),
            navController,
            viewModelTransaction,
            viewModelMonthBalance
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeaderApp(navController: NavHostController, navItemList: List<NavItem>) {
    var expanded by remember { mutableStateOf(false) }
    TopAppBar(
        title = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_app_balance_white),
                    contentDescription = "logo balance",
                    modifier = Modifier.fillMaxWidth(0.8f)
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu"
                )
            }
        },
        actions = {

            Box {

                IconButton(
                    onClick = {
                        expanded = !expanded
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Configuración"
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = {
                        expanded = false
                    }
                ) {

                    DropdownMenuItem(
                        text = { Text("Configuración") },
                        onClick = {
                            expanded = false
                            navController.navigate("settings")
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Sobre nosotros") },
                        onClick = {
                            expanded = false
                        }
                    )
                }
            }
        }
    )
}

@Composable
fun MinimalDropdownMenu() {
    var expanded by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .padding(16.dp)
    ) {
        IconButton(onClick = { expanded = !expanded }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More options")
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Option 1") },
                onClick = { /* Do something... */ }
            )
            DropdownMenuItem(
                text = { Text("Option 2") },
                onClick = { /* Do something... */ }
            )
        }
    }
}

@Composable
fun MyNavigationBar(navController: NavHostController, navItemList: List<NavItem>) {
    NavigationBar {
        navItemList.forEach { item ->
            val selected = currentRoute(navController = navController) == item.route
            NavigationBarItem(
                selected = selected,
                onClick =  {
                    navController.navigate(item.route)
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(text = item.label)
                },
                alwaysShowLabel = true // opcional
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ContentScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModelTransaction: TransactionViewModel,
    viewModelMonthBalance: BalanceViewModel
    ){
    NavigationHost(navController, viewModelTransaction, viewModelMonthBalance, modifier)
}

