package com.quarz.appjetpackcompose.domain.model

data class TransactionError(
    val codeError: String? = null,
    val amountError: String? = null,
    val dateError: String? = null,
    val descriptionError: String? = null
)