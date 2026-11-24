package cl.dsy1105.casa_jojo.dto;

import java.util.List;

public record ItemComandaResponse(
        String titulo,
        String detalle,
        int cantidad,
        int precioUnitario,
        List<Long> productoIds,
        Long menuId) {
}
