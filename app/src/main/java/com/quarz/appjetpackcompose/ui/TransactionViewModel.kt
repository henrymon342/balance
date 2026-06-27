package com.quarz.appjetpackcompose.ui

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.quarz.appjetpackcompose.data.repository.AdmiMoneyRepository
import com.quarz.appjetpackcompose.data.database.AdmiMoneyDatabase
import com.quarz.appjetpackcompose.domain.model.BalanceByType
import com.quarz.appjetpackcompose.domain.model.Transaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class TransactionViewModel(
    private val repository: AdmiMoneyRepository
) : ViewModel() {

    val transactions: StateFlow<List<Transaction>?> = repository.getAllTransactions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    /*
    @RequiresApi(Build.VERSION_CODES.O)
    val startDate = LocalDateTime.now().withDayOfMonth(1)
    @RequiresApi(Build.VERSION_CODES.O)
    val endDate = LocalDateTime.now()
    @RequiresApi(Build.VERSION_CODES.O)
    val x: StateFlow<List<BalanceByType>?> =
        repository.getBalanceGroupedByType(startDate, endDate)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )
     */
    fun addTransaction(code:String, type:String, amount:Double, category:String, date:LocalDateTime, description:String, isExpense:Boolean) {

        viewModelScope.launch {
            repository.insertTransaction(
                Transaction(
                    code, type, amount, category, date, description, isExpense
                ),
            )
        }
    }

    fun updateTask(transaction: Transaction) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }

    fun deleteTask(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun toggleTaskCompleted(transaction: Transaction) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }
}


class TransactionViewModelFactory(
    private val repository: AdmiMoneyRepository,
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(TransactionViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }
        return TransactionViewModel(repository) as T
    }
}