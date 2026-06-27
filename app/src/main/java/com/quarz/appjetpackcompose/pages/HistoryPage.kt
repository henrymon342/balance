package com.quarz.appjetpackcompose.pages

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.quarz.appjetpackcompose.presentation.transactionlist.TransactionListScreen
import com.quarz.appjetpackcompose.presentation.transactionlist.TransactionViewModel

/**
 * Created by Henry Miranda Choque on 3/04/2026.
 */

@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun HistoryPage(
    navController: NavController?,
    viewModelTransaction: TransactionViewModel,
    modifier: Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { padding ->
        HistoryBodyContent(
            navController,
            viewModelTransaction,
            modifier = Modifier.padding(padding)
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HistoryBodyContent(
    navController: NavController?,
    viewModelTransaction: TransactionViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            /*
            Text(
                text = "Historial",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
             */
        }
        TransactionListScreen(
            viewModelTransaction = viewModelTransaction,
            modifier = Modifier.fillMaxSize()
        )
    }
}