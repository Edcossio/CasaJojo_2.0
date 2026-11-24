package cl.dsy1105.casa_jojo.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Escribe el mismo formato que ApiError, para errores que ocurren antes del
 * DispatcherServlet.
 */
final class RespuestaError {

    private RespuestaError() {
    }

    static void escribir(HttpServletRequest req, HttpServletResponse res,
            HttpStatus status, String mensaje) throws IOException {
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        String json = """
                {"timestamp":"%s","status":%d,"error":"%s","message":"%s","path":"%s","campos":{}}"""
                .formatted(LocalDateTime.now(), status.value(), status.getReasonPhrase(),
                        mensaje, escapar(req.getRequestURI()));
        res.getWriter().write(json);
    }

    private static String escapar(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
