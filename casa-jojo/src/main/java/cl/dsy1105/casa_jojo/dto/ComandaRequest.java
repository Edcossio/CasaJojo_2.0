package cl.dsy1105.casa_jojo.dto;

import cl.dsy1105.casa_jojo.model.enums.MetodoPago;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;
import java.util.List;

public record ComandaRequest(
        @NotBlank(message = "Falta el token del pedido") @Size(max = 64) String token,

        @NotBlank(message = "Ingresa tu nombre") @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres") String nombreCliente,

        @NotBlank(message = "Ingresa tu teléfono") @Pattern(regexp = "^\\+?[0-9 ]{9,16}$", message = "Formato inválido. Ej: +56 9 1234 5678") String telefonoCliente,

        @NotNull(message = "Selecciona una hora de retiro") LocalTime horaRetiro,

        @NotNull(message = "Elige un método de pago") MetodoPago metodoPago,

        @Size(max = 255, message = "Máximo 255 caracteres") String observaciones,

        @NotEmpty(message = "Tu pedido está vacío") @Size(max = 20, message = "Demasiados ítems en un pedido") List<@Valid ItemComandaRequest> items) {
}
