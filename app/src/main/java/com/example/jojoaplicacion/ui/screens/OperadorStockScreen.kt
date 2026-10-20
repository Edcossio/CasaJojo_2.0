package com.example.jojoaplicacion.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.jojoaplicacion.domain.validation.ProductoValidator
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.Menu
import com.example.jojoaplicacion.ui.components.BotonPrincipal
import com.example.jojoaplicacion.ui.components.BotonSecundario
import com.example.jojoaplicacion.ui.components.CampoFormulario
import com.example.jojoaplicacion.ui.components.DialogoMenu
import com.example.jojoaplicacion.ui.components.EncabezadoPantalla
import com.example.jojoaplicacion.ui.components.JojoPaleta
import com.example.jojoaplicacion.ui.components.NavegacionOperador
import com.example.jojoaplicacion.ui.components.TarjetaMenuOperador
import com.example.jojoaplicacion.ui.components.TarjetaStockOperador
import com.example.jojoaplicacion.ui.components.coloresCampoJojo
import com.example.jojoaplicacion.viewmodel.OperadorViewModel

private fun etiquetaCategoria(c: CategoriaProducto): String = when (c) {
    CategoriaProducto.PROTEINA -> "Plato principal"
    CategoriaProducto.AGREGADO -> "Agregado"
    CategoriaProducto.ENSALADA -> "Ensalada"
    CategoriaProducto.POSTRE -> "Postre"
    CategoriaProducto.BEBIDA -> "Bebida"
}

