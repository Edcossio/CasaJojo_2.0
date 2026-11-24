package cl.dsy1105.casa_jojo.dto;

import cl.dsy1105.casa_jojo.model.enums.EstadoPedido;

/**
 * Filtros del monitor del operador. Fechas en epoch millis ("hasta" exclusivo),
 * igual que FiltroComandas en la app.
 */
public record ComandaFiltro(
        EstadoPedido estado,
        Long idComanda,
        Long desde,
        Long hasta,
        Integer totalMin,
        Integer totalMax) {
}
