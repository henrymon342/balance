package com.quarz.appjetpackcompose.domain.model

import androidx.compose.ui.graphics.Color

data class PieChartData(
    val color: Color,
    val value: Double,
    val category: String,
    val porcentage: Double = 0.0,
    val data: List<Transaction> = emptyList()
)