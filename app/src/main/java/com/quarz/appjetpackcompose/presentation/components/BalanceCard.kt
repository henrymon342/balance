package com.quarz.appjetpackcompose.presentation.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quarz.appjetpackcompose.R
import com.quarz.appjetpackcompose.domain.model.BalanceByType
import com.quarz.appjetpackcompose.domain.model.BalanceDateRange

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BalanceCard(
    balance: BalanceDateRange?,
    secondBalance: BalanceByType?,
    selectedTypePeriod: String
) {
    var typeBalance:String = ""
    when(selectedTypePeriod){
        "Semanal" ->
            typeBalance = "semanal"
        "Mensual" ->
            typeBalance = "mensual"
        "Anual" ->
            typeBalance = "anual"
    }


    var tendencia: ImageVector = Icons.Default.Remove
    var colorIconTendencia: Color = Color.Gray
    var tendencyDescription = ""
    if (balance?.percentage != null) {
        if (balance?.percentage!! > 0) {
            tendencia = Icons.Default.TrendingUp
            colorIconTendencia = Color.Green
            tendencyDescription = "Crecimiento $typeBalance"
        } else {
            tendencia = Icons.Default.TrendingDown
            colorIconTendencia = Color.Red
            tendencyDescription = "Decrecimiento $typeBalance"
        }
    }
    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp)) {
        Card(
            modifier = Modifier
                .fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Color.DarkGray)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth()
            ) {
                // 🔹 Izquierda (balance)
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth()
                ) {
                    Row() {

                        Text(
                            text = "Balance $typeBalance",
                            modifier = Modifier
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            color = Color.White,
                            letterSpacing = 2.sp,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp), // Te sugiero un padding para que no pegue al borde de la pantalla
                        horizontalArrangement = Arrangement.SpaceBetween, // <--- Esto empuja los extremos
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${balance?.balance} Bs.",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Column(
                            horizontalAlignment = Alignment.End // Alinea el texto de abajo hacia la derecha para que se vea ordenado
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = tendencia,
                                    contentDescription = "Tendencia",
                                    tint = colorIconTendencia
                                )

                                Spacer(modifier = Modifier.width(4.dp)) // Reducido a 4.dp para que el porcentaje esté más cerca del icono

                                Text(
                                    text = "${balance?.percentage?.let { "%.2f".format(it) } ?: "0.00"}%",
                                    fontSize = 18.sp,
                                    color = colorIconTendencia, // Te sugiero usar el mismo color del icono (rojo/verde) para mejorar la UI
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = tendencyDescription,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                        }
                    }


                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            // Fondo oscuro semitransparente o un gris ligeramente más claro que el fondo general
                            .clip(RoundedCornerShape(8.dp))
                            .background(colorResource(id = R.color.grayse)) // Ajusta al color exacto de tu paleta gris oscuro
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    )
                    {
                        Text(
                            text = "Balance previo: ${secondBalance?.previewBalance?:"-"} Bs.",
                            modifier = Modifier
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            color = Color.White,
                            letterSpacing = 2.sp,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

}

