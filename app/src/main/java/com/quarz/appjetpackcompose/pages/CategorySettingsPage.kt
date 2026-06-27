package com.quarz.appjetpackcompose.pages

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.quarz.appjetpackcompose.Constants.CategoryConstants.categoryIcons
import com.quarz.appjetpackcompose.Helpers.getIcon
import com.quarz.appjetpackcompose.datastore.SettingsManager
import com.quarz.appjetpackcompose.domain.model.CategoryModel
import com.quarz.appjetpackcompose.presentation.components.CategoryDialog
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Composable
fun CategorySettingsPage(navController: NavHostController, modifier: Modifier) {
    val context = LocalContext.current
    val settingsManager = remember(context) { SettingsManager(context) }
    val categories by settingsManager.getCategories.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showDialog by remember {
        mutableStateOf(false)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar"
                )
            }
        }
    ) { padding ->
        Log.d("CATEGORY-", categories.toString())
        LazyColumn {
            items(categories) { category ->
                Text(category.name)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF313131))
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            CategoriesList(
                categories = categories,
                onDelete = { item ->

                    scope.launch {
                        val updated = categories.filter { it.name != item.name }
                        val jsonString = Json.encodeToString(updated)
                        settingsManager.saveCategories(jsonString)
                    }
                },
                onUpdate = { old, new ->

                    scope.launch {
                        val updated = categories.map {
                            if (it.name == old.name) new else it
                        }
                        val jsonString = Json.encodeToString(updated)
                        settingsManager.saveCategories(jsonString)
                    }
                }
            )
        }
    }

    if (showDialog) {
        CategoryDialog(
            onDismissRequest = {
                showDialog = false
            },
            onConfirmation = { category ->
                Log.d("CATEGORY", category.toString())
                val newCategories = categories + category
                val jsonString = Json.encodeToString(newCategories)
                Log.d("CATEGORY", jsonString)
                scope.launch {
                    settingsManager.saveCategories(
                        jsonString
                    )
                }
                // acción guardar
                Toast.makeText(
                    context,
                    category.name,
                    Toast.LENGTH_SHORT
                ).show()
                showDialog = false
            },
            dialogTitle = "Nueva categoría"
        )
    }
}

@Composable
fun CategoriesList(
    categories: List<CategoryModel>,
    onDelete: (CategoryModel) -> Unit,
    onUpdate: (oldValue: CategoryModel, newValue: CategoryModel) -> Unit
) {

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {

        items(categories, key = { it.name }) { category ->

            var text by remember(category.name) {
                mutableStateOf(category.name)
            }
            var icon by remember(category.iconName) {
                mutableStateOf(category.iconName)
            }
            var expanded by remember { mutableStateOf(false) }


            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box {

                        IconButton(
                            onClick = { expanded = true }
                        ) {
                            Icon(
                                imageVector = getIcon(icon),
                                contentDescription = null
                            )
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            categoryIcons.forEach { item ->
                                DropdownMenuItem(
                                    text = {
                                        Text(item.name)
                                    },
                                    leadingIcon = {
                                        Icon(item.icon, null)
                                    },
                                    onClick = {
                                        icon = item.name
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("Categoría") }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (text.isNotBlank()) {
                                onUpdate(
                                    category,
                                    category.copy(
                                        name = text,
                                        iconName = icon
                                    )
                                )
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Guardar"
                        )
                    }

                    IconButton(
                        onClick = {
                            onDelete(category)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
