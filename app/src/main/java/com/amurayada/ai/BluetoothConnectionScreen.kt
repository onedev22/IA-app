package com.amurayada.ai

import android.bluetooth.BluetoothDevice
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BluetoothConnectionScreen(
    viewModel: BluetoothViewModel,
    connectionState: BluetoothViewModel.ConnectionState
) {
    val context = LocalContext.current
    var pairedDevices by remember { mutableStateOf<List<BluetoothDevice>>(emptyList()) }
    var hasPermissions by remember { mutableStateOf(false) }
    var permissionError by remember { mutableStateOf(false) }

    BluetoothPermissionHandler(
        onPermissionGranted = {
            hasPermissions = true
            viewModel.initializeBluetooth(context)
            pairedDevices = viewModel.getPairedDevices()
        },
        onPermissionDenied = { permissionError = true }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when {
            permissionError -> PermissionErrorScreen()
            !hasPermissions -> LoadingScreen(message = "Solicitando permisos...")
            else -> MainBluetoothScreen(
                viewModel = viewModel,
                connectionState = connectionState,
                pairedDevices = pairedDevices
            )
        }
    }
}

@Composable
fun MainBluetoothScreen(
    viewModel: BluetoothViewModel,
    connectionState: BluetoothViewModel.ConnectionState,
    pairedDevices: List<BluetoothDevice>
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "📱", fontSize = 80.sp)

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Calidad del Aire IA",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Conéctate ya tu sabe",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(48.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = when (connectionState) {
                    is BluetoothViewModel.ConnectionState.Connected -> MaterialTheme.colorScheme.primaryContainer
                    is BluetoothViewModel.ConnectionState.Error -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Estado:", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when (connectionState) {
                        is BluetoothViewModel.ConnectionState.Connected -> "✅ Conectado a ${connectionState.deviceName}"
                        is BluetoothViewModel.ConnectionState.Connecting -> "🔄 Conectando..."
                        is BluetoothViewModel.ConnectionState.Error -> "❌ ${connectionState.message}"
                        else -> "📱 Desconectado"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (pairedDevices.isNotEmpty()) {
            Text(
                text = "Dispositivos Emparejados:",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(pairedDevices) { device ->
                    BluetoothDeviceCard(
                        device = device,
                        onConnect = { viewModel.connectToDevice(context, device) }
                    )
                }
            }
        } else {
            Text(
                text = "No hay dispositivos Bluetooth emparejados",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (connectionState is BluetoothViewModel.ConnectionState.Connected) {
            Button(
                onClick = { viewModel.disconnect() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Desconectar", fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun PermissionErrorScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "❌", fontSize = 80.sp)
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "Permisos Requeridos",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "La app necesita permisos de Bluetooth para funcionar correctamente.",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Ve a Configuración → Apps → Calidad Aire IA → Permisos y activa Bluetooth.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

@Composable
fun LoadingScreen(message: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "⏳", fontSize = 80.sp)
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = message,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun BluetoothDeviceCard(device: BluetoothDevice, onConnect: () -> Unit) {
    Card(
        onClick = onConnect,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = device.name ?: "Dispositivo Desconocido",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = device.address,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
