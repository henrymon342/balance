package com.quarz.appjetpackcompose.presentation.balance

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.quarz.appjetpackcompose.domain.model.BalanceByType
import com.quarz.appjetpackcompose.domain.model.DateTimeRange
import com.quarz.appjetpackcompose.domain.model.MonthBalance
import com.quarz.appjetpackcompose.domain.model.PieChartData
import com.quarz.appjetpackcompose.domain.repository.AdmiMoneyRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.LocalTime

class BalanceViewModel(
    private val repository: AdmiMoneyRepository

): ViewModel() {

    val lastBalances: StateFlow<List<MonthBalance>> =
        repository.getLastFiveBalances()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    private val _balanceState = MutableStateFlow<BalanceByType?>(null)
    val balanceState: StateFlow<BalanceByType?> = _balanceState

    fun loadBalance(range: DateTimeRange) {
        viewModelScope.launch {
            _balanceState.value = repository.getBalanceByRange(
                start = range.start,
                end = range.end
            ).first()
        }
    }



    fun updateMonthBalance(monthBalance: MonthBalance){
        viewModelScope.launch {
            repository.updateMonthBalance(monthBalance)
        }
    }

    fun deleteMonthBalance(monthBalance: MonthBalance) {
        viewModelScope.launch {
            repository.deleteMonthBalance(monthBalance)
        }
    }

    private val _existPeriod = MutableStateFlow<MonthBalance?>(null)
    val existPeriod: StateFlow<MonthBalance?> = _existPeriod

    fun verifyPeriod(
        month: Int,
        year: Int
    ) {
        viewModelScope.launch {

            val exists = repository.existBalancePeriod(
                month,
                year
            )

            _existPeriod.value = exists
        }
    }

    suspend fun verifyMonthBalance(
        month: Int,
        year: Int
    ): MonthBalance? {

        return repository
            .existBalancePeriod(month, year)
    }

    fun addBalanceMonthly(monthBalance: MonthBalance) {
        viewModelScope.launch {
            repository.insertMonthBalance(
                monthBalance
            )
        }
    }

    private val _balanceMonthState = MutableStateFlow<BalanceByType?>(null)
    val balanceMonthState: StateFlow<BalanceByType?> = _balanceMonthState

    @RequiresApi(Build.VERSION_CODES.O)
    fun loadMonthBalance(start: LocalDateTime, end: LocalDateTime) {
        viewModelScope.launch {
            repository.getDataBalance(start, end)
                .collect { balance ->
                    _balanceMonthState.value = balance
                }
        }
    }
}


class BalanceViewModelFactory(
    private val repository: AdmiMoneyRepository
): ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(BalanceViewModel::class.java)) {
            "Unknown ViewModel Class: ${modelClass.name}"
        }
        return BalanceViewModel(repository) as T
    }
}