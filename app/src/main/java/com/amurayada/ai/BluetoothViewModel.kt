package com.amurayada.ai

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.InputStream
import java.util.*

data class AirQualityData(
    val temperatura: Float = 0f,
    val humedad: Float = 0f,
    val gases_ppm: Int = 0,
    val ica: Int = 0,
    val estado: String = "DESCONOCIDO",
    val nivel_alerta: Int = 0,
    val timestamp: Long = 0
)

@SuppressLint("MissingPermission")
class BluetoothViewModel : ViewModel() {

    private val _connectionState =
        MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _airData = MutableStateFlow(AirQualityData())
    val airData: StateFlow<AirQualityData> = _airData.asStateFlow()

    private var bluetoothAdapter: BluetoothAdapter? = null
    private var socket: BluetoothSocket? = null
    private var inputStream: InputStream? = null
    private var readThread: Thread? = null

    private val gson = Gson()

    private val sppUUID =
        UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    sealed class ConnectionState {
        object Disconnected : ConnectionState()
        object Connecting : ConnectionState()
        data class Connected(val deviceName: String) : ConnectionState()
        data class Error(val message: String) : ConnectionState()
    }

    fun initializeBluetooth(context: Context) {
        try {
            bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()

            if (bluetoothAdapter == null)
                _connectionState.value = ConnectionState.Error("Bluetooth no disponible")
            else if (!bluetoothAdapter!!.isEnabled)
                _connectionState.value = ConnectionState.Error("Activa Bluetooth para continuar")

        } catch (e: Exception) {
            _connectionState.value =
                ConnectionState.Error(e.message ?: "Error inicializando Bluetooth")
        }
    }

    fun getPairedDevices(): List<BluetoothDevice> {
        return bluetoothAdapter?.bondedDevices?.toList() ?: emptyList()
    }

    fun connectToDevice(context: Context, device: BluetoothDevice) {
        viewModelScope.launch {
            _connectionState.value = ConnectionState.Connecting

            try {
                socket = device.createRfcommSocketToServiceRecord(sppUUID)
                socket?.connect()

                inputStream = socket?.inputStream
                _connectionState.value = ConnectionState.Connected(device.name ?: "Dispositivo")

                startReadingData()

            } catch (e: Exception) {
                _connectionState.value = ConnectionState.Error(e.message ?: "Error")
                disconnect()
            }
        }
    }


    private fun startReadingData() {
        readThread = Thread {
            val buffer = ByteArray(512)
            var bufferString = ""

            try {
                while (!Thread.currentThread().isInterrupted && inputStream != null) {
                    val bytes = inputStream!!.read(buffer)
                    if (bytes <= 0) continue

                    bufferString += String(buffer, 0, bytes)


                    val packets = bufferString.split("\n")
                    bufferString = packets.last()

                    for (line in packets.dropLast(1)) {
                        val clean = line.trim()

                        if (clean.startsWith("{") && clean.endsWith("}")) {
                            processJson(clean)
                        }
                    }
                }
            } catch (e: IOException) {
                viewModelScope.launch {
                    _connectionState.value = ConnectionState.Error("Conexión perdida")
                }
            }
        }

        readThread?.start()
    }

    private fun processJson(json: String) {
        try {
            val data = gson.fromJson(json, AirQualityData::class.java)

            viewModelScope.launch {
                _airData.value = data.copy(
                    timestamp = System.currentTimeMillis()
                )
            }

        } catch (e: JsonSyntaxException) {
            Log.e("Bluetooth", "JSON inválido -> $json")
        }
    }

    fun disconnect() {
        readThread?.interrupt()

        try { inputStream?.close() } catch (_: Exception) {}
        try { socket?.close() } catch (_: Exception) {}

        readThread = null
        inputStream = null
        socket = null

        _connectionState.value = ConnectionState.Disconnected
    }

    override fun onCleared() {
        super.onCleared()
        disconnect()
    }
}
