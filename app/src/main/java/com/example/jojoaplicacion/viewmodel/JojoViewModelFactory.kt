package com.example.jojoaplicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.jojoaplicacion.di.AppContainer

class JojoViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(InicioViewModel::class.java) ->
            InicioViewModel(container.sesion) as T
        modelClass.isAssignableFrom(MenuViewModel::class.java) ->
            MenuViewModel(container.menuRepository, container.tipoMenuRepository) as T
        modelClass.isAssignableFrom(CartViewModel::class.java) ->
            CartViewModel() as T
        modelClass.isAssignableFrom(CheckoutViewModel::class.java) ->
            CheckoutViewModel(
                container.perfilRepository,
                container.pedidoRepository,
                container.divisaRepository
            ) as T
        modelClass.isAssignableFrom(ArmaMenuViewModel::class.java) ->
            ArmaMenuViewModel(container.menuRepository, container.tipoMenuRepository) as T
        modelClass.isAssignableFrom(TicketViewModel::class.java) ->
            TicketViewModel(container.pedidoRepository) as T
        modelClass.isAssignableFrom(OperadorViewModel::class.java) ->
            OperadorViewModel(
                container.pedidoRepository,
                container.menuRepository,
                container.tipoMenuRepository,
                container.sesion
            ) as T

        else -> throw IllegalArgumentException("ViewModel no registrado: ${modelClass.name}")
    }
}