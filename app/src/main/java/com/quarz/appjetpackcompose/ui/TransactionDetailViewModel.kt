package com.quarz.appjetpackcompose.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.quarz.appjetpackcompose.data.repository.AdmiMoneyRepository
import com.quarz.appjetpackcompose.domain.model.Transaction
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.lang.IllegalArgumentException
import java.time.LocalDateTime
import java.util.Date

class TransactionDetailViewModel(
    private val transactionRepository: AdmiMoneyRepository,
    transactionId: Long
): ViewModel() {
    val transaction: StateFlow<Transaction?> = transactionRepository
        .getTransactionById(transactionId)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            null
        )

    fun updateTransaction(code: String, type: String, amount:Double, category:String, date:LocalDateTime, description:String) {
        val currentTransaction = transaction.value ?: return
        viewModelScope.launch {
            transactionRepository.updateTransaction(currentTransaction.copy(code, type, amount, category, date, description))
        }
    }

    fun deleteTransaction(onDelete: () -> Unit){
        val currentTransaction = transaction.value ?: return
        viewModelScope.launch {
            transactionRepository.deleteTransaction(currentTransaction)
            onDelete()
        }
    }
}

class TransactionDetailViewModelFactory(
    private val repository: AdmiMoneyRepository,
    private val transactionId: Long
): ViewModelProvider.Factory{
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if(modelClass.isAssignableFrom(TransactionDetailViewModel::class.java)){
            return TransactionDetailViewModel(repository,transactionId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}