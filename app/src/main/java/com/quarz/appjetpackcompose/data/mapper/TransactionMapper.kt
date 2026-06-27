package com.quarz.appjetpackcompose.data.mapper

import com.quarz.appjetpackcompose.data.entities.TransactionEntity
import com.quarz.appjetpackcompose.domain.model.Transaction

fun TransactionEntity.toDomain(): Transaction = Transaction(
    code = code,
    type = type,
    amount = amount,
    category = category,
    date = date,
    description = description,
    isExpense = isExpense
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = 0,
    code = code,
    type = type,
    amount = amount,
    category = category,
    date = date,
    description = description,
    isExpense = isExpense
)
