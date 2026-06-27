package com.quarz.appjetpackcompose.presentation.components

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quarz.appjetpackcompose.presentation.transactionlist.TransactionViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TestDialog(
    viewModelTransaction: TransactionViewModel,
    data1: Int,
    data2: Int,
    onDismissRequest: () -> Unit
) {
    val transactionsRange by viewModelTransaction.getTransactionsMonthly(
        data1,
        data2
    ).collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    Log.d("REPORTE: ", transactionsRange.toString())

    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = Color.DarkGray,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row{
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "TEST APP",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        },
        text = {
            Column() {
                Text("DATA 1 ${data1}", fontSize = 12.sp)
                Text("DATA 2 ${data2}", fontSize = 12.sp)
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