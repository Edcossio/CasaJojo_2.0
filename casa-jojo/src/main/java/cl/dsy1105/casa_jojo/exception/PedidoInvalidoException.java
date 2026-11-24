package cl.dsy1105.casa_jojo.exception;

import org.springframework.http.HttpStatus;

public class PedidoInvalidoException extends ApiException {

    public PedidoInvalidoException(String mensaje) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, mensaje);
    }
}