package com.quarz.appjetpackcompose.datastore

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.quarz.appjetpackcompose.domain.model.CategoryModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsManager(private val context: Context) {
    companion object {
        val NRO_INVOICE_INCOME = intPreferencesKey("nro_invoice_income")
        val NRO_INVOICE_EXPENSE = intPreferencesKey("nro_invoice_expense")
        val CATEGORIES = stringPreferencesKey("categories")
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun saveCategories(categories: String) {
        context.dataStore.edit { preferences ->
            preferences[CATEGORIES] = categories
        }
    }

    suspend fun saveNroInvoiceIncome(value: Int) {
        context.dataStore.edit { preferences ->
            preferences[NRO_INVOICE_INCOME] = value
        }
    }

    suspend fun saveNroInvoiceExpense(value: Int) {
        context.dataStore.edit { preferences ->
            preferences[NRO_INVOICE_EXPENSE] = value
        }
    }

    val getCategories: Flow<List<CategoryModel>> =
        context.dataStore.data.map { preferences ->
            val jsonString = preferences[CATEGORIES]

            if (jsonString.isNullOrEmpty()) {
                emptyList()
            } else {
                json.decodeFromString<List<CategoryModel>>(jsonString)
            }
        }

    val getnroInvoiceIncome: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[NRO_INVOICE_INCOME] ?: 1
        }

    val getnroInvoiceExpense: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[NRO_INVOICE_EXPENSE] ?: 1
        }
}