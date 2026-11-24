package cl.dsy1105.casa_jojo.controller;

import cl.dsy1105.casa_jojo.dto.ComandaRequest;
import cl.dsy1105.casa_jojo.dto.ComandaResponse;
import cl.dsy1105.casa_jojo.dto.EditarObservacionesRequest;
import cl.dsy1105.casa_jojo.service.ComandaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final ComandaService comandaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ComandaResponse crear(@Valid @RequestBody ComandaRequest request) {
        return comandaService.crear(request);
    }

    @GetMapping("/{token}")
    public ComandaResponse obtener(@PathVariable String token) {
        return comandaService.obtenerPorToken(token);
    }

    @PatchMapping("/{token}")
    public ComandaResponse editarObservaciones(@PathVariable String token,
            @Valid @RequestBody EditarObservacionesRequest request) {
        return comandaService.editarObservaciones(token, request.observaciones());
    }

    @DeleteMapping("/{token}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable String token) {
        comandaService.cancelar(token);
    }
}