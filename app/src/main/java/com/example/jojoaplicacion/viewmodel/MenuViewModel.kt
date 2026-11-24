package com.example.jojoaplicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jojoaplicacion.data.repository.MenuRepository
import com.example.jojoaplicacion.data.repository.TipoMenuRepository
import com.example.jojoaplicacion.model.Menu
import com.example.jojoaplicacion.model.Producto
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.delay

sealed interface MenuUiState {
    object Loading : MenuUiState
    data class Success(val productos: List<Producto>, val menus: List<Menu>) : MenuUiState
    data class Error(val message: String) : MenuUiState
}

class MenuViewModel(
    repository: MenuRepository,
    tiposMenu: TipoMenuRepository
) : ViewModel() {

    val uiState: StateFlow<MenuUiState> = combine<List<Producto>, List<Menu>, MenuUiState>(
        repository.observarCatalogo(),
        tiposMenu.observarMenus()
    ) { productos, menus -> MenuUiState.Success(productos, menus) }
        .catch { emit(MenuUiState.Error(it.message ?: "No se pudo cargar el menú")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuUiState.Loading)
}