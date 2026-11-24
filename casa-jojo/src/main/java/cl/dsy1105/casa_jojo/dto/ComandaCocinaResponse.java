package cl.dsy1105.casa_jojo.dto;

import cl.dsy1105.casa_jojo.model.enums.EstadoPedido;

import java.util.List;

/** RF-10: sin datos financieros ni de contacto. */
public record ComandaCocinaResponse(
        Long idComanda,
        String nombreCliente,
        String horaRetiro,
        EstadoPedido estadoPedido,
        String indicaciones,
        List<ItemCocinaResponse> items) {
}
