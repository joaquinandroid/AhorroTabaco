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
        currentTimeMillis: Long
    ): Double {
        return try {
            val precio = precioCajetilla.toDoubleOrNull() ?: 0.0
            val cantCajetilla = pitillosPorCajetilla.toIntOrNull() ?: 1
            val alDia = pitillosAlDia.toIntOrNull() ?: 0

            if (precio == 0.0 || alDia == 0 || cantCajetilla <= 0) return 0.0

            // CORRECCIÓN DE ZONA HORARIA
            val tiempoInicioCorrecto = combinarFechaYHora(fechaInicioMillis, horaInicio)

            val diferenciaMillis = currentTimeMillis - tiempoInicioCorrecto
            if (diferenciaMillis < 0) return 0.0

            val diasTranscurridos = diferenciaMillis.toDouble() / (1000 * 60 * 60 * 24)
            val precioPorPitillo = precio / cantCajetilla

            diasTranscurridos * alDia * precioPorPitillo
        } catch (e: Exception) {
            0.0
        }
    }

    private fun combinarFechaYHora(fechaMillisUtc: Long, horaMinutos: Pair<Int, Int>): Long {
        val calendarUtc = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = fechaMillisUtc
        }
        return java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.YEAR, calendarUtc.get(java.util.Calendar.YEAR))
            set(java.util.Calendar.MONTH, calendarUtc.get(java.util.Calendar.MONTH))
            set(java.util.Calendar.DAY_OF_MONTH, calendarUtc.get(java.util.Calendar.DAY_OF_MONTH))
            set(java.util.Calendar.HOUR_OF_DAY, horaMinutos.first)
            set(java.util.Calendar.MINUTE, horaMinutos.second)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun obtenerTiempoTranscurrido(fechaInicioMillis: Long, horaInicio: Pair<Int, Int>, currentTime: Long): String {
        // CORRECCIÓN DE ZONA HORARIA
        val tiempoInicioCorrecto = combinarFechaYHora(fechaInicioMillis, horaInicio)

        val diferenciaMillis = currentTime - tiempoInicioCorrecto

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