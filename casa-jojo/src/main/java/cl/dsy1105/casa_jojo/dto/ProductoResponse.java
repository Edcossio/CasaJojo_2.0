package cl.dsy1105.casa_jojo.dto;

import cl.dsy1105.casa_jojo.model.enums.CategoriaProducto;

public record ProductoResponse(
        Long idProducto,
        String nombre,
        CategoriaProducto categoria,
        Integer precio,
        boolean disponible,
        Long menuId
) {}
