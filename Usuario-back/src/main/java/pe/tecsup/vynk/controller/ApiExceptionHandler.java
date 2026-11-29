package pe.tecsup.vynk.controller;

import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import pe.tecsup.vynk.service.CredencialInvalidaException;
import pe.tecsup.vynk.service.DominioNoPermitidoException;
import pe.tecsup.vynk.service.LoginIncorrectoException;
import pe.tecsup.vynk.service.SeleccionInvalidaException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(CredencialInvalidaException.class)
    public ResponseEntity<Map<String, String>> credencialInvalida() {
        return ResponseEntity.status(401).body(Map.of(
                "codigo", "CREDENCIAL_INVALIDA",
                "mensaje", "No se pudo verificar tu cuenta"));
    }

    @ExceptionHandler(DominioNoPermitidoException.class)
    public ResponseEntity<Map<String, String>> dominioNoPermitido() {
        return ResponseEntity.status(403).body(Map.of(
                "codigo", "DOMINIO_NO_PERMITIDO",
                "mensaje", "Usa tu correo @tecsup.edu.pe"));
    }

    @ExceptionHandler(LoginIncorrectoException.class)
    public ResponseEntity<Map<String, String>> loginIncorrecto() {
        return ResponseEntity.status(401).body(Map.of(
                "codigo", "LOGIN_INCORRECTO",
                "mensaje", "Correo o contraseña incorrectos. Si nunca creaste una contraseña, entra con Google."));
    }

    /** La lista de intereses no se puede guardar (vacía, repetida o con uno que no existe). */
    @ExceptionHandler(SeleccionInvalidaException.class)
    public ResponseEntity<Map<String, String>> seleccionInvalida(SeleccionInvalidaException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                "codigo", "SELECCION_INVALIDA",
                "mensaje", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> datosInvalidos(MethodArgumentNotValidException ex) {
        FieldError error = ex.getBindingResult().getFieldError();
        String campo = error != null ? error.getField() : "";
        String mensaje = switch (campo) {
            case "password" -> "La contraseña debe tener entre 8 y 64 caracteres.";
            case "correo" -> "Escribe un correo válido.";
            default -> "Revisa los datos enviados.";
        };
        return ResponseEntity.badRequest().body(Map.of(
                "codigo", "DATOS_INVALIDOS",
                "mensaje", mensaje));
    }

    /** MongoDB caido o inalcanzable: responde claro en vez de un 500 generico. */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, String>> baseDeDatos(DataAccessException ex) {
        return ResponseEntity.status(503).body(Map.of(
                "codigo", "BASE_DE_DATOS_NO_DISPONIBLE",
                "mensaje", "El servidor no pudo conectarse a la base de datos. Intenta de nuevo en unos minutos."));
    }

    /**
     * Errores con motivo (403, 404, 502 de Gemini, etc.). Por defecto Spring borra el motivo de la respuesta y las
     * pantallas solo podían mostrar «HTTP 502». Los motivos se escriben en el código y nunca incluyen claves.
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> conMotivo(ResponseStatusException ex) {
        int codigo = ex.getStatusCode().value();
        HttpStatus estado = HttpStatus.resolve(codigo);
        String motivo = ex.getReason() != null && !ex.getReason().isBlank() ? ex.getReason()
                : estado != null ? estado.getReasonPhrase() : "Error " + codigo;
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("status", codigo);
        cuerpo.put("error", estado != null ? estado.getReasonPhrase() : "Error");
        cuerpo.put("mensaje", motivo);
        cuerpo.put("message", motivo);
        return ResponseEntity.status(ex.getStatusCode()).headers(ex.getHeaders()).body(cuerpo);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> cuerpoIlegible() {
        return cuerpo(400, "Los datos enviados no tienen el formato correcto. Revisa el formulario y vuelve a intentarlo.");
    }

    /** Los de seguridad siguen su camino normal (401/403); no se convierten en 500. */
    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    public void seguridad(RuntimeException ex) {
        throw ex;
    }

    /** Cualquier otro fallo inesperado: se registra completo en el log y la persona ve un mensaje claro, sin detalles internos. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> inesperado(Exception ex) {
        // Errores propios de Spring (ruta inexistente, parámetro faltante, método no permitido…): conservan su código.
        if (ex instanceof ErrorResponse conCodigo) {
            int codigo = conCodigo.getStatusCode().value();
            return cuerpo(codigo, motivo(codigo));
        }
        log.error("Error inesperado atendiendo una petición", ex);
        return cuerpo(500, "Error en el servidor. Vuelve a intentarlo en unos minutos.");
    }

    /** Mensaje para la persona según el código, sin tecnicismos. */
    static String motivo(int codigo) {
        return switch (codigo) {
            case 400 -> "Hay datos incompletos o con formato incorrecto. Revísalos y vuelve a intentarlo.";
            case 401 -> "Tu sesión expiró. Inicia sesión nuevamente.";
            case 403 -> "No tienes permiso para hacer esto.";
            case 404 -> "El recurso solicitado no existe o fue eliminado.";
            case 405 -> "Esta acción no está disponible. Recarga la página y vuelve a intentarlo.";
            case 409 -> "Otra persona modificó esta información. Recarga la página para ver la versión actual.";
            case 413 -> "El archivo es demasiado grande.";
            case 415 -> "Ese tipo de archivo o de datos no se acepta.";
            case 429 -> "Demasiadas solicitudes seguidas. Espera un momento antes de volver a intentarlo.";
            default -> codigo >= 500 ? "Error en el servidor. Vuelve a intentarlo en unos minutos."
                    : "No se pudo completar la acción. Vuelve a intentarlo.";
        };
    }

    private static ResponseEntity<Map<String, Object>> cuerpo(int codigo, String mensaje) {
        HttpStatus estado = HttpStatus.valueOf(codigo);
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("status", codigo);
        cuerpo.put("error", estado.getReasonPhrase());
        cuerpo.put("mensaje", mensaje);
        cuerpo.put("message", mensaje);
        return ResponseEntity.status(codigo).body(cuerpo);
    }
}
