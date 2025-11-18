package com.amurayada.ai.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amurayada.ai.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AirViewModel : ViewModel() {

    private val _ubicacion = MutableStateFlow("Ubicación no disponible")
    val ubicacion: StateFlow<String> = _ubicacion

    fun cargarUbicacion(context: Context) {
        viewModelScope.launch {
            val helper = LocationHelper(context)
            val loc = helper.getLastLocation()

            _ubicacion.value = if (loc != null) {
                "Lat: ${loc.latitude}, Lon: ${loc.longitude}"
            } else {
                "No se pudo obtener la ubicación"
            }
        }
    }
}
