package com.quarz.appjetpackcompose.pages

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.quarz.appjetpackcompose.domain.model.BalanceByType
import com.quarz.appjetpackcompose.navigation.Items_menu
import com.quarz.appjetpackcompose.presentation.balance.BalanceViewModel
import com.quarz.appjetpackcompose.presentation.components.BalanceDetailDialog
import com.quarz.appjetpackcompose.presentation.components.TransactionItemCard
import com.quarz.appjetpackcompose.presentation.components.TrendCard
import com.quarz.appjetpackcompose.presentation.transactionlist.TransactionViewModel
import org.intellij.lang.annotations.JdkConstants.HorizontalAlignment
import java.time.LocalDateTime

/**
 * Created by Henry Miranda Choque on 3/04/2026.
 */

@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun HomePage(
    navController: NavController?,
    viewModelTransaction: TransactionViewModel,
    balanceViewModel: BalanceViewModel,
    modifier: Modifier
) {

    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { padding ->
        BodyContent(viewModelTransaction, navController, balanceViewModel, modifier = Modifier.padding(padding))
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BodyContent(
    viewModelTransaction: TransactionViewModel,
    navController: NavController?,
    viewModel: BalanceViewModel,
    modifier: Modifier = Modifier
) {
    val ahora = LocalDateTime.now()
    var showDialogDetails by remember { mutableStateOf(false) }


    val balanceMonthState by viewModel.balanceMonthState.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.loadMonthBalance(
            start = ahora.withDayOfMonth(1),
            end = ahora
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF313131))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CardBalance(balanceMonthState, onClick = {
            showDialogDetails = true
        })
        AddTransactionButton(navController)
        Trends(balanceMonthState)
        LastTransactions(viewModelTransaction)
        if (showDialogDetails) {
            val balanceMonthState1 = balanceMonthState?.copy(
                percentage = String.format("%.2f", balanceMonthState!!.growth)
                    .replace(",", ".")
                    .toDouble()
            )
            BalanceDetailDialog(
                "Mensual",
                monthBalance = balanceMonthState1!!,
                onDismissRequest = {
                    showDialogDetails = false
                },
                balanceMonthState!!.expenses.plus(balanceMonthState!!.incomes)
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun LastTransactions(viewModelTransaction: TransactionViewModel) {
    val lastFiveBalances by viewModelTransaction.lastFiveTransactions.collectAsState()
    Text(
        text = "Últimas 5 transacciones",
        color = Color.Gray,
        letterSpacing = 2.sp,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
    LazyColumn(
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    )  {
        lastFiveBalances.forEach { item ->
            item {
                TransactionItemCard(
                    transaction = item,
                    onEdit = {},
                    onDelete = {}
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CardBalance(balance: BalanceByType?,
                onClick: () -> Unit = {}) {
    Log.d("CARD-BALANCE", balance.toString())
    var tendencia: ImageVector = Icons.Default.Remove
    var colorIconTendencia: Color = Color.Gray
    var tendencyDescription = ""
    //val percentage =
    if (balance?.percentage != null) {
        if (balance?.percentage!! > 0) {
            tendencia = Icons.Default.TrendingUp
            colorIconTendencia = Color.Green
            tendencyDescription = "Crecimiento mensual"
        } else {
            tendencia = Icons.Default.TrendingDown
            colorIconTendencia = Color.Red
            tendencyDescription = "Decrecimiento mensual"
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .background(Color.DarkGray)
                .padding(16.dp)
                .fillMaxWidth()
        ) {

            // 🔹 Izquierda (balance)
            Column(
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Text(
                    text = "Balance actual",
                    fontSize = 18.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = balance?.balance.toString(),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // 🔹 Derecha (tendencia)
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row() {
                        Icon(
                            imageVector = tendencia,
                            contentDescription = "Tendencia",
                            tint = colorIconTendencia
                        )

                        Spacer(modifier = Modifier.width(8.dp)) // 👈 corregido

                        Text(
                            text = "${String.format("%.2f", balance?.growth ?: 0.0)}%",
                            fontSize = 18.sp,
                            color = Color.White
                        )
                    }
                    Row {
                        Text(
                            text = "${tendencyDescription}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                }

            }
        }
    }
}

@Composable
fun AddTransactionButton(navController: NavController?) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = {
                navController?.navigate(route = Items_menu.AddItem.route)
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.DarkGray,
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Añadir transacción",
                tint = Color.White
            )
            Text("Añadir transacción")
        }
    }
}

@Composable
fun Trends(balance: BalanceByType?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Log.d("TRENDS", balance.toString())
        TrendCard("Ingresos", balance, modifier = Modifier.weight(1f))
        TrendCard("Egresos", balance, modifier = Modifier.weight(1f))
    }
}
