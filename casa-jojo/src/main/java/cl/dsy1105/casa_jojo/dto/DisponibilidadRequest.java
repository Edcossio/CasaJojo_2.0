package cl.dsy1105.casa_jojo.dto;

import jakarta.validation.constraints.NotNull;

public record DisponibilidadRequest(
        @NotNull(message = "Indica si está disponible") Boolean disponible) {
}
