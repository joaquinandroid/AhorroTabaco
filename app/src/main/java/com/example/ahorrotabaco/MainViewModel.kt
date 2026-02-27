package com.example.ahorrotabaco

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application): AndroidViewModel(application){
    private val prefsManager = PrefsManager(application)

    val precioFlow: Flow<String> = prefsManager.precioFlow
    val numeroFlow: Flow<String> = prefsManager.numeroFlow
    val fechaState = prefsManager.fechaFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = System.currentTimeMillis()
    )
    val horaState = prefsManager.horaFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Pair(12, 0)
    )

    var pitillosDiariosInput by mutableStateOf("")
    val pitillosDiariosState = prefsManager.pitillosDiariosFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "0"
    )

    fun onPrecioChanged(nuevoPrecio: String){
        viewModelScope.launch {
            prefsManager.savePrecioCajetilla((nuevoPrecio))
        }
    }

    fun onNumeroChanged(nuevoNumero: String){
        viewModelScope.launch {
            prefsManager.saveNumeroPitillos((nuevoNumero))
        }
    }

    fun onFechaChanged(nuevaFecha: Long) {
        viewModelScope.launch {
            prefsManager.saveFecha(nuevaFecha)
        }
    }

    fun onHoraChanged(h: Int, m: Int) {
        viewModelScope.launch {
            prefsManager.saveHora(h, m)
        }
    }

    fun onPitillosDiariosChanged(nuevosPitillosDiarios: String) {
        viewModelScope.launch {
            prefsManager.savePitillosDiarios(nuevosPitillosDiarios)
        }
    }

    fun calcularAhorro(
        precioCajetilla: String,
        pitillosPorCajetilla: String,
        pitillosAlDia: String,
        fechaInicioMillis: Long,
        horaInicio: Pair<Int, Int>,
        currentTimeMillis: Long // Le pasamos el tiempo actual para el cálculo en vivo
    ): Double {
        return try {
            val precio = precioCajetilla.toDoubleOrNull() ?: 0.0
            val cantCajetilla = pitillosPorCajetilla.toIntOrNull() ?: 1
            val alDia = pitillosAlDia.toIntOrNull() ?: 0

            if (precio == 0.0 || alDia == 0) return 0.0

            // Combinar fecha y hora guardada
            val calendarInicio = java.util.Calendar.getInstance().apply {
                timeInMillis = fechaInicioMillis
                set(java.util.Calendar.HOUR_OF_DAY, horaInicio.first)
                set(java.util.Calendar.MINUTE, horaInicio.second)
                set(java.util.Calendar.SECOND, 0)
            }

            val diferenciaMillis = currentTimeMillis - calendarInicio.timeInMillis
            if (diferenciaMillis < 0) return 0.0

            // Cálculo: (Días transcurridos) * (Precio por pitillo) * (Pitillos diarios)
            val diasTranscurridos = diferenciaMillis.toDouble() / (1000 * 60 * 60 * 24)
            val precioPorPitillo = precio / cantCajetilla

            diasTranscurridos * alDia * precioPorPitillo
        } catch (e: Exception) {
            0.0
        }
    }

    fun obtenerTiempoTranscurrido(fechaInicioMillis: Long, horaInicio: Pair<Int, Int>, currentTime: Long): String {
        val calendarInicio = java.util.Calendar.getInstance().apply {
            timeInMillis = fechaInicioMillis
            set(java.util.Calendar.HOUR_OF_DAY, horaInicio.first)
            set(java.util.Calendar.MINUTE, horaInicio.second)
            set(java.util.Calendar.SECOND, 0)
        }

        val diferenciaMillis = currentTime - calendarInicio.timeInMillis

        if (diferenciaMillis <= 0) return "0d 00h 00m 00s"

        val segundosTotales = diferenciaMillis / 1000
        val dias = segundosTotales / (24 * 3600)
        val horas = (segundosTotales % (24 * 3600)) / 3600
        val minutos = (segundosTotales % 3600) / 60
        val segundos = segundosTotales % 60

        return "${dias}d ${String.format("%02dh %02dm %02ds", horas, minutos, segundos)}"
    }

    init {
        viewModelScope.launch {
            // Buscamos el valor guardado y lo asignamos al Input
            prefsManager.pitillosDiariosFlow.collect { valorGuardado ->
                // Solo actualizamos si el usuario no está escribiendo ya
                if (pitillosDiariosInput.isEmpty()) {
                    pitillosDiariosInput = valorGuardado
                }
            }
        }
    }
}