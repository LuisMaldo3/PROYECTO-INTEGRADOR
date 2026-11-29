package pe.tecsup.vynk.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Los errores con motivo llegan a las pantallas (antes solo se veía «HTTP 502»). */
class ApiExceptionHandlerTest {
    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test void devuelveElMotivoYElCodigo() {
        var r = handler.conMotivo(new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Gemini no creó la imagen."));
        assertEquals(502, r.getStatusCode().value());
        assertEquals("Gemini no creó la imagen.", r.getBody().get("mensaje"));
        assertEquals("Gemini no creó la imagen.", r.getBody().get("message"));
        assertEquals(502, r.getBody().get("status"));
    }

    @Test void sinMotivoUsaElNombreDelEstado() {
        var r = handler.conMotivo(new ResponseStatusException(HttpStatus.NOT_FOUND));
        assertEquals(404, r.getStatusCode().value());
        assertEquals("Not Found", r.getBody().get("mensaje"));
    }
}
