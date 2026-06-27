package com.quarz.appjetpackcompose.domain.model

import java.time.LocalDateTime

data class BalanceDateRange (
    val beginPeriod: LocalDateTime,
    val endPeriod: LocalDateTime,
    val balance: Double,
    val incomes: Double,
    val expenses: Double,
    var growth: Double,
    var percentage: Double
)

