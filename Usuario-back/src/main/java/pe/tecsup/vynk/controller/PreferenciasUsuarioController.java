package pe.tecsup.vynk.controller;

import java.time.Instant;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.tecsup.vynk.service.PreferenciasUsuarioService;

/**
 * US-84: preferencias de la cuenta (valen en todos sus celulares).
 *
 *  GET /api/preferencias                                   -> { tema, ordenCatalogo, recomendaciones, actualizadoEn }
 *  PUT /api/preferencias  { tema?, ordenCatalogo? }        -> lo mismo, ya guardado (solo cambia lo enviado)
 */
@RestController
@RequestMapping("/api/preferencias")
public class PreferenciasUsuarioController {
    public record Solicitud(String tema, String ordenCatalogo) {}

    private final PreferenciasUsuarioService preferencias;

    public PreferenciasUsuarioController(PreferenciasUsuarioService preferencias) {
        this.preferencias = preferencias;
    }

    @GetMapping
    public Map<String, Object> obtener(@AuthenticationPrincipal Jwt jwt) {
        return preferencias.obtener(sujeto(jwt));
    }

    @PutMapping
    public Map<String, Object> guardar(@AuthenticationPrincipal Jwt jwt, @RequestBody Solicitud solicitud) {
        return preferencias.guardar(sujeto(jwt), solicitud.tema(), solicitud.ordenCatalogo(), Instant.now());
    }

    private static String sujeto(Jwt jwt) {
        return jwt == null ? null : jwt.getSubject();
    }
}
