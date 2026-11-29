package pe.tecsup.vynk.service;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.tecsup.vynk.model.PreferenciasUsuario;
import pe.tecsup.vynk.repository.PreferenciasUsuarioRepository;
import pe.tecsup.vynk.repository.UsuarioRepository;

/**
 * US-84 T01/T02: guarda las preferencias de cada persona y las entrega al iniciar sesión.
 * El servidor es la fuente de verdad: el celular guarda una copia para pintar rápido, pero al conectarse adopta
 * lo que diga aquí (salvo cambios que hizo sin conexión, que primero sube).
 */
@Service
public class PreferenciasUsuarioService {
    static final Set<String> TEMAS = Set.of("claro", "oscuro", "sistema");
    static final Set<String> ORDENES = Set.of("intereses", "fecha");

    private final PreferenciasUsuarioRepository preferencias;
    private final UsuarioRepository usuarios;
    private final PreferenciasNotificacionService notificaciones;

    public PreferenciasUsuarioService(PreferenciasUsuarioRepository preferencias, UsuarioRepository usuarios,
                                      PreferenciasNotificacionService notificaciones) {
        this.preferencias = preferencias;
        this.usuarios = usuarios;
        this.notificaciones = notificaciones;
    }

    /** Preferencias del usuario del token (correo o id). */
    public Map<String, Object> obtener(String sujeto) {
        return paraUsuario(usuarioId(sujeto));
    }

    /** Para la respuesta del inicio de sesión: ya se conoce el id del usuario. */
    public Map<String, Object> paraUsuario(String usuarioId) {
        return aMapa(buscar(usuarioId), notificaciones.recomendacionesActivas(usuarioId));
    }

    /** Cambio parcial: solo se tocan los campos enviados. Valores desconocidos -> 400. */
    public Map<String, Object> guardar(String sujeto, String tema, String ordenCatalogo, Instant ahora) {
        String id = usuarioId(sujeto);
        String temaValido = validar(tema, TEMAS, "tema", "claro, oscuro o sistema");
        String ordenValido = validar(ordenCatalogo, ORDENES, "ordenCatalogo", "intereses o fecha");
        if (temaValido == null && ordenValido == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indica al menos una preferencia para guardar.");
        }
        PreferenciasUsuario p = buscar(id);
        if (temaValido != null) p.setTema(temaValido);
        if (ordenValido != null) p.setOrdenCatalogo(ordenValido);
        p.setActualizadoEn(ahora);
        return aMapa(preferencias.save(p), notificaciones.recomendacionesActivas(id));
    }

    private PreferenciasUsuario buscar(String usuarioId) {
        return preferencias.findById(usuarioId).orElseGet(() -> {
            PreferenciasUsuario p = new PreferenciasUsuario();
            p.setUsuarioId(usuarioId);
            return p;
        });
    }

    static Map<String, Object> aMapa(PreferenciasUsuario p, boolean recomendaciones) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("tema", TEMAS.contains(p.getTema()) ? p.getTema() : PreferenciasUsuario.TEMA_POR_DEFECTO);
        mapa.put("ordenCatalogo", ORDENES.contains(p.getOrdenCatalogo()) ? p.getOrdenCatalogo() : PreferenciasUsuario.ORDEN_POR_DEFECTO);
        mapa.put("recomendaciones", recomendaciones);
        mapa.put("actualizadoEn", p.getActualizadoEn() == null ? null : p.getActualizadoEn().toString());
        return mapa;
    }

    private static String validar(String valor, Set<String> permitidos, String campo, String opciones) {
        if (valor == null) return null;
        String limpio = valor.trim().toLowerCase(Locale.ROOT);
        if (!permitidos.contains(limpio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "«" + campo + "» debe ser " + opciones + ".");
        }
        return limpio;
    }

    private String usuarioId(String sujeto) {
        if (sujeto == null || sujeto.isBlank()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        var usuario = usuarios.findByCorreo(sujeto).or(() -> usuarios.findById(sujeto))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
        if (!usuario.isActivo()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return usuario.getId();
    }
}
