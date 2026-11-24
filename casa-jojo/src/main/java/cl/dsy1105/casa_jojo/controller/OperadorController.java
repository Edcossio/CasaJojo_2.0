package cl.dsy1105.casa_jojo.controller;

import cl.dsy1105.casa_jojo.dto.LoginRequest;
import cl.dsy1105.casa_jojo.dto.LoginResponse;
import cl.dsy1105.casa_jojo.service.OperadorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/operadores")
@RequiredArgsConstructor
public class OperadorController {

    private final OperadorService operadorService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return operadorService.login(request);
    }
}
