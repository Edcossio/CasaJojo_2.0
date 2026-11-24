package cl.dsy1105.casa_jojo.mapper;

import cl.dsy1105.casa_jojo.dto.MenuRequest;
import cl.dsy1105.casa_jojo.dto.MenuResponse;
import cl.dsy1105.casa_jojo.model.Menu;
import org.springframework.stereotype.Component;

@Component
public class MenuMapper {

    public MenuResponse toResponse(Menu m) {
        return new MenuResponse(
                m.getIdMenu(), m.getNombre(), m.getPrecio(), m.isDisponible(),
                m.getMinAgregados(), m.getMaxAgregados(),
                m.isIncluyeEnsalada(), m.isIncluyePostre(), m.isIncluyeBebida());
    }

    public Menu toEntity(MenuRequest r) {
        Menu menu = new Menu();
        aplicar(r, menu);
        menu.setDisponible(true);
        return menu;
    }

    /** Copia los datos editables del request sobre una entidad (crear y editar). */
    public void aplicar(MenuRequest r, Menu m) {
        m.setNombre(r.nombre().trim());
        m.setPrecio(r.precio());
        m.setMinAgregados(r.minAgregados());
        m.setMaxAgregados(r.maxAgregados());
        m.setIncluyeEnsalada(r.incluyeEnsalada());
        m.setIncluyePostre(r.incluyePostre());
        m.setIncluyeBebida(r.incluyeBebida());
    }
}
