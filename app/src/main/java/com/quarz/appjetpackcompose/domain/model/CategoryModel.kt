package com.quarz.appjetpackcompose.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CategoryModel(
    val name: String,
    val iconName: String
)

