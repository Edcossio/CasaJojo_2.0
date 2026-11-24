package cl.dsy1105.casa_jojo.controller;

import cl.dsy1105.casa_jojo.dto.AsignarMenuRequest;
import cl.dsy1105.casa_jojo.dto.DisponibilidadRequest;
import cl.dsy1105.casa_jojo.dto.PrecioRequest;
import cl.dsy1105.casa_jojo.dto.ProductoRequest;
import cl.dsy1105.casa_jojo.dto.ProductoResponse;
import cl.dsy1105.casa_jojo.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    public List<ProductoResponse> listar() {
        return productoService.listarCatalogo();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest request) {
        return productoService.crear(request);
    }

    @PatchMapping("/{id}/disponibilidad")
    public ProductoResponse disponibilidad(@PathVariable Long id,
            @Valid @RequestBody DisponibilidadRequest request) {
        return productoService.cambiarDisponibilidad(id, request.disponible());
    }

    @PatchMapping("/{id}/precio")
    public ProductoResponse precio(@PathVariable Long id, @Valid @RequestBody PrecioRequest request) {
        return productoService.cambiarPrecio(id, request.precio());
    }

    @PatchMapping("/{id}/menu")
    public ProductoResponse asignarMenu(@PathVariable Long id, @RequestBody AsignarMenuRequest request) {
        return productoService.asignarMenu(id, request.menuId());
    }
}