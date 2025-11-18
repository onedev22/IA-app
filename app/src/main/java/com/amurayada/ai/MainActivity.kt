package com.amurayada.ai

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private val bluetoothViewModel: BluetoothViewModel by viewModels()
    private val TAG = "MainActivity"

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->

            if (permissions.values.all { it }) {
                initializeAppWithBluetooth()
            } else {
                showPermissionError()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkPermissions()
    }

    private fun checkPermissions() {
        val requiredPermissions = getRequiredPermissions()

        val allGranted = requiredPermissions.all { perm ->
            ContextCompat.checkSelfPermission(this, perm) ==
                    PackageManager.PERMISSION_GRANTED
        }

        if (allGranted) initializeAppWithBluetooth()
        else requestPermissionsScreen(requiredPermissions)
    }

    private fun getRequiredPermissions(): Array<String> {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )

            Build.VERSION.SDK_INT == Build.VERSION_CODES.R -> arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN
            )

            else -> arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun requestPermissionsScreen(permissions: Array<String>) {
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text("🔵", fontSize = 80.sp)
                        Spacer(Modifier.height(24.dp))

                        Text(
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                                "Permisos Bluetooth"
                            else "Permiso de Ubicación",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(16.dp))

                        Text(
                            "Necesitamos permisos para buscar dispositivos Bluetooth cercanos.",
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(32.dp))

                        Button(
                            onClick = {
                                requestPermissionLauncher.launch(permissions)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Conceder Permisos")
                        }
                    }
                }
            }
        }
    }

    private fun initializeAppWithBluetooth() {
        val bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        val adapter = bluetoothManager.adapter ?: return showError("Bluetooth no disponible")

        if (!adapter.isEnabled) {
            showError("Bluetooth está desactivado")
            return
        }

        try {
            adapter.bondedDevices // Prueba de permiso real
        } catch (e: SecurityException) {
            showPermissionError()
            return
        }

        bluetoothViewModel.initializeBluetooth(this)
        showMainApp()
    }

    private fun showMainApp() {
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    AirQualityApp(bluetoothViewModel)
                }
            }
        }
    }

    private fun showPermissionError() {
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text("❌", fontSize = 80.sp)
                        Spacer(Modifier.height(24.dp))

                        Text(
                            "Permisos Denegados",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = { checkPermissions() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Intentar Nuevamente")
                        }
                    }
                }
            }
        }
    }

    private fun showError(msg: String) {
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text("⚠️", fontSize = 80.sp)
                        Spacer(Modifier.height(24.dp))

                        Text(msg, textAlign = TextAlign.Center)

                        Spacer(Modifier.height(32.dp))

                        Button(
                            onClick = { checkPermissions() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Reintentar")
                        }
                    }
                }
            }
        }
    }
}
