package pe.tecsup.vynk.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Crea una imagen con Gemini («Nano Banana»). Prueba varios modelos de imagen porque no todas las claves pueden
 * usar todos: un modelo puede no existir (404) o no estar incluido en el plan gratuito (429 con «limit: 0»).
 * Si ninguno sirve, explica la causa real en español (nunca muestra la clave).
 */
public final class GeneradorImagenGemini {
    private GeneradorImagenGemini() {}

    /** Modelos de imagen vigentes, del más nuevo al más antiguo. El configurado (GEMINI_IMAGE_MODEL) va primero. */
    static final List<String> RESPALDO = List.of("gemini-nano-banana-2.1", "gemini-3.1-flash-image", "gemini-2.5-flash-image");
    public static final Duration ESPERA = Duration.ofSeconds(100);
    static final int MAXIMO_BYTES = 8 * 1024 * 1024;
    private static final List<String> TIPOS = List.of("image/png", "image/jpeg", "image/webp");

    public record Imagen(byte[] bytes, String mime, String modelo) {}

    public static List<String> modelos(String configurado) {
        List<String> lista = new ArrayList<>();
        if (configurado != null && configurado.matches("[A-Za-z0-9._-]{3,80}")) lista.add(configurado);
        for (String m : RESPALDO) if (!lista.contains(m)) lista.add(m);
        return lista;
    }

    public static Imagen generar(HttpClient http, ObjectMapper mapper, String clave, String modeloConfigurado, String prompt) {
        final String payload;
        try {
            payload = mapper.writeValueAsString(Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                    "generationConfig", Map.of(
                            "responseModalities", List.of("TEXT", "IMAGE"),
                            "imageConfig", Map.of("aspectRatio", "16:9"))));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo preparar la solicitud a Gemini.");
        }
        String motivo = null;
        for (String modelo : modelos(modeloConfigurado)) {
            HttpResponse<String> r;
            try {
                HttpRequest solicitud = HttpRequest.newBuilder(URI.create(GeminiCliente.base + modelo + ":generateContent"))
                        .timeout(ESPERA).header("x-goog-api-key", clave)
                        .header("Content-Type", "application/json; charset=UTF-8")
                        .POST(HttpRequest.BodyPublishers.ofString(payload)).build();
                r = http.send(solicitud, HttpResponse.BodyHandlers.ofString());
            } catch (HttpTimeoutException e) {
                throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT,
                        "Gemini tardó demasiado en crear la imagen. Intenta otra vez en un momento o busca una fotografía.");
            } catch (IOException e) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "El servidor no pudo conectarse con Google. Revisa la conexión a internet de la PC donde corre Usuario-back.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Se interrumpió la creación de la imagen.");
            }
            int codigo = r.statusCode();
            String cuerpo = r.body() == null ? "" : r.body();
            if (codigo == 404) continue;
            if (codigo == 429 && sinCuotaGratuita(cuerpo)) {
                motivo = "Tu clave de Gemini es del plan gratuito y Google no incluye la creación de imágenes en ese plan. "
                        + "Activa la facturación del proyecto en Google AI Studio, o usa «Buscar fotografía» o «Subir imagen».";
                continue;
            }
            if (codigo != 200) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Gemini no creó la imagen: " + GeminiCliente.mensaje(codigo, cuerpo) + " Mientras tanto, puedes buscar una fotografía.");
            }
            Imagen imagen = leerImagen(mapper, cuerpo, modelo);
            if (imagen != null) return imagen;
            motivo = motivoSinImagen(mapper, cuerpo);
        }
        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, motivo != null ? motivo
                : "Ningún modelo de imágenes de Gemini está disponible para tu clave. Revisa GEMINI_IMAGE_MODEL o busca una fotografía.");
    }

    /** Google responde 429 con «limit: 0» cuando el modelo no está en el plan gratuito (no es un límite pasajero). */
    static boolean sinCuotaGratuita(String cuerpo) {
        String t = cuerpo.toLowerCase(Locale.ROOT);
        return t.contains("limit: 0") || (t.contains("free_tier") && !t.contains("retry"));
    }

    static Imagen leerImagen(ObjectMapper mapper, String cuerpo, String modelo) {
        try {
            for (JsonNode candidato : mapper.readTree(cuerpo).path("candidates")) {
                for (JsonNode parte : candidato.path("content").path("parts")) {
                    JsonNode inline = parte.path("inlineData");
                    if (inline.isMissingNode()) inline = parte.path("inline_data");
                    String datos = inline.path("data").asText("");
                    String mime = inline.path("mimeType").asText(inline.path("mime_type").asText("image/png"));
                    if (datos.isBlank() || !TIPOS.contains(mime)) continue;
                    if (datos.length() > MAXIMO_BYTES / 3 * 4 + 4)
                        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "La imagen creada es demasiado grande (más de 8 MB).");
                    byte[] bytes = Base64.getDecoder().decode(datos);
                    if (bytes.length == 0) continue;
                    return new Imagen(bytes, mime, modelo);
                }
            }
            return null;
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IOException | IllegalArgumentException e) {
            return null;
        }
    }

    /** Respuesta correcta pero sin imagen: casi siempre porque los filtros de Google bloquearon el pedido. */
    static String motivoSinImagen(ObjectMapper mapper, String cuerpo) {
        try {
            JsonNode raiz = mapper.readTree(cuerpo);
            String bloqueo = raiz.path("promptFeedback").path("blockReason").asText("");
            String fin = raiz.path("candidates").path(0).path("finishReason").asText("");
            if (!bloqueo.isBlank() || fin.contains("SAFETY") || fin.contains("PROHIBITED") || fin.contains("BLOCKLIST"))
                return "Gemini no creó la imagen porque sus filtros bloquearon el pedido. Cambia un poco el nombre de la actividad o busca una fotografía.";
        } catch (IOException e) {
            // Se usa el mensaje general.
        }
        return "Gemini respondió sin imagen. Intenta otra vez o busca una fotografía.";
    }
}
