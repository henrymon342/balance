package com.quarz.appjetpackcompose.presentation.transactionlist

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quarz.appjetpackcompose.domain.model.Transaction
import com.quarz.appjetpackcompose.presentation.components.TransactionItemCard

/*
private sealed class EditorState {
    data object Closed: EditorState()
    data object Add: EditorState()
    data class Edit(val transaction:Transaction): EditorState()
}*/

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionListScreen(
    viewModelTransaction: TransactionViewModel,
    modifier: Modifier = Modifier
) {
    val transactions by viewModelTransaction.transactions
        .collectAsStateWithLifecycle(emptyList())
    val transactionsRange by viewModelTransaction.transactionsRange
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var filterType by remember {
        mutableStateOf("Todos")
    }
    val filteredTransactions = when (filterType) {
        "Ingreso" -> transactionsRange.filter {
            it.type == "Ingreso"
        }
        "Egreso" -> transactionsRange.filter {
            it.type == "Egreso"
        }
        else -> transactionsRange
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        FilterButton("Todos", filterType) {
            filterType = it
        }
        FilterButton("Ingreso", filterType) {
            filterType = it
        }
        FilterButton("Egreso", filterType) {
            filterType = it
        }
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = 16.dp,
            vertical = 12.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (transactions!!.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillParentMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No existen transacciones aún.\nToca + para crear la primera.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(
                items = filteredTransactions,
                key = { it.code }
            ) { transaction ->
                TransactionItemCard(
                    transaction = transaction,
                    onEdit = {},
                    onDelete = {}
                )
            }
        }
    }
}

@Composable
fun FilterButton(
    text: String,
    selected: String,
    onClick: (String) -> Unit
) {
    Button(
        onClick = { onClick(text) },
        colors = if (text == selected)
            ButtonDefaults.buttonColors(containerColor = Color.DarkGray)

        else
            ButtonDefaults.buttonColors()
    ) {
        Text(text)
    }
}
