package cl.dsy1105.casa_jojo.dto;

import cl.dsy1105.casa_jojo.model.enums.EstadoPedido;
import jakarta.validation.constraints.NotNull;

/**
 * "desde" = estado que el operador cree que tiene la comanda; evita saltos por
 * doble toque.
 */
public record AvanzarEstadoRequest(
        @NotNull(message = "Indica el estado actual") EstadoPedido desde) {
}
