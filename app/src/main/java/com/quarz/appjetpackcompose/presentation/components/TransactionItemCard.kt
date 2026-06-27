package com.quarz.appjetpackcompose.presentation.components

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FoodBank
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quarz.appjetpackcompose.domain.model.Transaction
import androidx.compose.material3.Text
import androidx.compose.ui.tooling.preview.Preview
import com.quarz.appjetpackcompose.Constants.CategoryConstants
import com.quarz.appjetpackcompose.Helpers.getIcon
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TransactionItemCard(
    transaction: Transaction,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Color.DarkGray,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Icono
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(
                    androidx.compose.ui.graphics.Color.White,
                    shape = RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {

            val icon = getIcon(transaction.category)
            Icon(
                imageVector = icon,
                contentDescription = "Icon",
                tint = Color.Black
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Texto izquierdo
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = transaction.description,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = androidx.compose.ui.graphics.Color.White
            )
            Text(
                text = transaction.category,
                fontSize = 13.sp,
                color = androidx.compose.ui.graphics.Color.Gray
            )
            Text(
                text = transaction.type,
                fontSize = 13.sp,
                color = Color.Gray
            )
        }

        // Texto derecho
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(.5.dp)
        ) {
            val colorText = if (transaction.type == "Ingreso") Color.Green else Color.Red
            Text(
                text = transaction.amount.toString(),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = colorText
            )
            val dateTime = LocalDateTime.now()
            val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
            val formattedDate = transaction.date?.format(formatter)
            Log.d("TransactionDebug", "code: $formattedDate")
            Text(
                text = formattedDate.toString(),
                fontSize = 12.sp,
                color = androidx.compose.ui.graphics.Color.Gray
            )
            Text(
                text = "N° " + transaction.code.padStart(5, '0'),
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }

}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
private fun TaskItemCardPreview() {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TransactionItemCard(
            transaction = Transaction(
                code = "1",
                type = "Comida",
                amount = 2.09,
                category = "Comida",
                date = LocalDateTime.now(),
                description = "Comprar café",
                isExpense = false
            ),
            onEdit = {},
            onDelete = {},
        )
        TransactionItemCard(
            transaction = Transaction(
                code = "1",
                type = "Comida",
                amount = 50.0,
                category = "Ofrenda",
                date = LocalDateTime.now(),
                description = "Comprar de Hojas bon tamaño carta",
                isExpense = false
            ),
            onEdit = {},
            onDelete = {},
        )
    }
}