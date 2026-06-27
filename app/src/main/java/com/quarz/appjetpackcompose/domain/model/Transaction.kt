package com.quarz.appjetpackcompose.domain.model

import java.time.LocalDateTime

data class Transaction(
    val code: String = "",
    val type: String = "Egreso",
    val amount: Double = 0.0,
    val category: String = "Comida",
    val date: LocalDateTime? = null,
    val description: String = "",
    val isExpense: Boolean = true
)