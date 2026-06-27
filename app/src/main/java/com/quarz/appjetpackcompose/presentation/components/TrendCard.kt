package com.quarz.appjetpackcompose.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quarz.appjetpackcompose.domain.model.BalanceByType
import com.quarz.appjetpackcompose.domain.model.MonthBalance

@Composable
fun TrendCard(
    title: String,
    balance: BalanceByType?,
    modifier: Modifier = Modifier,
    greenColor: Color? = Color(0xFF166534), // verde oscuro
    redArrow: Color? = Color(0xFFFF0000),
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.DarkGray,
            contentColor = Color.White
        )
    ){
        var total = 0.0
        if(title == "Ingresos"){
            total = balance?.incomesTotalAmount?:0.0
        }
        else{
            total = balance?.expensesTotalAmount?:0.0
        }
        val growth = balance?.growth ?: 0.0
        var typeIcon: ImageVector
        var colorIcon: Color
        if (growth >= 0.0) {
            typeIcon = Icons.Filled.KeyboardArrowUp
            colorIcon = Color.Green
        } else {
            typeIcon = Icons.Filled.KeyboardArrowDown
            colorIcon = Color.Red
        }

        Column(
            modifier = Modifier
                .padding(vertical = 8.dp, horizontal = 16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if(title == "Ingresos"){
                Icon(
                    imageVector = typeIcon,
                    contentDescription = "Down arrow",
                    tint = colorIcon,
                    modifier = Modifier.size(32.dp)
                )
            }else{
                Icon(
                    imageVector = Icons.Default.ShowChart,
                    contentDescription = "Down arrow",
                    tint = Color.Red,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = total.toString(),
                fontSize = 24.sp,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}