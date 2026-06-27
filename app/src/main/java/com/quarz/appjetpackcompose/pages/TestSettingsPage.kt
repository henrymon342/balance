package com.quarz.appjetpackcompose.pages

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.quarz.appjetpackcompose.datastore.SettingsManager
import com.quarz.appjetpackcompose.domain.model.MonthBalance
import com.quarz.appjetpackcompose.presentation.balance.BalanceViewModel
import com.quarz.appjetpackcompose.presentation.components.BalanceTubeItem
import java.lang.Math.round
import kotlin.random.Random



@Composable
fun TestSettingsPage(
    navController: NavHostController,
    viewModelMonthBalance: BalanceViewModel,
    modifier: Modifier
) {
    val context = LocalContext.current
    val settingsManager = remember(context) { SettingsManager(context) }
    val lastBalances by viewModelMonthBalance.lastBalances
        .collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var balanceMonthly by remember {
      mutableStateOf(MonthBalance(
          id = 1,
          periodmonth = 5,
          periodyear = 2026,
          balance = 0.0,
          incomes = 0.0,
          expenses = 0.0,
          growth = 0.0,
          percentage = 0.0
      ))
    }

    var cifra by remember {
        mutableStateOf(0)
    }


    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF313131))
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = {
                balanceMonthly = getRandomBalance()
            }) {
                Text(text = "Click")
            }



            Log.d("TEST", "${balanceMonthly.toString()}")

            /*
            BalanceTubeItem(balanceMonthly, onClick = {
                Log.d("TEST", "${balanceMonthly.toString()}")
            })
             */

            ComponenteSelector(cifra, presiona = {
                cifra += it
            })
        }
    }
}

@Composable
fun ComponenteSelector(cifra: Int, presiona: (Int) -> Unit) {
    Column() {
        Button(onClick = {
            presiona(1)
        }) {
            Text(text = "SUMAR")
        }
        Text(text = cifra.toString())
        Button(onClick = {
            presiona(-1)
        }) {
            Text(text = "RESTAR")
        }
    }
}


fun Double.round1(): Double {
    return round(this * 10) / 10.toDouble()
}

fun getRandomBalance(): MonthBalance {

    val incomes = Random.nextDouble(2000.0, 10000.0).round1()
    val expenses = Random.nextDouble(1000.0, incomes).round1()
    val balance = (incomes - expenses).round1()
    val growth = Random.nextDouble(-500.0, 1500.0).round1()

    val percentage = if (incomes != 0.0) {
        ((growth / incomes) * 100).round1()
    } else {
        0.0
    }

    return MonthBalance(
        id = Random.nextLong(1, 1000),
        periodmonth = 5,
        periodyear = 2026,
        balance = balance,
        incomes = incomes,
        expenses = expenses,
        growth = growth,
        percentage = percentage
    )
}
