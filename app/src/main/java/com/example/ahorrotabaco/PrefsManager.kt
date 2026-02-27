package com.example.ahorrotabaco

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

class PrefsManager (private val context: Context){
    private val PRECIOCAJETILLA_KEY = stringPreferencesKey("precio_cajetilla")
    private val NUMEROPITILLOS_KEY = stringPreferencesKey("numero_pitillos")
    private val FECHA_KEY = longPreferencesKey("fecha_registro")

    private val HORA_KEY = intPreferencesKey("hora_registro")
    private val MINUTOS_KEY = intPreferencesKey("minutos_registro")
    private val PITILLOS_DIARIOS_KEY = stringPreferencesKey("pitillos_diarios")
    val precioFlow: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[PRECIOCAJETILLA_KEY] ?: "0" }

    val numeroFlow: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[NUMEROPITILLOS_KEY] ?: "0" }

    val fechaFlow: Flow<Long> = context.dataStore.data
        .map { preferences ->
            preferences[FECHA_KEY] ?: System.currentTimeMillis()
        }

    val horaFlow: Flow<Pair<Int, Int>> = context.dataStore.data
        .map { preferences ->
            val h = preferences[HORA_KEY] ?: 12
            val m = preferences[MINUTOS_KEY] ?: 0
            Pair(h, m)
        }

    val pitillosDiariosFlow: Flow<String> = context.dataStore.data
        .map { preferences -> preferences[PITILLOS_DIARIOS_KEY] ?: "0" }
    suspend fun savePrecioCajetilla(nuevoPrecio: String){
        context.dataStore.edit { preferences ->
            preferences[PRECIOCAJETILLA_KEY] = nuevoPrecio
        }
    }

    suspend fun saveNumeroPitillos(nuevoNumero: String){
        context.dataStore.edit { preferences ->
            preferences[NUMEROPITILLOS_KEY] = nuevoNumero
        }
    }

    suspend fun saveFecha(timestamp: Long) {
        context.dataStore.edit { preferences ->
            preferences[FECHA_KEY] = timestamp
        }
    }

    suspend fun saveHora(hora: Int, minutos: Int) {
        context.dataStore.edit { preferences ->
            preferences[HORA_KEY] = hora
            preferences[MINUTOS_KEY] = minutos
        }
    }

    suspend fun savePitillosDiarios(cantidad: String) {
        context.dataStore.edit { preferences ->
            preferences[PITILLOS_DIARIOS_KEY] = cantidad
        }
    }
}