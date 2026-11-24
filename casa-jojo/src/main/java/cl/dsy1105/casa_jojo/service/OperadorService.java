package cl.dsy1105.casa_jojo.service;

import cl.dsy1105.casa_jojo.dto.LoginRequest;
import cl.dsy1105.casa_jojo.dto.LoginResponse;
import cl.dsy1105.casa_jojo.dto.OperadorResponse;
import cl.dsy1105.casa_jojo.exception.CredencialesInvalidasException;
import cl.dsy1105.casa_jojo.model.Operador;
import cl.dsy1105.casa_jojo.repository.OperadorRepository;
import cl.dsy1105.casa_jojo.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OperadorService {

    private final OperadorRepository operadorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /** Hash de relleno: si el usuario no existe igual se corre BCrypt, para no delatar usuarios por tiempo. */
    private final String hashFalso;

    public OperadorService(OperadorRepository operadorRepository,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil) {
        this.operadorRepository = operadorRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.hashFalso = passwordEncoder.encode("relleno-para-igualar-tiempos");
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Operador operador = operadorRepository.findByUsername(request.username().trim()).orElse(null);

        if (operador == null) {
            passwordEncoder.matches(request.password(), hashFalso);
            throw new CredencialesInvalidasException();
        }
        if (!operador.isActivo() || !passwordEncoder.matches(request.password(), operador.getPasswordHash())) {
            throw new CredencialesInvalidasException();
        }

        String token = jwtUtil.generarToken(operador.getUsername(), operador.getRol());
        return new LoginResponse(token, new OperadorResponse(
                operador.getIdOperador(), operador.getUsername(), operador.getRol(), operador.isActivo()));
    }
}
