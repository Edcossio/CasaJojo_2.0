package cl.dsy1105.casa_jojo.mapper;

import cl.dsy1105.casa_jojo.dto.ComandaResponse;
import cl.dsy1105.casa_jojo.dto.ItemComandaResponse;
import cl.dsy1105.casa_jojo.model.Comanda;
import cl.dsy1105.casa_jojo.model.ComandaItem;
import org.springframework.stereotype.Component;
import cl.dsy1105.casa_jojo.dto.ComandaCocinaResponse;
import cl.dsy1105.casa_jojo.dto.ItemCocinaResponse;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class ComandaMapper {

    private static final ZoneId ZONA = ZoneId.of("America/Santiago");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    public ComandaResponse toResponse(Comanda c) {
        List<ItemComandaResponse> items = c.getItems().stream().map(this::toItemResponse).toList();
        return new ComandaResponse(
                c.getIdComanda(),
                c.getNombreCliente(),
                c.getTelefonoCliente(),
                c.getHoraRetiro().format(HORA),
                c.getMetodoPago(),
                c.getEstadoPedido(),
                c.getEstadoPago(),
                c.getTotal(),
                c.getObservaciones(),
                aMillis(c.getFechaCreacion()),
                aMillis(c.getFechaActualizacion()),
                c.isModificable(),
                items);
    }

    public ComandaCocinaResponse toCocinaResponse(Comanda c) {
        List<ItemCocinaResponse> items = c.getItems().stream()
                .map(i -> new ItemCocinaResponse(i.getTitulo(), i.getDetalle(), i.getCantidad()))
                .toList();
        return new ComandaCocinaResponse(
                c.getIdComanda(),
                c.getNombreCliente(),
                c.getHoraRetiro().format(HORA),
                c.getEstadoPedido(),
                c.getObservaciones(),
                items);
    }

    public ItemComandaResponse toItemResponse(ComandaItem i) {
        return new ItemComandaResponse(
                i.getTitulo(),
                i.getDetalle(),
                i.getCantidad(),
                i.getPrecioUnitario(),
                List.copyOf(i.getProductoIds()),
                i.getMenu() != null ? i.getMenu().getIdMenu() : null);
    }

    private long aMillis(LocalDateTime fecha) {
        return fecha.atZone(ZONA).toInstant().toEpochMilli();
    }
}
