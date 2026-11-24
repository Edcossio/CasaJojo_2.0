package cl.dsy1105.casa_jojo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ItemComandaRequest(
        @NotBlank(message = "El ítem necesita un título") @Size(max = 100, message = "Título demasiado largo") String titulo,

        @Size(max = 255, message = "Detalle demasiado largo") String detalle,

        @NotNull @Min(value = 1, message = "La cantidad mínima es 1") @Max(value = 20, message = "La cantidad máxima es 20") Integer cantidad,

        @NotNull @Positive(message = "Precio inválido") Integer precioUnitario,

        @NotEmpty(message = "El ítem no tiene productos") List<@NotNull Long> productoIds,

        /** null = a la carta; distinto de null = combo armado con ese menú. */
        Long menuId) {
}
