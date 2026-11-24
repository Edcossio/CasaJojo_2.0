package cl.dsy1105.casa_jojo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MenuRequest(
        @NotBlank(message = "Ingresa el nombre del menú") @Size(min = 2, max = 40, message = "El nombre debe tener entre 2 y 40 caracteres") String nombre,

        @NotNull(message = "Ingresa el precio del menú") @Positive(message = "El precio debe ser mayor a $0") Integer precio,

        @NotNull @Min(value = 0, message = "El mínimo no puede ser negativo") Integer minAgregados,

        @NotNull @Min(value = 1, message = "Debe permitir al menos 1 agregado") @Max(value = 4, message = "Máximo 4 agregados") Integer maxAgregados,

        boolean incluyeEnsalada,
        boolean incluyePostre,
        boolean incluyeBebida) {
}
