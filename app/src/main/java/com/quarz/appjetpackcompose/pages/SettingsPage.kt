package com.quarz.appjetpackcompose.pages

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun SettingsPage(
    navController: NavController,
    modifier: Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize()
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF313131))
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // TODO: CONFIGURACION DE DARK AND LIGHT MODE
            // TODO:
            item {
                HeaderReporte()

                ButtonRedirect("Categorias", "categorysettings", navController)
                ButtonRedirect("Test", "testsettings", navController)
            }
        }
    }
}

@Composable
fun ButtonRedirect(settingTitle: String, route: String, navController: NavController) {
    Button(
        onClick = {
            navController.navigate(route)
        },
        shape = RoundedCornerShape(16.dp)
    ) {
        Text("Configuración de ${settingTitle}")
    }
}

@Composable
fun HeaderReporte() {
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Settings",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(8.dp)
        )
    }
}