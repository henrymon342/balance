package com.quarz.appjetpackcompose.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "month_balance_table")
data class MonthBalanceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "periodmonth")
    val periodmonth: Int,
    @ColumnInfo(name = "periodyear")
    val periodyear: Int,
    @ColumnInfo(name = "balance")
    val balance: Double,
    @ColumnInfo(name = "incomes")
    val incomes: Double,
    @ColumnInfo(name = "expenses")
    val expenses: Double,
    @ColumnInfo(name = "growth")
    val growth: Double,
    @ColumnInfo(name = "percentage")
    val percentage: Double
)
