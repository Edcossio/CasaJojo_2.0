package cl.dsy1105.casa_jojo.service;

import cl.dsy1105.casa_jojo.dto.MenuRequest;
import cl.dsy1105.casa_jojo.dto.MenuResponse;
import cl.dsy1105.casa_jojo.exception.RecursoNoEncontradoException;
import cl.dsy1105.casa_jojo.exception.ReglaNegocioException;
import cl.dsy1105.casa_jojo.exception.SolicitudInvalidaException;
import cl.dsy1105.casa_jojo.mapper.MenuMapper;
import cl.dsy1105.casa_jojo.model.Menu;
import cl.dsy1105.casa_jojo.repository.ComandaItemRepository;
import cl.dsy1105.casa_jojo.repository.MenuRepository;
import cl.dsy1105.casa_jojo.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenuService {

    private final MenuRepository menuRepository;
    private final ProductoRepository productoRepository;
    private final ComandaItemRepository comandaItemRepository;
    private final MenuMapper mapper;

    public List<MenuResponse> listar() {
        return menuRepository.findAllByOrderByPrecioAscIdMenuAsc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public MenuResponse crear(MenuRequest request) {
        validarAgregados(request);
        return mapper.toResponse(menuRepository.save(mapper.toEntity(request)));
    }

    @Transactional
    public MenuResponse actualizar(Long idMenu, MenuRequest request) {
        validarAgregados(request);
        Menu menu = obtener(idMenu);
        mapper.aplicar(request, menu);
        return mapper.toResponse(menu);
    }

    @Transactional
    public MenuResponse cambiarDisponibilidad(Long idMenu, boolean disponible) {
        Menu menu = obtener(idMenu);
        menu.setDisponible(disponible);
        return mapper.toResponse(menu);
    }

    /**
     * Sus platos quedan "solo a la carta". Si ya tiene pedidos, se bloquea (FK real
     * en MySQL).
     */
    @Transactional
    public void eliminar(Long idMenu) {
        Menu menu = obtener(idMenu);
        if (comandaItemRepository.existsByMenuIdMenu(idMenu)) {
            throw new ReglaNegocioException(
                    "Este menú tiene pedidos asociados y no se puede eliminar. Márcalo como agotado.");
        }
        productoRepository.desvincularMenu(idMenu);
        menuRepository.delete(menu);
    }

    private Menu obtener(Long id) {
        return menuRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El menú no existe"));
    }

    private void validarAgregados(MenuRequest r) {
        if (r.minAgregados() > r.maxAgregados()) {
            throw new SolicitudInvalidaException("El mínimo no puede superar el máximo");
        }
    }
}
