package com.example.jojoaplicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jojoaplicacion.data.ModoApp
import com.example.jojoaplicacion.data.repository.SesionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class DestinoInicial { WELCOME, CLIENTE, OPERADOR_PEDIDOS, OPERADOR_LOGIN }

class InicioViewModel(private val sesion: SesionRepository) : ViewModel() {

    private val _destino = MutableStateFlow<DestinoInicial?>(null)
    val destino: StateFlow<DestinoInicial?> = _destino.asStateFlow()

    init {
        viewModelScope.launch {
            sesion.restaurar() // idempotente: así no hay carrera con JojoApplication
            // Instalaciones previas: token válido pero sin modo guardado => operador.
            val modo = sesion.modo() ?: if (sesion.activa.value) ModoApp.OPERADOR else null
            _destino.value = when (modo) {
                ModoApp.CLIENTE -> DestinoInicial.CLIENTE
                ModoApp.OPERADOR ->
                    if (sesion.activa.value) DestinoInicial.OPERADOR_PEDIDOS else DestinoInicial.OPERADOR_LOGIN
                else -> DestinoInicial.WELCOME
            }
        }
    }

    fun elegirCliente() { viewModelScope.launch { sesion.elegirCliente() } }
    fun olvidarModo() { viewModelScope.launch { sesion.olvidarModo() } }
}