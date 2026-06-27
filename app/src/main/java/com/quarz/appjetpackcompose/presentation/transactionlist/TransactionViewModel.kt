package com.quarz.appjetpackcompose.presentation.transactionlist

import android.os.Build
import android.util.Log
import kotlinx.coroutines.flow.map
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.quarz.appjetpackcompose.Helpers.calculatePercentage
import com.quarz.appjetpackcompose.Helpers.getLastFiveRanges
import com.quarz.appjetpackcompose.Helpers.getMonthRange
import com.quarz.appjetpackcompose.domain.model.BalanceByType
import com.quarz.appjetpackcompose.domain.model.BalanceDateRange
import com.quarz.appjetpackcompose.domain.model.DateTimeRange
import com.quarz.appjetpackcompose.domain.model.PieChartData
import com.quarz.appjetpackcompose.domain.model.Transaction
import com.quarz.appjetpackcompose.domain.repository.AdmiMoneyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Date

class TransactionViewModel(
    private val repository: AdmiMoneyRepository):ViewModel() {
    val transactions: StateFlow<List<Transaction>?> = repository.getAllTransactions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /*
    @RequiresApi(Build.VERSION_CODES.O)
    val startDate = LocalDateTime.now().withDayOfMonth(1)
    @RequiresApi(Build.VERSION_CODES.O)
    val endDate = LocalDateTime.now()
    @RequiresApi(Build.VERSION_CODES.O)
    val statusBanlance: StateFlow<List<BalanceByType>?> =
        repository.getBalanceGroupedByType(startDate, endDate)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun getTransactionsMonthly(
        month: Int,
        year: Int
    ): Flow<List<Transaction>> {

        val startDate = LocalDateTime.of(
            year,
            month,
            1,
            0,
            0,
            0
        )

        val endDate = startDate
            .withDayOfMonth(startDate.toLocalDate().lengthOfMonth())
            .withHour(23)
            .withMinute(59)
            .withSecond(59)

        return repository.getMonthlyTransactions(
            startDate,
            endDate
        )
    }

    /*
    private val _totalBalancePeriod =
        MutableStateFlow<Double>(
            0.0
        )

    val totalBalancePeriod: StateFlow<Double> =
        _totalBalancePeriod

    @RequiresApi(Build.VERSION_CODES.O)
    fun loadTotalBalancePeriod(
        type: String
    ): List<BalanceByType> {
        viewModelScope.launch {

            _periodData.value =
                loadTotalBalancePeriod(type)
        }
    }
     */



    private val _periodData =
        MutableStateFlow<List<BalanceByType>>(
            emptyList()
        )

    val periodData: StateFlow<List<BalanceByType>> =
        _periodData

    @RequiresApi(Build.VERSION_CODES.O)
    fun loadPeriodData(
        type: String
    ) {
        viewModelScope.launch {

            _periodData.value =
                getPeriodData(type)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getPeriodData(
        type: String
    ): List<BalanceByType> {

        val balances = getLastFiveRanges(type)
            .map { range ->
                repository
                    .getBalanceByRange(
                        start = range.start,
                        end = range.end
                    )
                    .first()
            }
            .reversed()
            .toMutableList()

        for (i in 0 until balances.lastIndex) {

            val current = balances[i]
            val previous = balances[i + 1]

            val currentValue = current.balance
            val previousValue = previous.balance

            if (currentValue != null && previousValue != null) {

                val growth = calculatePercentage(currentValue, previousValue)

                balances[i] = current.copy(
                    growth = growth,
                    previewBalance = previousValue
                )
            }
        }

        return balances
    }
    //.filter { it.incomes.isNotEmpty() || it.expenses.isNotEmpty() }

    private val _pieCategoryData =
        MutableStateFlow<List<PieChartData>>(emptyList())

    val pieCategoryData: StateFlow<List<PieChartData>> =
        _pieCategoryData

    @RequiresApi(Build.VERSION_CODES.O)
    fun loadTransactionsByCategory(
        range: DateTimeRange
    ) {
        viewModelScope.launch {

            val colors = listOf(
                Color(0xFF2196F3),
                Color(0xFFFF9800),
                Color(0xFFCA237A),
                Color(0xFF9C27B0),
                Color(0xFF00BCD4),
                Color(0xFFFFC107),
                Color(0xFF8BC34A),
                Color(0xFF3F51B5),
                Color(0xFFFF5722)
            )

            repository.getMonthlyTransactions(
                startDate = range.start,
                endDate = range.end
            ).collect { transactions ->

                val groupedData = transactions
                    .filter {
                        it.type == "Egreso" &&
                                it.category != "Pagos"
                    }
                    .groupBy { it.category }

                val totalGeneral = groupedData
                    .values
                    .flatten()
                    .sumOf { it.amount }

                val chartData =
                    groupedData.entries.mapIndexed { index, entry ->

                        val totalCategory =
                            entry.value.sumOf { it.amount }

                        val percentage =
                            if (totalGeneral > 0) {
                                (totalCategory / totalGeneral) * 100
                            } else {
                                0.0
                            }

                        PieChartData(
                            color = colors[index % colors.size],
                            value = totalCategory,
                            category = entry.key,
                            porcentage = percentage,
                            data = entry.value
                        )
                    }

                _pieCategoryData.value = chartData
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    val month = LocalDate.now().monthValue
    @RequiresApi(Build.VERSION_CODES.O)
    val range = getMonthRange(2026, month)
    @RequiresApi(Build.VERSION_CODES.O)
    val start = range.start
    @RequiresApi(Build.VERSION_CODES.O)
    val end = range.end
    @RequiresApi(Build.VERSION_CODES.O)
    val transactionsRange = repository.getMonthlyTransactions(start, end)

    fun addTransaction(
        t: Transaction) {
        viewModelScope.launch {
            repository.insertTransaction(
                t
            )
        }
    }

    fun updateTransaction(transaction: Transaction){
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: Transaction){
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    val lastFiveTransactions = repository.getLastFiveTransactions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}

class TransactionViewModelFactory(
    private val repository: AdmiMoneyRepository
): ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(TransactionViewModel::class.java)) {
            "Unknown ViewModel Class: ${modelClass.name}"
        }
        return TransactionViewModel(repository) as T
    }
}