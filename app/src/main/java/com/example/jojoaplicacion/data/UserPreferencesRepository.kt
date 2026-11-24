package com.example.jojoaplicacion.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_preferences")
object ModoApp {
    const val CLIENTE = "CLIENTE"
    const val OPERADOR = "OPERADOR"
}
class UserPreferencesRepository(private val context: Context) {

    companion object {
        val TOKEN_KEY = stringPreferencesKey("jwt_token")
        val ROL_KEY = stringPreferencesKey("user_rol")
        val MODO_KEY = stringPreferencesKey("modo_app")
    }

    val modoFlow: Flow<String?> = context.dataStore.data.map { it[MODO_KEY] }

    suspend fun guardarModo(modo: String) {
        context.dataStore.edit { it[MODO_KEY] = modo }
    }

    suspend fun olvidarModo() {
        context.dataStore.edit { it.remove(MODO_KEY) }
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[TOKEN_KEY]
    }

    val rolFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[ROL_KEY]
    }

    suspend fun guardarSesion(token: String, rol: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[ROL_KEY] = rol
        }
    }

    suspend fun cerrarSesion() {
        context.dataStore.edit { prefs ->
            prefs.remove(TOKEN_KEY)
            prefs.remove(ROL_KEY)
        }
    }


}