@Composable
fun OperadorStockScreen(
    viewModel: OperadorViewModel,
    onIrAPedidos: () -> Unit,
    onIrACocina: () -> Unit
) {
    val catalogo by viewModel.catalogo.collectAsState()
    val menus by viewModel.menus.collectAsState()
    var mostrarDialogoCrear by remember { mutableStateOf(false) }
    var mostrarDialogoMenu by remember { mutableStateOf(false) }
    var menuAEditar by remember { mutableStateOf<Menu?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }

    // El resultado de cada acción se muestra como banner inline (wireframe "Cambio aplicado").
    LaunchedEffect(Unit) { viewModel.mensajes.collect { aviso = it } }

    val grupos = listOf(
        CategoriaProducto.PROTEINA to "Platos principales",
        CategoriaProducto.AGREGADO to "Agregados",
        CategoriaProducto.ENSALADA to "Ensaladas",
        CategoriaProducto.POSTRE to "Postres",
        CategoriaProducto.BEBIDA to "Bebidas"
    )

    Scaffold(
        containerColor = JojoPaleta.Fondo,
        bottomBar = {
            NavegacionOperador(
                seleccionado = 1,
                onPedidos = onIrAPedidos,
                onStock = {},
                onCocina = onIrACocina
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                EncabezadoPantalla(
                    titulo = "Inventario y disponibilidad",
                    subtitulo = if (aviso != null) "Cambio aplicado" else "Un producto agotado no se puede pedir"
                )
            }
            aviso?.let { texto ->
                item(key = "aviso") {
                    Surface(
                        color = JojoPaleta.InfoFondo,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            texto,
                            color = JojoPaleta.Info,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            item(key = "nuevo") {
                var abierto by remember { mutableStateOf(false) }
                Box(Modifier.fillMaxWidth()) {
                    BotonSecundario(texto = "+ Crear nuevo", onClick = { abierto = true })
                    DropdownMenu(
                        expanded = abierto,
                        onDismissRequest = { abierto = false },
                        containerColor = JojoPaleta.Tarjeta
                    ) {
                        DropdownMenuItem(
                            text = { Text("Producto / plato", color = JojoPaleta.TextoPrincipal) },
                            onClick = {
                                abierto = false
                                mostrarDialogoCrear = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Menú (combo)", color = JojoPaleta.TextoPrincipal) },
                            onClick = {
                                abierto = false
                                menuAEditar = null
                                mostrarDialogoMenu = true
                            }
                        )
                    }
                }
            }

            // ---------- Menús ----------
            item(key = "titulo-menus") {
                Text(
                    "Menús",
                    color = JojoPaleta.TextoPrincipal,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    "Precio y composición del combo. Cada plato principal se asocia a uno.",
                    color = JojoPaleta.TextoSecundario,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (menus.isEmpty()) {
                item(key = "menus-vacio") {
                    Text(
                        "Aún no hay menús. Crea uno y asígnale platos principales.",
                        color = JojoPaleta.TextoSecundario,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            items(menus, key = { "menu-${it.idMenu}" }) { m ->
                TarjetaMenuOperador(
                    menu = m,
                    platos = catalogo.filter { it.menuId == m.idMenu },
                    onCambiarDisponible = { d -> viewModel.cambiarDisponibilidadMenu(m, d) },
                    onEditar = {
                        menuAEditar = m
                        mostrarDialogoMenu = true
                    },
                    onEliminar = { viewModel.eliminarMenu(m) }
                )
            }

            // ---------- Productos por categoría ----------
            grupos.forEach { (categoria, titulo) ->
                val productos = catalogo.filter { it.categoria == categoria }
                if (productos.isNotEmpty()) {
                    item(key = "titulo-$titulo") {
                        Text(
                            titulo,
                            color = JojoPaleta.TextoPrincipal,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    items(productos, key = { it.idProducto }) { p ->
                        TarjetaStockOperador(
                            producto = p,
                            onCambiarDisponible = { disponible -> viewModel.cambiarDisponibilidad(p, disponible) },
                            onEditarPrecio = { nuevoPrecio -> viewModel.actualizarPrecio(p, nuevoPrecio) },
                            menus = menus,
                            onAsignarMenu = if (categoria == CategoriaProducto.PROTEINA) {
                                { idMenu -> viewModel.asignarMenu(p, idMenu) }
                            } else null
                        )
                    }
                }
            }
            item(key = "fin") { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (mostrarDialogoCrear) {
        DialogoCrearProducto(
            onDismiss = { mostrarDialogoCrear = false },
            onGuardar = { nombre, categoria, precio ->
                viewModel.agregarNuevoProducto(nombre, categoria, precio)
                mostrarDialogoCrear = false
            }
        )
    }

    if (mostrarDialogoMenu) {
        DialogoMenu(
            inicial = menuAEditar,
            onDismiss = { mostrarDialogoMenu = false },
            onGuardar = { menu ->
                viewModel.guardarMenu(menu)
                mostrarDialogoMenu = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoCrearProducto(
    onDismiss: () -> Unit,
    onGuardar: (String, CategoriaProducto, Int) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var precioText by remember { mutableStateOf("3000") } // Precio individual sugerido para un plato principal
    var categoria by remember { mutableStateOf(CategoriaProducto.PROTEINA) }
    var menuAbierto by remember { mutableStateOf(false) }
    var intento by remember { mutableStateOf(false) }

    val valido = ProductoValidator.validarNombre(nombre) == null &&
            ProductoValidator.validarPrecio(precioText) == null
    val errorNombre = if (intento) ProductoValidator.validarNombre(nombre) else null
    val errorPrecio = if (intento) ProductoValidator.validarPrecio(precioText) else null

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = JojoPaleta.Tarjeta) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Nuevo producto / plato", color = JojoPaleta.TextoPrincipal, style = MaterialTheme.typography.titleLarge)

                CampoFormulario(
                    valor = nombre,
                    onCambio = { nombre = it.take(ProductoValidator.MAX_NOMBRE) },
                    etiqueta = "Nombre del ítem",
                    iconoInicial = Icons.Default.Edit,
                    error = errorNombre
                )

                ExposedDropdownMenuBox(expanded = menuAbierto, onExpandedChange = { menuAbierto = !menuAbierto }) {
                    OutlinedTextField(
                        value = etiquetaCategoria(categoria),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoría") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuAbierto) },
                        colors = coloresCampoJojo(),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = menuAbierto,
                        onDismissRequest = { menuAbierto = false },
                        containerColor = JojoPaleta.Tarjeta
                    ) {
                        CategoriaProducto.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(etiquetaCategoria(cat), color = JojoPaleta.TextoPrincipal) },
                                onClick = {
                                    categoria = cat
                                    menuAbierto = false
                                    // Sugerir precio individual según categoría
                                    precioText = when (cat) {
                                        CategoriaProducto.PROTEINA -> "3000"
                                        CategoriaProducto.AGREGADO, CategoriaProducto.ENSALADA -> "1500"
                                        CategoriaProducto.POSTRE, CategoriaProducto.BEBIDA -> "1000"
                                    }
                                }
                            )
                        }
                    }
                }

                CampoFormulario(
                    valor = precioText,
                    onCambio = { precioText = it.filter(Char::isDigit).take(7) },
                    etiqueta = "Precio individual ($)",
                    iconoInicial = Icons.Default.ShoppingCart,
                    error = errorPrecio,
                    teclado = KeyboardType.Number
                )

                if (categoria == CategoriaProducto.PROTEINA) {
                    Text(
                        "Después de crearlo, asígnale un menú desde su tarjeta.",
                        color = JojoPaleta.TextoSecundario,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                BotonPrincipal(
                    texto = "Crear",
                    onClick = {
                        intento = true
                        if (valido) {
                            onGuardar(nombre.trim(), categoria, precioText.toIntOrNull() ?: 0)
                        }
                    }
                )
                BotonSecundario(texto = "Cancelar", onClick = onDismiss)
            }
        }
    }
}