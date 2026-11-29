package pe.tecsup.vynk.service;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Portadas con IA: prueba otros modelos y explica la causa real cuando Google no crea la imagen. */
class GeneradorImagenGeminiTest {
    static final String PNG = Base64.getEncoder().encodeToString(new byte[] {(byte) 0x89, 'P', 'N', 'G', 1, 2, 3});
    static final String CON_IMAGEN = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Listo\"},{\"inlineData\":{\"mimeType\":\"image/png\",\"data\":\"" + PNG + "\"}}]}}]}";
    static final String CUOTA_CERO = "{\"error\":{\"code\":429,\"message\":\"Quota exceeded for metric: generate_content_free_tier_requests, limit: 0\",\"status\":\"RESOURCE_EXHAUSTED\"}}";

    private HttpServer servidor;
    private final List<String> pedidos = new ArrayList<>();
    private String baseAnterior;

    private void levantar(Map<String, Object[]> respuestas) throws Exception {
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/models/", ex -> {
            String modelo = ex.getRequestURI().getPath().replace("/models/", "").replace(":generateContent", "");
            pedidos.add(modelo);
            Object[] r = respuestas.getOrDefault(modelo, new Object[] {404, "{}"});
            byte[] cuerpo = ((String) r[1]).getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders((Integer) r[0], cuerpo.length);
            ex.getResponseBody().write(cuerpo);
            ex.close();
        });
        servidor.start();
        GeminiCliente.base = "http://127.0.0.1:" + servidor.getAddress().getPort() + "/models/";
    }

    @BeforeEach void guardar() { baseAnterior = GeminiCliente.base; }

    @AfterEach void restaurar() {
        GeminiCliente.base = baseAnterior;
        if (servidor != null) servidor.stop(0);
    }

    private GeneradorImagenGemini.Imagen generar(String modelo) {
        return GeneradorImagenGemini.generar(HttpClient.newHttpClient(), new ObjectMapper(), "clave", modelo, "Feria");
    }

    @Test void siElModeloNoExistePruebaElSiguiente() throws Exception {
        levantar(Map.of("gemini-3.1-flash-image", new Object[] {200, CON_IMAGEN}));
        GeneradorImagenGemini.Imagen imagen = generar("modelo-viejo");
        assertEquals("gemini-3.1-flash-image", imagen.modelo());
        assertEquals("image/png", imagen.mime());
        assertEquals(List.of("modelo-viejo", "gemini-nano-banana-2.1", "gemini-3.1-flash-image"), pedidos);
    }

    @Test void siNingunModeloEstaEnElPlanGratuitoLoDiceClaro() throws Exception {
        levantar(Map.of(
                "gemini-nano-banana-2.1", new Object[] {429, CUOTA_CERO},
                "gemini-3.1-flash-image", new Object[] {429, CUOTA_CERO},
                "gemini-2.5-flash-image", new Object[] {429, CUOTA_CERO}));
        var error = assertThrows(ResponseStatusException.class, () -> generar("gemini-3.1-flash-image"));
        assertEquals(HttpStatus.BAD_GATEWAY, error.getStatusCode());
        assertTrue(error.getReason().contains("plan gratuito"), error.getReason());
        assertFalse(error.getReason().contains("clave\""));
    }

    @Test void unaClaveRechazadaSeExplicaSinProbarOtrosModelos() throws Exception {
        levantar(Map.of("gemini-3.1-flash-image", new Object[] {400, "{\"error\":{\"message\":\"API key expired\"}}"}));
        var error = assertThrows(ResponseStatusException.class, () -> generar("gemini-3.1-flash-image"));
        assertTrue(error.getReason().contains("venció"), error.getReason());
        assertEquals(List.of("gemini-3.1-flash-image"), pedidos);
    }

    @Test void siLosFiltrosBloqueanElPedidoLoExplica() throws Exception {
        String bloqueado = "{\"candidates\":[{\"finishReason\":\"IMAGE_SAFETY\",\"content\":{\"parts\":[]}}]}";
        levantar(Map.of(
                "gemini-nano-banana-2.1", new Object[] {200, bloqueado},
                "gemini-3.1-flash-image", new Object[] {200, bloqueado},
                "gemini-2.5-flash-image", new Object[] {200, bloqueado}));
        var error = assertThrows(ResponseStatusException.class, () -> generar(null));
        assertTrue(error.getReason().contains("filtros"), error.getReason());
    }

    @Test void elModeloConfiguradoVaPrimeroYNoSeRepite() {
        assertEquals(List.of("gemini-3.1-flash-image", "gemini-nano-banana-2.1", "gemini-2.5-flash-image"),
                GeneradorImagenGemini.modelos("gemini-3.1-flash-image"));
        assertEquals(GeneradorImagenGemini.RESPALDO, GeneradorImagenGemini.modelos("con espacios ;"));
    }
}
