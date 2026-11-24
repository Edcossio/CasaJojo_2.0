package cl.dsy1105.casa_jojo.exception;

import org.springframework.http.HttpStatus;

public class CredencialesInvalidasException extends ApiException {

    public CredencialesInvalidasException() {
        super(HttpStatus.UNAUTHORIZED, "Usuario o clave incorrectos");
    }
}