package com.quarz.appjetpackcompose.presentation.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quarz.appjetpackcompose.domain.model.MonthBalance
import com.quarz.appjetpackcompose.domain.model.Transaction
import com.quarz.appjetpackcompose.pages.Trends
import java.time.LocalDateTime
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.quarz.appjetpackcompose.domain.model.BalanceByType
import java.time.format.DateTimeFormatter


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BalanceDetailDialog(
    selectedTypePeriod: String,
    monthBalance: BalanceByType,
    onDismissRequest: () -> Unit,
    transactions: List<Transaction>
) {

    val total = monthBalance.incomesTotalAmount + monthBalance.expensesTotalAmount

    val incomePercentage =
        if (total > 0) ((monthBalance.incomesTotalAmount / total) * 100) else 0.0

    val expensePercentage =
        if (total > 0) ((monthBalance.expensesTotalAmount / total) * 100) else 0.0

    val growthColor =
        if (monthBalance.growth >= 0)
            Color(0xFF4CAF50)
        else
            Color(0xFFEF5350)

    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = Color.DarkGray,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "DETALLE $selectedTypePeriod",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "${monthBalance.startDate.format(DateTimeFormatter.ofPattern("dd/MM/yy"))}-${
                            monthBalance.endDate.format(
                                DateTimeFormatter.ofPattern("dd/MM/yy")
                            )
                        }",
                        fontSize = 20.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        text = {
            var tendencia: ImageVector = Icons.Default.Remove
            var colorIconTendencia: Color = Color.Gray
            var tendencyDescription = ""
            if (monthBalance?.growth != null) {
                if (monthBalance?.growth!! > 0) {
                    tendencia = Icons.Default.TrendingUp
                    colorIconTendencia = Color.Green
                    tendencyDescription = "Crecimiento $selectedTypePeriod"
                } else {
                    tendencia = Icons.Default.TrendingDown
                    colorIconTendencia = Color.Red
                    tendencyDescription = "Decrecimiento $selectedTypePeriod"
                }
            }

            Column() {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.DarkGray),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color.Gray)
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {

                        // 🔹 Izquierda (balance)
                        Column(
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            Text(
                                text = "Balance",
                                fontSize = 14.sp,
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = monthBalance?.balance.toString(),
                                color = Color.White,
                                fontSize = 22.sp,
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
                                        text = "${"%.2f".format(monthBalance?.growth ?: 0.0)}%",
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                }
                                Row {
                                    Text(
                                        text = "${tendencyDescription}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.DarkGray
                                    )
                                }
                            }

                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Trends(monthBalance)

                Spacer(modifier = Modifier.height(8.dp))

                TableTransactions2(transactions)
            }


        },
        confirmButton = {

            Button(
                onClick = onDismissRequest,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
fun TransactionRow(
    transaction: Transaction
) {

    val amountColor =
        if (transaction.isExpense)
            Color(0xFFEF5350)
        else
            Color(0xFF4CAF50)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.DarkGray)
            .padding(vertical = 12.dp, horizontal = 8.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        // Código
        Text(
            text = transaction.code,
            modifier = Modifier.weight(1f),
            fontSize = 12.sp,
            color = Color.Gray
        )

        // Categoría
        Text(
            text = transaction.category,
            modifier = Modifier.weight(1.2f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        // Tipo
        Text(
            text = transaction.type,
            modifier = Modifier.weight(1f),
            fontSize = 13.sp,
            color = amountColor
        )

        // Monto
        Text(
            text = "$ ${transaction.amount}",
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = amountColor
        )
    }

    HorizontalDivider(
        thickness = 0.5.dp,
        color = Color(0xFFEAEAEA)
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TableTransactions2(
    transactions: List<Transaction>
) {

    val totalIncome =
        transactions
            .filter { !it.isExpense }
            .sumOf { it.amount }

    val totalExpense =
        transactions
            .filter { it.isExpense }
            .sumOf { it.amount }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.DarkGray)
    ) {

        // HEADER
        item {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2B2B2B))
                    .padding(4.dp)
            ) {

                Text(
                    text = "Fecha",
                    modifier = Modifier.weight(2f),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )

                Text(
                    text = "Descripción",
                    modifier = Modifier.weight(2f),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Ingreso",
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Egreso",
                    modifier = Modifier.weight(1f),
                    color = Color(0xFFEF5350),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // FILAS
        items(transactions) { transaction ->

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                transaction.date?.let {
                    Text(
                        text = it.format(DateTimeFormatter.ofPattern("dd/MM/yy")),
                        modifier = Modifier.weight(2f),
                        color = Color.White
                    )
                }

                Text(
                    text = transaction.description,
                    modifier = Modifier.weight(2f),
                    color = Color.White
                )

                // INGRESO
                Text(
                    text =
                    if (!transaction.isExpense)
                        "${transaction.amount}"
                    else
                        "",

                    modifier = Modifier.weight(1f),

                    color = Color(0xFF4CAF50),
                    textAlign = TextAlign.End
                )

                // EGRESO
                Text(
                    text =
                    if (transaction.isExpense)
                        "${transaction.amount}"
                    else
                        "",

                    modifier = Modifier.weight(1f),

                    color = Color(0xFFEF5350),
                    textAlign = TextAlign.End
                )
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = Color.Gray
            )
        }

        // TOTAL
        item {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E1E))
                    .padding(12.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "TOTAL",
                    modifier = Modifier.weight(2f),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = totalIncome.toString(),
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End
                )

                Text(
                    text = totalExpense.toString(),
                    modifier = Modifier.weight(1f),
                    color = Color(0xFFEF5350),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}