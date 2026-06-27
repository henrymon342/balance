package com.quarz.appjetpackcompose.domain.model

import com.quarz.appjetpackcompose.data.entities.TransactionEntity
import java.time.LocalDateTime

data class BalanceByType(
    val startDate: LocalDateTime,
    val endDate: LocalDateTime,
    val incomes: List<Transaction>,
    val expenses: List<Transaction>,
    val incomesTotalAmount: Double,
    val expensesTotalAmount: Double,
    val balance: Double?,
    val percentage: Double = 0.0,
    val growth: Double = 0.0,
    var periodString: String? = null,
    var previewBalance: Double? = null
)