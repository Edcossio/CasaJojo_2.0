package cl.dsy1105.casa_jojo.dto;

import cl.dsy1105.casa_jojo.model.enums.EstadoPago;
import cl.dsy1105.casa_jojo.model.enums.EstadoPedido;
import cl.dsy1105.casa_jojo.model.enums.MetodoPago;

import java.util.List;

public record ComandaResponse(
        Long idComanda,
        String nombreCliente,
        String telefonoCliente,
        String horaRetiro,
        MetodoPago metodoPago,
        EstadoPedido estadoPedido,
        EstadoPago estadoPago,
        int total,
        String observaciones,
        long creadaEn,
        long actualizadaEn,
        boolean modificable,
        List<ItemComandaResponse> items) {
}