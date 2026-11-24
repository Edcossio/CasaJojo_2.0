package cl.dsy1105.casa_jojo.service;

import cl.dsy1105.casa_jojo.dto.ProductoRequest;
import cl.dsy1105.casa_jojo.dto.ProductoResponse;
import cl.dsy1105.casa_jojo.exception.RecursoNoEncontradoException;
import cl.dsy1105.casa_jojo.exception.ReglaNegocioException;
import cl.dsy1105.casa_jojo.mapper.ProductoMapper;
import cl.dsy1105.casa_jojo.model.Menu;
import cl.dsy1105.casa_jojo.model.Producto;
import cl.dsy1105.casa_jojo.model.enums.CategoriaProducto;
import cl.dsy1105.casa_jojo.repository.MenuRepository;
import cl.dsy1105.casa_jojo.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final MenuRepository menuRepository;
    private final ProductoMapper mapper;

    /** Catálogo completo: el agotado se muestra deshabilitado en la app (RF-08). */
    public List<ProductoResponse> listarCatalogo() {
        return productoRepository.findAllByOrderByIdProductoAsc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        return mapper.toResponse(productoRepository.save(mapper.toEntity(request)));
    }

    @Transactional
    public ProductoResponse cambiarDisponibilidad(Long idProducto, boolean disponible) {
        Producto producto = obtener(idProducto);
        producto.setDisponible(disponible);
        return mapper.toResponse(producto);
    }

    @Transactional
    public ProductoResponse cambiarPrecio(Long idProducto, int nuevoPrecio) {
        Producto producto = obtener(idProducto);
        producto.setPrecio(nuevoPrecio);
        return mapper.toResponse(producto);
    }

    /**
     * menuId null = dejar el plato "solo a la carta". Solo las proteínas se asocian
     * a un menú.
     */
    @Transactional
    public ProductoResponse asignarMenu(Long idProducto, Long idMenu) {
        Producto producto = obtener(idProducto);
        if (producto.getCategoria() != CategoriaProducto.PROTEINA) {
            throw new ReglaNegocioException("Solo los platos principales se asocian a un menú");
        }
        Menu menu = null;
        if (idMenu != null) {
            menu = menuRepository.findById(idMenu)
                    .orElseThrow(() -> new RecursoNoEncontradoException("El menú no existe"));
        }
        producto.setMenu(menu);
        return mapper.toResponse(producto);
    }

    private Producto obtener(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El producto no existe"));
    }
}
