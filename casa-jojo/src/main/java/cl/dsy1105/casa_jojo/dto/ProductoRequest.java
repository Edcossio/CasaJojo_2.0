package cl.dsy1105.casa_jojo.dto;

import cl.dsy1105.casa_jojo.model.enums.CategoriaProducto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
        @NotBlank(message = "Ingresa el nombre del producto") @Size(min = 2, max = 40, message = "El nombre debe tener entre 2 y 40 caracteres") String nombre,

        @NotNull(message = "Elige una categoría") CategoriaProducto categoria,

        @NotNull(message = "Ingresa el precio") @Positive(message = "El precio debe ser mayor a $0") Integer precio) {
}