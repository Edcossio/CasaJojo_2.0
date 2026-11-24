package cl.dsy1105.casa_jojo.exception;

import org.springframework.http.HttpStatus;

/** Conflicto con el estado actual, transición de estado inválida. */
public class ReglaNegocioException extends ApiException {

    public ReglaNegocioException(String mensaje) {
        super(HttpStatus.CONFLICT, mensaje);
    }
}
