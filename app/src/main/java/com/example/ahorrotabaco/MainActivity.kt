package com.example.ahorrotabaco

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ahorrotabaco.ui.theme.AhorroTabacoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AhorroTabacoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Greeting(modifier: Modifier = Modifier, viewModel: MainViewModel = viewModel()) {
    Column(
        modifier = Modifier.fillMaxSize(), // Importante: que la columna ocupe todo el espacio
        verticalArrangement = Arrangement.Center,   // Centrado Vertical
        horizontalAlignment = Alignment.CenterHorizontally // Centrado Horizontal
    ) {
        val precioCajetilla by viewModel.precioFlow.collectAsState(initial = "0")
        val numeroPitillos by viewModel.numeroFlow.collectAsState(initial = "0")
        val fechaSeleccionada by viewModel.fechaState.collectAsState()
        val horaMinutos by viewModel.horaState.collectAsState()
        // --- ESTADO PARA EL CÁLCULO EN VIVO ---
        var currentTime by remember { mutableStateOf(System.currentTimeMillis()) }
        LaunchedEffect(Unit) {
            currentTime = System.currentTimeMillis() // Carga inicial inmediata
            while (true) {
                kotlinx.coroutines.delay(10000) // Espera 10 segundos
                currentTime = System.currentTimeMillis() // Actualiza
            }
        }

        TextField(
            value = precioCajetilla,
            onValueChange = { viewModel.onPrecioChanged(it)},
            label = { Text("Indica el precio de la cajetilla") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        TextField(
            value = numeroPitillos,
            onValueChange = { viewModel.onNumeroChanged(it)},
            label = { Text("Indica la cantidad de pitillos de la cajetilla") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        TextField(
            value = viewModel.pitillosDiariosInput,
            onValueChange = {
                viewModel.pitillosDiariosInput = it
                viewModel.onPitillosDiariosChanged(it) // Guardar mientras escribe
            },
            label = { Text("¿Cuántos fumabas al día?") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(20.dp))

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = fechaSeleccionada
        )
        var showDatePicker by remember { mutableStateOf(false) }
        Button(onClick = { showDatePicker = true }) {
            val fechaLegible = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                .format(java.util.Date(fechaSeleccionada))
            Text("Fecha seleccionada: $fechaLegible")
        }
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            viewModel.onFechaChanged(it)
                        }
                        showDatePicker = false
                    }) { Text("OK") }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        val timePickerState = rememberTimePickerState(
            initialHour = horaMinutos.first,
            initialMinute = horaMinutos.second,
            is24Hour = true
        )
        var showTimePicker by remember { mutableStateOf(false) }
        Button(onClick = { showTimePicker = true }) {
            val textoHora = String.format("%02d:%02d", horaMinutos.first, horaMinutos.second)
            Text("Hora seleccionada: $textoHora")
        }
        if (showTimePicker) {
            AlertDialog(
                onDismissRequest = { showTimePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.onHoraChanged(timePickerState.hour, timePickerState.minute)
                        showTimePicker = false
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") }
                },
                text = {
                    TimePicker(state = timePickerState)
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        val ahorroTotal = viewModel.calcularAhorro(
            precioCajetilla = precioCajetilla,
            pitillosPorCajetilla = numeroPitillos,
            pitillosAlDia = viewModel.pitillosDiariosInput,
            fechaInicioMillis = fechaSeleccionada,
            horaInicio = horaMinutos,
            currentTimeMillis = currentTime
        )

        Text(
            text = "Has ahorrado hasta ahora:",
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium
        )
        Text(
            text = "${String.format("%.4f", ahorroTotal)} €", // 4 decimales para ver el movimiento
            style = androidx.compose.material3.MaterialTheme.typography.displayMedium,
            color = androidx.compose.ui.graphics.Color(0xFF4CAF50)
        )

        val tiempoTexto = viewModel.obtenerTiempoTranscurrido(fechaSeleccionada, horaMinutos, currentTime)
        Text(
            text = "Tiempo sin fumar:",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = tiempoTexto,
            style = MaterialTheme.typography.headlineLarge
        )
    }
}