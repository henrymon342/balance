package com.quarz.appjetpackcompose

import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quarz.appjetpackcompose.ui.theme.AppJetPackComposeTheme
import com.quarz.appjetpackcompose.Workers.MonthEndWorker
import com.quarz.appjetpackcompose.data.database.AdmiMoneyDatabase
import com.quarz.appjetpackcompose.data.repository.AdmiMoneyRepository
import com.quarz.appjetpackcompose.presentation.transactionlist.TransactionViewModel
import com.quarz.appjetpackcompose.presentation.transactionlist.TransactionViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
** Development by Henry Miranda Choque 1/03/2026
**/

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        var keepSplash = true
        splashScreen.setKeepOnScreenCondition {
            keepSplash
        }
        lifecycleScope.launch {
            delay(2000)
            keepSplash = false
        }

        super.onCreate(savedInstanceState)

        val scope = CoroutineScope(SupervisorJob())
        val db = AdmiMoneyDatabase.getDatabase(applicationContext, scope)
        val repository = AdmiMoneyRepository(db.transactionDao(), db.monthBalanceDao())
        MonthEndWorker.start(this)

        setContent {
            AppJetPackComposeTheme{
                MainScreen(repository)
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TestComponent(
    repository: AdmiMoneyRepository
) {
    val viewModelTransaction: TransactionViewModel = viewModel(
        factory = TransactionViewModelFactory(repository)
    )

    /*
    val transactionsRange by viewModelTransaction.statusBanlance.collectAsStateWithLifecycle()

     */
    /*
    val totalIngreso = transactionsRange!!
        .filter { it.type == "Ingreso" }
        .sumOf { it.total }
    val totalEgreso = transactionsRange!!
        .filter { it.type == "Egreso" }
        .sumOf { it.total }

    transactionsRange?.forEach { transaction ->
        Log.d("TEST", "TYPE: ${transaction.type} - TOTAL: ${transaction.total}")
    }

    Log.d("TEST", "BALANCE: ${totalIngreso- totalEgreso}")
     */
}



