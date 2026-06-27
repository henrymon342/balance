package com.quarz.appjetpackcompose.pages

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.quarz.appjetpackcompose.datastore.SettingsManager
import com.quarz.appjetpackcompose.domain.model.CategoryModel
import com.quarz.appjetpackcompose.domain.model.MonthBalance
import com.quarz.appjetpackcompose.domain.model.Transaction
import com.quarz.appjetpackcompose.domain.model.TransactionError
import com.quarz.appjetpackcompose.presentation.balance.BalanceViewModel
import com.quarz.appjetpackcompose.presentation.transactionlist.TransactionViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Created by Henry Miranda Choque on 3/04/2026.
 */

@SuppressLint("ResourceAsColor")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AddPage(
    navController: NavHostController,
    viewModelTransaction: TransactionViewModel,
    viewModelMonthBalance: BalanceViewModel,
    modifier: Modifier
) {
    var transactionState by remember { mutableStateOf(Transaction(date = LocalDateTime.now())) }
    var showDatePicker by remember { mutableStateOf(false) }
    var monthBalance by remember {
        mutableStateOf(
            MonthBalance(
                periodmonth = 0,
                periodyear = 0,
                balance = 0.0,
                incomes = 0.0,
                expenses = 0.0,
                growth = 0.0,
                percentage = 0.0
            )
        )
    }

    val context = LocalContext.current
    val settingsManager = remember(context) { SettingsManager(context) }
    val nroInvoiceIncome by settingsManager.getnroInvoiceIncome.collectAsState(initial = 0)
    val nroInvoiceExpense by settingsManager.getnroInvoiceExpense.collectAsState(initial = 0)
    val categories by settingsManager.getCategories.collectAsState(initial = emptyList())
    val exists by viewModelMonthBalance.existPeriod.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFFBA3B46),
                    contentColor = Color.White,
                    actionColor = Color(0xFF4CAF50)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ExpenseIncomeToggle(
                selected = transactionState.type,
                onSelectedChange = { nuevoTipo ->
                    transactionState = transactionState.copy(
                        type = nuevoTipo,
                        isExpense = nuevoTipo == "Egreso"
                    )
                }
            )

            AmountInput(
                amount = transactionState.amount,
                onAmountChange = { nuevoMonto ->
                    transactionState = transactionState.copy(amount = nuevoMonto)
                }
            )

            CategoryInput(
                categories,
                transactionState.category
            ) { nuevaCategoria ->
                transactionState = transactionState.copy(category = nuevaCategoria)
            }

            DescripcionInput(
                transactionState.description,
                onDescriptionChange = { nuevaDescripcion ->
                    transactionState = transactionState.copy(description = nuevaDescripcion)
                }
            )

            DateInput(
                selectedDate = transactionState.date, // O tu variable de fecha
                showDatePicker = showDatePicker,      // El booleano que controla el modal
                onDateChange = { nuevaFecha ->
                    transactionState = transactionState.copy(date = nuevaFecha)
                },
                onDismissRequest = { mostrar -> showDatePicker = mostrar }
            )

            IndexInvoice(
                context,
                transactionState.type
            )

            Button(
                onClick = {
                    var currentNumber = 0
                    var currentChar = ""
                    if (transactionState.type == "Ingreso") {
                        currentNumber = nroInvoiceIncome
                        currentChar = "I"
                    } else { // EGRESO
                        currentNumber = nroInvoiceExpense
                        currentChar = "E"
                    }
                    val codeString = "${currentNumber}${currentChar}"
                    Log.d("TRANSACTION", codeString)
                    transactionState = transactionState.copy(code = codeString)

                    val validation = validateTransaction(transactionState)

                    updateBalanceData(transactionState, viewModelMonthBalance)

                    if (isValid(validation)) {
                        viewModelTransaction.addTransaction(transactionState)

                        updateBalanceData(transactionState, viewModelMonthBalance)

                        val datex = transactionState.date
                        val monthx = datex?.monthValue ?: 0
                        val yearx = datex?.year ?: 0

                        monthBalance = monthBalance.copy(periodmonth = monthx, periodyear = yearx)
                        transactionState = Transaction(date = LocalDateTime.now())
                        if (transactionState.type == "Ingreso") {
                            scope.launch {
                                settingsManager.saveNroInvoiceIncome(currentNumber + 1)
                            }
                        } else {
                            scope.launch {
                                settingsManager.saveNroInvoiceExpense(currentNumber + 1)
                            }
                        }
                    } else {
                        val message = listOfNotNull(
                            validation.codeError,
                            validation.amountError,
                            validation.dateError,
                            validation.descriptionError
                        ).joinToString("\n")
                        scope.launch {
                            snackbarHostState.showSnackbar(message)
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Guardar Transacción")
            }


            scope.launch {

                val currentBalance = viewModelMonthBalance.verifyMonthBalance(monthBalance.periodmonth, monthBalance.periodyear)

                /*
                if (currentBalance != null) {
                    println("Existe")
                    val balance = viewModelMonthBalance.balance.value!!
                    val newBalance = currentBalance.copy(
                        id = currentBalance.id,
                        balance = balance.balance,
                        incomes = balance.incomes,
                        expenses = balance.expenses,
                        growth = balance.growth,
                        percentage = balance.percentage,
                        periodmonth = balance.periodmonth,
                        periodyear = balance.periodyear
                    )

                    viewModelMonthBalance.updateMonthBalance(newBalance)
                }else{
                    val balance = viewModelMonthBalance.balance.value!!
                    viewModelMonthBalance.addBalanceMonthly(
                        MonthBalance(
                            periodmonth = monthBalance.periodmonth,
                            periodyear = monthBalance.periodyear,
                            balance = balance.balance,
                            incomes = balance.incomes,
                            expenses = balance.expenses,
                            growth = balance.growth,
                            percentage = balance.percentage
                        )
                    )
                }
                 */
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun updateBalanceData(
    transactionState: Transaction,
    viewModelMonthBalance: BalanceViewModel
) {
    val date = transactionState.date
    val now = LocalDate.now()
    val month = date?.monthValue ?: 0
    val year = date?.year ?: 0
    Log.d("BALANCE", "${month} - ${year}")

    viewModelMonthBalance.verifyPeriod(month, year)

    //val exists by viewModelMonthBalance.existBalancePeriod


    /*
    val verifyBalancePeriod = viewModelMonthBalance.existBalancePeriod(month, year)

    if(verifyBalancePeriod){
        Log.d("BALANCE", "${month} - ${year} EXISTE!")
    }else{
        Log.d("BALANCE", "${month} - ${year} NO EXISTE!")
        val monthBalance = repository
            .getProBalance(month, year)
            .firstOrNull()

        Log.d("BALANCE", monthBalance.toString())

        monthBalance?.let {
            repository.insertMonthBalance(it)
        }
    }

    viewModelMonthBalance.loadBalance(5,2026)
    val balance = viewModelMonthBalance.balance.value
    Log.d("ADD", balance.toString())
     */

}

fun isValid(errors: TransactionError): Boolean {
    return errors.codeError == null &&
            errors.amountError == null &&
            errors.dateError == null &&
            errors.descriptionError == null
}

fun validateTransaction(transaction: Transaction): TransactionError {

    var codeError: String? = null
    var amountError: String? = null
    var dateError: String? = null
    var descriptionError: String? = null

    if (transaction.code.isBlank()) {
        codeError = "El código es obligatorio"
    }

    if (transaction.amount <= 0.0) {
        amountError = "El monto debe ser mayor a 0"
    }

    if (transaction.date == null) {
        dateError = "Seleccione una fecha"
    }

    if (transaction.description.isBlank()) {
        descriptionError = "Ingrese una descripción"
    }

    return TransactionError(
        codeError,
        amountError,
        dateError,
        descriptionError
    )
}


@Composable
fun ExpenseIncomeToggle(
    selected: String,
    onSelectedChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.LightGray.copy(alpha = 0.2f))
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ToggleItem(
            text = "Egreso",
            isSelected = selected == "Egreso",
            onClick = { onSelectedChange("Egreso") },
            modifier = Modifier.weight(1f)
        )
        ToggleItem(
            text = "Ingreso",
            isSelected = selected == "Ingreso",
            onClick = { onSelectedChange("Ingreso") },
            modifier = Modifier.weight(1f)
        )
    }
    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
fun ToggleItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) Color.DarkGray else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else Color.Gray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun AmountInput(amount: Double, onAmountChange: (Double) -> Unit) {
    var textValue by remember(amount) {
        mutableStateOf(if (amount == 0.0) "" else amount.toString())
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Ingresar monto",
            color = Color.Gray,
            letterSpacing = 2.sp,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Bs",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            TextField(
                value = textValue,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                        textValue = newValue
                        onAmountChange(newValue.toDoubleOrNull() ?: 0.0)
                    }
                },
                placeholder = { Text("0.00") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryInput(categories: List<CategoryModel>, categoryx: String, onCategoryChange: (String) -> Unit) {

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp, horizontal = 4.dp)
    ) {
        item {
            SingleChoiceSegmentedButtonRow {
                categories.forEachIndexed { index, category ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = categories.size
                        ),
                        onClick = { onCategoryChange(category.name) },
                        selected = category.name == categoryx,
                        label = {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DescripcionInput(
    description: String,
    onDescriptionChange: (String) -> Unit // Tipo corregido
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Ingresar Descripción",
            color = Color.Gray,
            letterSpacing = 2.sp,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = description,
            onValueChange = onDescriptionChange,
            placeholder = { Text("Descripción", color = Color.LightGray) },
            shape = RoundedCornerShape(16.dp),
            // Permitir que el campo crezca si el texto es largo
            minLines = 2,
            maxLines = 4,
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
    Spacer(modifier = Modifier.height(16.dp))
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DateInput(
    selectedDate: LocalDateTime?,
    showDatePicker: Boolean,
    onDateChange: (LocalDateTime) -> Unit, // Cambiado a LocalDateTime para ser consistente
    onDismissRequest: (Boolean) -> Unit
) {
    val formatter = remember {
        DateTimeFormatter.ofPattern("dd/MM/yyyy")
    }

    val dateString = remember(selectedDate) {
        selectedDate?.format(formatter) ?: "Seleccionar fecha"
    }

    Column {
        DateSelectInput(
            selectedDate = dateString, // Pasamos el String formateado
            onClickCalendar = { onDismissRequest(true) }
        )

        if (showDatePicker) {
            DatePickerModalInput(
                onDateSelected = { millis ->
                    millis?.let {
                        val dateSelected = java.time.Instant.ofEpochMilli(it)
                            .atZone(java.time.ZoneOffset.UTC)
                            .toLocalDate()
                        onDateChange(dateSelected.atStartOfDay())
                    }
                    onDismissRequest(false)
                },
                onDismiss = { onDismissRequest(false) }
            )
        }
    }
}

@Composable
fun DateSelectInput(
    selectedDate: String,
    onClickCalendar: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onClickCalendar
        ) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = "Seleccionar fecha"
            )
        }
        Text(text = selectedDate)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerModalInput(
    onDateSelected: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onDateSelected(datePickerState.selectedDateMillis)
                onDismiss()
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
fun IndexInvoice(context: Context, type: String) {
    val settingsManager = remember { SettingsManager(context) }

    val nroInvoiceIncome by settingsManager.getnroInvoiceIncome.collectAsState(initial = null)
    val nroInvoiceExpense by settingsManager.getnroInvoiceExpense.collectAsState(initial = null)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Número de Factura:",
            color = Color.Gray,
            letterSpacing = 2.sp,
            fontSize = 14.sp
        )

        when (type) {
            "Egreso" -> {
                Text(text = "N° " + nroInvoiceExpense.toString().padStart(5, '0'))
            }

            "Ingreso" -> {
                Text(text = "N° " + nroInvoiceIncome.toString().padStart(5, '0'))
            }
        }
    }
}