package cl.dsy1105.casa_jojo.mapper;

import cl.dsy1105.casa_jojo.dto.ProductoRequest;
import cl.dsy1105.casa_jojo.dto.ProductoResponse;
import cl.dsy1105.casa_jojo.model.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    public ProductoResponse toResponse(Producto p) {
        return new ProductoResponse(
                p.getIdProducto(),
                p.getNombre(),
                p.getCategoria(),
                p.getPrecio(),
                p.isDisponible(),
                p.getMenu() != null ? p.getMenu().getIdMenu() : null);
    }

    public Producto toEntity(ProductoRequest r) {
        return Producto.builder()
                .nombre(r.nombre().trim())
                .categoria(r.categoria())
                .precio(r.precio())
                .build();
    }
}
