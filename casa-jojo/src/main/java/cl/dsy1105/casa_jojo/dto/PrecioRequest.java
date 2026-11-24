package cl.dsy1105.casa_jojo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PrecioRequest(
        @NotNull(message = "Ingresa el precio") @Positive(message = "El precio debe ser mayor a $0") Integer precio) {
}
