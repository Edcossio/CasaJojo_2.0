package cl.dsy1105.casa_jojo.dto;

import jakarta.validation.constraints.Size;

public record EditarObservacionesRequest(
        @Size(max = 255, message = "Máximo 255 caracteres") String observaciones) {
}
