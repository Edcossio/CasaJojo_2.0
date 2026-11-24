package cl.dsy1105.casa_jojo.controller;

import cl.dsy1105.casa_jojo.dto.DisponibilidadRequest;
import cl.dsy1105.casa_jojo.dto.MenuRequest;
import cl.dsy1105.casa_jojo.dto.MenuResponse;
import cl.dsy1105.casa_jojo.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping
    public List<MenuResponse> listar() {
        return menuService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuResponse crear(@Valid @RequestBody MenuRequest request) {
        return menuService.crear(request);
    }

    @PutMapping("/{id}")
    public MenuResponse actualizar(@PathVariable Long id, @Valid @RequestBody MenuRequest request) {
        return menuService.actualizar(id, request);
    }

    @PatchMapping("/{id}/disponibilidad")
    public MenuResponse disponibilidad(@PathVariable Long id,
            @Valid @RequestBody DisponibilidadRequest request) {
        return menuService.cambiarDisponibilidad(id, request.disponible());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        menuService.eliminar(id);
    }
}