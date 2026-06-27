package com.quarz.appjetpackcompose.domain.model



data class MonthBalance(
    val id: Long = 0,
    var periodmonth: Int,
    var periodyear: Int,
    var balance: Double,
    var incomes: Double,
    var expenses: Double,
    var growth: Double,
    var percentage: Double
)