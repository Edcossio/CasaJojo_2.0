package cl.dsy1105.casa_jojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Ingresa tu usuario") @Size(max = 50) String username,
        @NotBlank(message = "Ingresa tu clave") @Size(max = 100) String password) {
}
