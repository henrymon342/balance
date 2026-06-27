package com.quarz.appjetpackcompose.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.quarz.appjetpackcompose.Constants.CategoryConstants.categoryIcons
import com.quarz.appjetpackcompose.Helpers.getIcon
import com.quarz.appjetpackcompose.domain.model.CategoryModel

@Composable
fun CategoryDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: (CategoryModel) -> Unit,
    dialogTitle: String
) {

    var categoryText by remember {
        mutableStateOf("")
    }
    var iconName by remember {
        mutableStateOf("Home")
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(dialogTitle)
        },
        text = {
            Column {

                OutlinedTextField(
                    value = categoryText,
                    onValueChange = { name ->
                        categoryText = name
                    },
                    label = { Text("Categoría") },
                    leadingIcon = {
                        Icon(
                            imageVector = getIcon(iconName),
                            contentDescription = null
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    items(categoryIcons.size) { index ->

                        val item = categoryIcons[index]

                        IconButton(
                            onClick = {
                                iconName = item.name
                            }
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.name,
                                tint = if (iconName == item.name)
                                    MaterialTheme.colorScheme.primary
                                else
                                    LocalContentColor.current
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmation(CategoryModel(
                        name = categoryText,
                        iconName = iconName
                    ))
                }
            ) {
                Text("Aceptar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest
            ) {
                Text("Cancelar")
            }
        }
    )
}
