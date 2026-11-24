package cl.dsy1105.casa_jojo.controller;

import cl.dsy1105.casa_jojo.dto.AvanzarEstadoRequest;
import cl.dsy1105.casa_jojo.dto.ComandaCocinaResponse;
import cl.dsy1105.casa_jojo.dto.ComandaFiltro;
import cl.dsy1105.casa_jojo.dto.ComandaResponse;
import cl.dsy1105.casa_jojo.service.ComandaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comandas")
@RequiredArgsConstructor
public class ComandaController {

    private final ComandaService comandaService;

    /** Los query params (estado, idComanda, desde, hasta, totalMin, totalMax) se bindean al record. */
    @GetMapping
    public List<ComandaResponse> monitor(ComandaFiltro filtro) {
        return comandaService.monitor(filtro);
    }

    @GetMapping("/cocina")
    public List<ComandaCocinaResponse> cocina() {
        return comandaService.cocina();
    }

    @PatchMapping("/{id}/estado")
    public ComandaResponse avanzar(@PathVariable Long id,
            @Valid @RequestBody AvanzarEstadoRequest request) {
        return comandaService.avanzarEstado(id, request.desde());
    }

    @PatchMapping("/{id}/pago")
    public ComandaResponse pagar(@PathVariable Long id) {
        return comandaService.marcarPagado(id);
    }
}