package com.quarz.appjetpackcompose.pages

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import com.quarz.appjetpackcompose.presentation.balance.BalanceViewModel
import com.quarz.appjetpackcompose.presentation.transactionlist.TransactionViewModel
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.quarz.appjetpackcompose.R
import com.quarz.appjetpackcompose.domain.model.BalanceByType
import com.quarz.appjetpackcompose.domain.model.DateTimeRange
import com.quarz.appjetpackcompose.domain.model.PieChartData
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import androidx.compose.ui.unit.dp
import com.quarz.appjetpackcompose.Helpers.getAnaliticsPeriod
import com.quarz.appjetpackcompose.presentation.components.BalanceCard
import com.quarz.appjetpackcompose.presentation.components.BalanceDetailDialog
import com.quarz.appjetpackcompose.presentation.components.BalanceTubeItem
import java.time.format.TextStyle
import java.util.Locale

/**
 * Created by Henry Miranda Choque on 3/04/2026.
 */

@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun ReportPage(
    viewModelMonthBalance: BalanceViewModel,
    viewModelTransaction: TransactionViewModel,
    modifier: Modifier
) {
    val balances by viewModelMonthBalance.balanceState.collectAsState()
    val totalBalance = remember {
        mutableStateOf(0)
    }

    //val balances by viewModelMonthBalance.balance.collectAsState(
    val today = LocalDate.now()
    val pieCategoryData by viewModelTransaction.pieCategoryData.collectAsState()
    val periodData by viewModelTransaction.periodData.collectAsState()
    var selectedTypePeriod by remember {
        mutableStateOf("Semanal")
    }
    var selectedRange by remember {
        mutableStateOf(
            DateTimeRange(
                start = today.atStartOfDay(),
                end = today.atTime(LocalTime.MAX)
            )
        )
    }
    LaunchedEffect(selectedRange) {
        val monthSelected = selectedRange!!.start.monthValue
        val yearSelected = selectedRange.end.year
        viewModelMonthBalance.loadBalance(
            range =
            DateTimeRange(
                selectedRange.start,
                selectedRange.end
            )
        )
        viewModelTransaction.loadTransactionsByCategory(selectedRange)
        viewModelTransaction.loadPeriodData(selectedTypePeriod)
    }
    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF313131))
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FinancePeriodSelector(
                    selectedOption = selectedTypePeriod,

                    onOptionSelected = {
                        selectedTypePeriod = it
                    },

                    onRangeSelected = { range ->
                        selectedRange = range
                    }
                )

                selectedRange?.let { range ->
                    val startDate = range.start.format(DateTimeFormatter.ofPattern("dd/MM/yy"))
                    val endDate = range.end.format(DateTimeFormatter.ofPattern("dd/MM/yy"))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            // Fondo oscuro semitransparente o un gris ligeramente más claro que el fondo general
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.DarkGray) // Ajusta al color exacto de tu paleta gris oscuro
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange, // Icono nativo de rango de fechas/calendario
                            contentDescription = "Periodo",
                            tint = Color.Gray,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(18.dp) // Tamaño sutil para el icono
                        )

                        Text(
                            text = "Periodo: $startDate al $endDate",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCCCCCC) // Un gris claro/blanco apagado para mejor contraste sobre el fondo gris
                        )
                    }
                }

                CardBalanceDetail(periodData, selectedTypePeriod)
                PeriodIndicator(periodData, selectedTypePeriod)

                //ContentBody(balances)
            }
            item {
                Column() {
                    CategoryGraphycs(pieCategoryData, selectedTypePeriod)
                    CashFlowChart()
                    //CashFlowChart()
                }
            }

        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CardBalanceDetail(periodData: List<BalanceByType>, selectedTypePeriod: String) {
    if (periodData.isNotEmpty()) {
        val firstBalance: BalanceByType? = periodData.getOrNull(0)
        val secondBalance: BalanceByType? = periodData.getOrNull(1)
        //val firstBalance: BalanceByType = periodData[0]
        //val secondBalance: BalanceByType? = periodData.getOrNull(1)
        val result = getAnaliticsPeriod(firstBalance, secondBalance)

        periodData.forEach { item ->
            Log.d("ITEMS-",  "${item.startDate} | ${item.balance}")
        }

        BalanceCard(result, firstBalance, selectedTypePeriod)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PeriodIndicator(periodData: List<BalanceByType>, selectedTypePeriod: String) {
    var showDialog by remember {
        mutableStateOf(false)
    }
    var currentItem by remember {
        mutableStateOf<BalanceByType?>(null)
    }

    when (selectedTypePeriod) {
        "Semanal" -> {
            periodData.forEachIndexed { index, item ->
                item.periodString = (index + 1).toString()
            }
        }

        "Mensual" -> {
            periodData.forEach { item ->
                if (item.startDate != null) {
                    item.periodString = item.startDate.month.getDisplayName(
                        TextStyle.FULL,
                        Locale("es", "ES")
                    )
                }
            }
        }

        "Anual" -> {
            periodData.forEach { item ->
                if (item.startDate != null) {
                    item.periodString = item.startDate.year.toString()
                }
            }
        }
    }

    Column {
        if (periodData.isEmpty()) {
            Text("No hay datos")
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                periodData.forEach { item ->
                    BalanceTubeItem(item, onClick = {
                        if (item.startDate != null) {
                            showDialog = true
                            currentItem = item
                        }
                    })

                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Legend()
        }
    }
    if (showDialog) {
        BalanceDetailDialog(
            selectedTypePeriod,
            monthBalance = currentItem!!,
            onDismissRequest = {
                showDialog = false
            },
            currentItem!!.expenses.plus(currentItem!!.incomes)
        )
    }

    periodData.forEach {
        Column {
            /*

Text(
    text = "${it.startDate.format(DateTimeFormatter.ofPattern("dd/MM/yy"))} - ${
        it.endDate.format(
            DateTimeFormatter.ofPattern("dd/MM/yy")
        )
    }"
)
Text(text = it.balance.toString())
Text(text = "-----------------------}")
Text(text = "INCOMES")
it?.incomes?.forEach {
    Text(text = "${it.type}-${it.amount}")
}
Text(text = "${it?.incomesTotalAmount}")
Text(text = "-----------------------}")
Text(text = "EXPENSES")
it?.expenses?.forEach {
    Text(text = "${it.type}-${it.amount}")
}
Text(text = "${it?.expensesTotalAmount}")
Text(text = "-----------------------}")
Text(text = "GROWTH - ${it?.growth}")
Text(text = "-----------------------}")
Text(text = "${it?.percentage}%")
Text(text = "-----------------------}")
Text(text = "${it?.balance}")
Text(text = "-----------------------}")
 */
        }
    }
}

@Composable
fun Legend() {
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(Color(0xFF2E7D32), CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("INGRESO", fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.width(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(Color(0xFFC62828), CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("EGRESO", fontSize = 12.sp)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ContentBody(balances: BalanceByType?) {
    Column {
        Text(text = balances?.balance.toString())
        Text(text = "-----------------------}")
        Text(text = "INCOMES")
        balances?.incomes?.forEach {
            Text(text = "${it.type}-${it.amount}")
        }
        Text(text = "${balances?.incomesTotalAmount}")
        Text(text = "-----------------------}")
        Text(text = "EXPENSES")
        balances?.expenses?.forEach {
            Text(text = "${it.type}-${it.amount}")
        }
        Text(text = "${balances?.expensesTotalAmount}")
        Text(text = "-----------------------}")
    }
}

@Composable
fun CashFlowChart() {

}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CategoryGraphycs(
    categoryData: List<PieChartData>,
    selectedTypePeriod: String,
    strokeWidth: Dp = 32.dp
) {
    val totalValue = categoryData.sumOf { it.value }
    Text(
        text = "Porcentaje de egresos ",
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        textAlign = TextAlign.Center,
        color = Color.White,
        letterSpacing = 2.sp,
        fontSize = 14.sp
    )
    if (categoryData.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp) // 1. Padding EXTERNO (separa la caja de otros componentes o bordes)
                .height(128.dp)
                .clip(RoundedCornerShape(12.dp)) // 2. Recorta la forma con bordes redondeados
                .background(colorResource(id = R.color.dark)) // 3. Pinta el fondo respetando el recorte
                .padding(8.dp), // 4. Padding INTERNO (separa el texto interno de los bordes de la caja)
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "NO EXISTEN REGISTROS PARA EL RANGO SELECCIONADO",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    } else {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // El Gráfico
            Box(
                modifier = Modifier.size(128.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    var startAngle = -90.0 // Empezamos desde arriba

                    categoryData.forEach { segment ->
                        val sweepAngle = (segment.value / totalValue) * 360
                        drawArc(
                            color = segment.color,
                            startAngle = startAngle.toFloat(),
                            sweepAngle = sweepAngle.toFloat(),
                            useCenter = false,
                            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Butt)
                        )
                        startAngle += sweepAngle
                    }
                }
                Text(
                    text = totalValue.toString(),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            // La Leyenda
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                categoryData.forEach { item ->
                    LegendItem(item, selectedTypePeriod)
                }
            }
        }
    }


}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun FinancePeriodSelector(
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    onRangeSelected: (DateTimeRange) -> Unit
) {
    val options = listOf("Semanal", "Mensual", "Anual")
    var selectedOption by remember { mutableStateOf(options[0]) }

    // Ejecutar selección inicial al cargar
    LaunchedEffect(Unit) {
        onRangeSelected(calculateDateTimeRange(selectedOption))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(
            8.dp,
            Alignment.CenterHorizontally
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { option ->
            val isSelected = selectedOption == option

            FilterChip(
                selected = isSelected,
                onClick = {
                    onOptionSelected(option)
                    selectedOption = option
                    onRangeSelected(calculateDateTimeRange(option))
                },
                label = {
                    Text(text = option, style = MaterialTheme.typography.labelLarge)
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF001524), // Azul oscuro de tu paleta
                    selectedLabelColor = Color.White,
                    containerColor = Color.Transparent
                ),
                border = if (isSelected) null else FilterChipDefaults.filterChipBorder(
                    borderColor = Color.LightGray,
                    enabled = true,
                    selected = false
                )
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun calculateDateTimeRange(selection: String): DateTimeRange {
    val now = LocalDateTime.now()
    val todayStart = now.toLocalDate().atStartOfDay()

    return when (selection) {
        "Semanal" -> {
            val start = todayStart.with(DayOfWeek.MONDAY)
            val end = start.plusDays(6).toLocalDate().atTime(LocalTime.MAX)
            DateTimeRange(start, end)
        }

        "Mensual" -> {
            val start = todayStart.withDayOfMonth(1)
            val end = start.plusMonths(1).minusDays(1).toLocalDate().atTime(LocalTime.MAX)
            DateTimeRange(start, end)
        }

        "Anual" -> {
            val start = todayStart.withDayOfYear(1)
            val end = start.withDayOfYear(start.toLocalDate().lengthOfYear()).toLocalDate()
                .atTime(LocalTime.MAX)
            DateTimeRange(start, end)
        }

        else -> { // Diario
            DateTimeRange(todayStart, todayStart.toLocalDate().atTime(LocalTime.MAX))
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun LegendItem(data: PieChartData, selectedTypePeriod: String) {
    var selectedCategoryData by remember { mutableStateOf<PieChartData?>(null) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(data.color, shape = CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .clickable {
                    selectedCategoryData = data
                },
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = data.category,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Bs. ${data.value}",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "${"%.1f".format(data.porcentage)}%",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    selectedCategoryData?.let { dataToShow ->
        CategoryGroupDetailDialog(
            data = dataToShow,
            selectedTypePeriod,
            onDismissRequest = {
                // Al cerrar, volvemos el estado a null para que el diálogo desaparezca
                selectedCategoryData = null
            }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CategoryGroupDetailDialog(data: PieChartData, selectedTypePeriod: String, onDismissRequest: () -> Unit) {


    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = Color.DarkGray,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "GASTO ${selectedTypePeriod.toUpperCase()} EN ${data.category.toUpperCase()}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        },
        text = {
            LazyColumn {
                item{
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
                            text = "Monto",
                            modifier = Modifier.weight(1f),
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                items(data.data) { item ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        item.date?.let {
                            Text(
                                text = it.format(DateTimeFormatter.ofPattern("dd/MM/yy")),
                                color = Color.White
                            )
                        }

                        Text(
                            text = item.description,
                            color = Color.White
                        )

                        Text(
                            text = "Bs. ${item.amount}",
                            color = Color.Red
                        )
                    }
                }

                item {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1E1E1E))
                            .padding(4.dp),

                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Text(
                            text = "TOTAL",
                            modifier = Modifier.weight(2f),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        )
                        Text(
                            text = "Bs. ${data.value}",
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1E1E1E))
                            .padding(4.dp),

                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Text(
                            text = "PORCENTAJE",
                            modifier = Modifier.weight(2f),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        )

                        Text(
                            text = "${"%.1f".format(data.porcentage)}%",
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End,
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                        )
                    }
                }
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
