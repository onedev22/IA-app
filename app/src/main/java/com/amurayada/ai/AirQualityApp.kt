package com.amurayada.ai

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

@Composable
fun AirQualityApp(bluetoothViewModel: BluetoothViewModel) {
    val connectionState by bluetoothViewModel.connectionState.collectAsState()
    val airData by bluetoothViewModel.airData.collectAsState()
    val context = LocalContext.current


    LaunchedEffect(Unit) {
        bluetoothViewModel.initializeBluetooth(context)
    }

    when (connectionState) {
        is BluetoothViewModel.ConnectionState.Connected ->
            MainDashboard(bluetoothViewModel, airData)
        else ->
            BluetoothConnectionScreen(bluetoothViewModel, connectionState)
    }
}