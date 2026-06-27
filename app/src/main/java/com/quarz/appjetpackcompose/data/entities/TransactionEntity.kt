package com.quarz.appjetpackcompose.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.quarz.appjetpackcompose.domain.model.Transaction
import java.time.LocalDateTime
import java.util.Date

@Entity(tableName = "transaction_table")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo("id")
    val id: Long = 0,
    @ColumnInfo("code") val code: String,
    @ColumnInfo("type") val type: String,
    @ColumnInfo("amount") val amount: Double,
    @ColumnInfo("category") val category:String,
    @ColumnInfo("date") val date: LocalDateTime?,
    @ColumnInfo("description") val description: String,
    @ColumnInfo("isExpense") val isExpense: Boolean
    )
