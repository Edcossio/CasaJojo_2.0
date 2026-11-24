package cl.dsy1105.casa_jojo.service;

import cl.dsy1105.casa_jojo.dto.ComandaCocinaResponse;
import cl.dsy1105.casa_jojo.dto.ComandaFiltro;
import cl.dsy1105.casa_jojo.dto.ComandaRequest;
import cl.dsy1105.casa_jojo.dto.ComandaResponse;
import cl.dsy1105.casa_jojo.dto.ItemComandaRequest;
import cl.dsy1105.casa_jojo.exception.PedidoInvalidoException;
import cl.dsy1105.casa_jojo.exception.RecursoNoEncontradoException;
import cl.dsy1105.casa_jojo.exception.ReglaNegocioException;
import cl.dsy1105.casa_jojo.mapper.ComandaMapper;
import cl.dsy1105.casa_jojo.model.Comanda;
import cl.dsy1105.casa_jojo.model.ComandaItem;
import cl.dsy1105.casa_jojo.model.Menu;
import cl.dsy1105.casa_jojo.model.Producto;
import cl.dsy1105.casa_jojo.model.enums.CategoriaProducto;
import cl.dsy1105.casa_jojo.model.enums.EstadoPago;
import cl.dsy1105.casa_jojo.model.enums.EstadoPedido;
import cl.dsy1105.casa_jojo.repository.ComandaRepository;
import cl.dsy1105.casa_jojo.repository.MenuRepository;
import cl.dsy1105.casa_jojo.repository.ProductoRepository;
import cl.dsy1105.casa_jojo.validator.ArmadoValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ComandaService {

    private static final ZoneId ZONA = ZoneId.of("America/Santiago");
    private static final Pattern TELEFONO_CL = Pattern.compile("^(\\+?56)?9\\d{8}$");

    private final ComandaRepository comandaRepository;
    private final ProductoRepository productoRepository;
    private final MenuRepository menuRepository;
    private final ComandaMapper mapper;

    // ======================= Lectura =======================

    /** Acceso del cliente: por token, no por ID. */
    public ComandaResponse obtenerPorToken(String token) {
        Comanda comanda = comandaRepository.findByToken(token)
                .orElseThrow(() -> new RecursoNoEncontradoException("El pedido no existe"));
        return mapper.toResponse(comanda);
    }

    /** Monitor del operador (RF-09). */
    public List<ComandaResponse> monitor(ComandaFiltro f) {
        return comandaRepository.buscarMonitor(
                f.estado(), f.idComanda(), aFecha(f.desde()), aFecha(f.hasta()),
                f.totalMin(), f.totalMax())
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Modo Cocina (RF-10): solo pedidos por preparar o en preparación, sin datos
     * financieros.
     */
    public List<ComandaCocinaResponse> cocina() {
        return comandaRepository
                .findByEstadoPedidoInOrderByHoraRetiroAscIdComandaAsc(
                        List.of(EstadoPedido.RECIBIDO, EstadoPedido.EN_PREPARACION))
                .stream()
                .map(mapper::toCocinaResponse)
                .toList();
    }

    // ======================= Crear =======================

    @Transactional
    public ComandaResponse crear(ComandaRequest r) {
        // Idempotencia: mismo token = mismo pedido (doble toque, reintento).
        Optional<Comanda> existente = comandaRepository.findByToken(r.token());
        if (existente.isPresent()) {
            return mapper.toResponse(existente.get());
        }

        String telefono = r.telefonoCliente().trim();
        if (!TELEFONO_CL.matcher(telefono.replaceAll("\\s", "")).matches()) {
            throw new PedidoInvalidoException("Formato de teléfono inválido. Ej: +56 9 1234 5678");
        }

        List<ComandaItem> items = r.items().stream().map(this::construirItem).toList();
        int total = items.stream().mapToInt(ComandaItem::getSubtotal).sum();

        Comanda comanda = Comanda.builder()
                .token(r.token())
                .nombreCliente(r.nombreCliente().trim())
                .telefonoCliente(telefono)
                .horaRetiro(r.horaRetiro())
                .metodoPago(r.metodoPago())
                .observaciones(limpiar(r.observaciones()))
                .total(total)
                .build();
        items.forEach(comanda::agregarItem);

        return mapper.toResponse(comandaRepository.save(comanda));
    }

    /**
     * Defensa en profundidad: stock, precios y composición pueden cambiar mientras
     * el cliente arma el pedido.
     */
    private ComandaItem construirItem(ItemComandaRequest ir) {
        List<Producto> reales = resolverProductos(ir.productoIds());

        reales.stream()
                .filter(p -> !p.isDisponible())
                .findFirst()
                .ifPresent(p -> {
                    throw new PedidoInvalidoException(p.getNombre() + " se agotó. Revisa tu pedido.");
                });

        Menu menu = null;
        int esperado;
        if (ir.menuId() == null) {
            // A la carta: cada producto a su precio individual.
            esperado = reales.stream().mapToInt(Producto::getPrecio).sum();
        } else {
            menu = menuRepository.findById(ir.menuId())
                    .orElseThrow(() -> new PedidoInvalidoException(
                            "El menú de " + ir.titulo() + " ya no existe. Vuelve a armarlo."));
            validarCombo(ir, menu, reales);
            esperado = menu.getPrecio();
        }

        if (esperado != ir.precioUnitario()) {
            throw new PedidoInvalidoException("El precio de " + ir.titulo() + " cambió. Vuelve a agregarlo.");
        }

        return ComandaItem.builder()
                .titulo(ir.titulo().trim())
                .detalle(limpiar(ir.detalle()))
                .cantidad(ir.cantidad())
                .precioUnitario(esperado)
                .productoIds(new ArrayList<>(ir.productoIds()))
                .menu(menu)
                .build();
    }

    private void validarCombo(ItemComandaRequest ir, Menu menu, List<Producto> reales) {
        List<Producto> proteinas = reales.stream()
                .filter(p -> p.getCategoria() == CategoriaProducto.PROTEINA)
                .toList();

        boolean pertenece = proteinas.size() == 1
                && proteinas.get(0).getMenu() != null
                && proteinas.get(0).getMenu().getIdMenu().equals(menu.getIdMenu());
        if (!pertenece) {
            throw new PedidoInvalidoException(
                    ir.titulo() + " ya no pertenece a " + menu.getNombre() + ". Vuelve a armarlo.");
        }
        if (!menu.isDisponible()) {
            throw new PedidoInvalidoException(menu.getNombre() + " se agotó. Revisa tu pedido.");
        }
        boolean valida = ArmadoValidator.esComposicionValida(
                menu,
                proteinas.size(),
                contar(reales, CategoriaProducto.AGREGADO),
                contar(reales, CategoriaProducto.ENSALADA),
                contar(reales, CategoriaProducto.POSTRE),
                contar(reales, CategoriaProducto.BEBIDA));
        if (!valida) {
            throw new PedidoInvalidoException("La combinación de " + ir.titulo() + " no es válida");
        }
    }

    /**
     * Conserva repetidos (el mismo id dos veces cuenta doble), igual que la versión
     * Room.
     */
    private List<Producto> resolverProductos(List<Long> ids) {
        Map<Long, Producto> porId = productoRepository.findAllById(new HashSet<>(ids)).stream()
                .collect(Collectors.toMap(Producto::getIdProducto, Function.identity()));
        return ids.stream()
                .map(id -> {
                    Producto p = porId.get(id);
                    if (p == null) {
                        throw new PedidoInvalidoException("Un producto ya no existe");
                    }
                    return p;
                })
                .toList();
    }

    private long contar(List<Producto> productos, CategoriaProducto categoria) {
        return productos.stream().filter(p -> p.getCategoria() == categoria).count();
    }

    // ======================= Operador =======================

    /**
     * RECIBIDO -> EN_PREPARACION -> LISTO. "desde" evita que un doble toque se
     * salte un estado.
     */
    @Transactional
    public ComandaResponse avanzarEstado(Long id, EstadoPedido desde) {
        Comanda comanda = comandaRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El pedido #" + id + " no existe"));

        if (comanda.getEstadoPedido() != desde) {
            throw new ReglaNegocioException("El pedido #" + id + " ya cambió de estado. Revisa la lista.");
        }
        EstadoPedido siguiente = switch (desde) {
            case RECIBIDO -> EstadoPedido.EN_PREPARACION;
            case EN_PREPARACION -> EstadoPedido.LISTO;
            case LISTO -> EstadoPedido.RETIRADO;
            case RETIRADO -> throw new ReglaNegocioException("El pedido #" + id + " ya fue retirado");
        };
        comanda.setEstadoPedido(siguiente);
        return mapper.toResponse(comandaRepository.saveAndFlush(comanda));
    }

    /**
     * RF-13: la doble verificación es del front (modal); acá solo se consolida. Es
     * idempotente.
     */
    @Transactional
    public ComandaResponse marcarPagado(Long id) {
        Comanda comanda = comandaRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El pedido #" + id + " no existe"));
        if (comanda.getEstadoPago() != EstadoPago.PAGADO) {
            comanda.setEstadoPago(EstadoPago.PAGADO);
            comanda = comandaRepository.saveAndFlush(comanda);
        }
        return mapper.toResponse(comanda);
    }

    // ======================= Cliente (RF-12) =======================

    @Transactional
    public ComandaResponse editarObservaciones(String token, String observaciones) {
        Comanda comanda = comandaRepository.findByTokenForUpdate(token)
                .orElseThrow(() -> new RecursoNoEncontradoException("El pedido no existe"));
        if (!comanda.isModificable()) {
            throw new ReglaNegocioException("Tu pedido ya está en preparación y no se puede modificar");
        }
        comanda.setObservaciones(limpiar(observaciones));
        return mapper.toResponse(comandaRepository.saveAndFlush(comanda));
    }

    @Transactional
    public void cancelar(String token) {
        Comanda comanda = comandaRepository.findByTokenForUpdate(token)
                .orElseThrow(() -> new RecursoNoEncontradoException("El pedido no existe"));
        if (!comanda.isModificable()) {
            throw new ReglaNegocioException("Tu pedido ya está en preparación y no se puede cancelar");
        }
        comandaRepository.delete(comanda); // cascade borra items y productoIds
    }

    // ======================= Utilidades =======================

    private LocalDateTime aFecha(Long millis) {
        return millis == null ? null : LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZONA);
    }

    private String limpiar(String texto) {
        if (texto == null)
            return null;
        String t = texto.trim();
        return t.isEmpty() ? null : t;
    }
}
