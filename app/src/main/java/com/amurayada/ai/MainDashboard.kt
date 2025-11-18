package com.amurayada.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MainDashboard(
    viewModel: BluetoothViewModel,
    airData: AirQualityData,
    ubicacion: String = "Ubicación desconocida"
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F131A))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {


        Text(
            text = ubicacion,
            fontSize = 32.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Calidad del Aire",
            fontSize = 18.sp,
            color = Color(0xFF9AA5B1)
        )

        Spacer(modifier = Modifier.height(20.dp))



        MainStatusCard(airData)


        Spacer(modifier = Modifier.height(24.dp))



        MetricsGrid(airData)


        Spacer(modifier = Modifier.height(24.dp))



        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1A1F27)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Interpretación del ICA",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "• 0 - BUENO: Aire limpio y seguro.\n" +
                            "• 1 - MALO: Puede afectar la salud.",
                    fontSize = 15.sp,
                    color = Color(0xFF9AA5B1)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))



        LastUpdateCard(airData.timestamp)
    }
}

@Composable
fun MainStatusCard(airData: AirQualityData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1F27)
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.Start
        ) {

            Text(
                text = airData.estado,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "ICA ${airData.ica}",
                fontSize = 20.sp,
                color = getICAColor(airData.ica)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Alerta: ${airData.nivel_alerta}",
                fontSize = 16.sp,
                color = Color(0xFF9AA5B1)
            )
        }
    }
}

@Composable
fun MetricsGrid(airData: AirQualityData) {
    Column {
        Row(Modifier.fillMaxWidth()) {
            MetricTile(
                title = "Temperatura",
                value = "${airData.temperatura}°C",
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            MetricTile(
                title = "Humedad",
                value = "${airData.humedad}%",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth()) {
            MetricTile(
                title = "Gases",
                value = "${airData.gases_ppm} ppm",
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            MetricTile(
                title = "Estado ICA",
                value = if (airData.ica == 0) "Aceptable" else "Malo",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun MetricTile(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F27))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 15.sp,
                color = Color(0xFF9AA5B1)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun LastUpdateCard(timestamp: Long) {
    val timeAgo = if (timestamp > 0) {
        val secondsAgo = (System.currentTimeMillis() - timestamp) / 1000
        when {
            secondsAgo < 60 -> "Hace ${secondsAgo}s"
            secondsAgo < 3600 -> "Hace ${secondsAgo / 60}m"
            else -> "Hace ${secondsAgo / 3600}h"
        }
    } else "Sin datos"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1F27)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🕒", fontSize = 22.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Última actualización",
                    color = Color(0xFF9AA5B1),
                    fontSize = 15.sp
                )
                Text(
                    text = timeAgo,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    }
}

private fun getICAColor(ica: Int): Color {
    return when (ica) {
        0 -> Color(0xFF27AE60)
        1 -> Color(0xFFE74C3C)
        else -> Color.Gray
    }
}
