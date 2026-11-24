package com.example.jojoaplicacion.model

// Los nombres coinciden con los strings que ya usa la UI ("RECIBIDO", "EN_PREPARACION", etc.).
enum class CategoriaProducto { PROTEINA, AGREGADO, ENSALADA, POSTRE, BEBIDA }
enum class EstadoPedido { RECIBIDO, EN_PREPARACION, LISTO, RETIRADO }
enum class EstadoPago { PENDIENTE, PAGADO }
enum class MetodoPago { EFECTIVO, TRANSFERENCIA }
