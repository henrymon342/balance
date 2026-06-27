package com.quarz.appjetpackcompose.presentation.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quarz.appjetpackcompose.domain.model.BalanceByType
import com.quarz.appjetpackcompose.domain.model.MonthBalance
import java.time.format.DateTimeFormatter


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BalanceTubeItem(
    monthBalance: BalanceByType,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val total = monthBalance.incomesTotalAmount + monthBalance.expensesTotalAmount

    val incomeRatio =
        if (total > 0) (monthBalance.incomesTotalAmount / total).coerceIn(0.0, 1.0) else 0f
    val expenseRatio =
        if (total > 0) (monthBalance.expensesTotalAmount / total).coerceIn(0.0, 1.0) else 0f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable {
                onClick()
            }
    ) {

        Box(
            modifier = Modifier
                .width(16.dp)
                .height(120.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFE0E0E0))
        ) {

            // Expenses (abajo)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(expenseRatio.toFloat())
                    .align(Alignment.BottomCenter)
                    .background(Color(0xFFC62828)) // rojo oscuro
            )

            // Income (arriba)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(incomeRatio.toFloat())
                    .align(Alignment.TopCenter)
                    .background(Color(0xFF2E7D32)) // verde
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${monthBalance.periodString}",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}