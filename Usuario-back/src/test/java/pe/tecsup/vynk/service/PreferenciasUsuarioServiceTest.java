package pe.tecsup.vynk.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pe.tecsup.vynk.model.PreferenciasUsuario;
import pe.tecsup.vynk.model.Usuario;
import pe.tecsup.vynk.repository.PreferenciasUsuarioRepository;
import pe.tecsup.vynk.repository.UsuarioRepository;

/** US-84 T01/T02: guardar y entregar las preferencias de cada persona. */
class PreferenciasUsuarioServiceTest {
    final PreferenciasUsuarioRepository repo = mock(PreferenciasUsuarioRepository.class);
    final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    final PreferenciasNotificacionService notificaciones = mock(PreferenciasNotificacionService.class);
    final PreferenciasUsuarioService servicio = new PreferenciasUsuarioService(repo, usuarios, notificaciones);
    static final Instant AHORA = Instant.parse("2026-11-27T15:00:00Z");

    @BeforeEach void cuenta() {
        Usuario u = new Usuario();
        u.setId("u1");
        u.setCorreo("ana@tecsup.edu.pe");
        u.setActivo(true);
        when(usuarios.findByCorreo("ana@tecsup.edu.pe")).thenReturn(Optional.of(u));
        when(notificaciones.recomendacionesActivas("u1")).thenReturn(true);
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test void sinDocumentoEntregaLosValoresPorDefecto() {
        when(repo.findById("u1")).thenReturn(Optional.empty());
        Map<String, Object> p = servicio.obtener("ana@tecsup.edu.pe");
        assertEquals("claro", p.get("tema"));
        assertEquals("intereses", p.get("ordenCatalogo"));
        assertEquals(true, p.get("recomendaciones"));
        assertNull(p.get("actualizadoEn"));
    }

    @Test void guardaSoloLoEnviadoYConservaLoDemas() {
        PreferenciasUsuario guardada = new PreferenciasUsuario();
        guardada.setUsuarioId("u1");
        guardada.setOrdenCatalogo("fecha");
        when(repo.findById("u1")).thenReturn(Optional.of(guardada));

        Map<String, Object> p = servicio.guardar("ana@tecsup.edu.pe", " OSCURO ", null, AHORA);

        assertEquals("oscuro", p.get("tema"));
        assertEquals("fecha", p.get("ordenCatalogo"));
        assertEquals(AHORA.toString(), p.get("actualizadoEn"));
        verify(repo).save(argThat(x -> "u1".equals(x.getUsuarioId()) && "oscuro".equals(x.getTema())));
    }

    @Test void rechazaValoresDesconocidosSinGuardar() {
        var error = assertThrows(ResponseStatusException.class, () -> servicio.guardar("ana@tecsup.edu.pe", "morado", null, AHORA));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        assertThrows(ResponseStatusException.class, () -> servicio.guardar("ana@tecsup.edu.pe", null, "alfabetico", AHORA));
        assertThrows(ResponseStatusException.class, () -> servicio.guardar("ana@tecsup.edu.pe", null, null, AHORA));
        verify(repo, never()).save(any());
    }

    @Test void unValorViejoGuardadoSeEntregaComoElPorDefecto() {
        PreferenciasUsuario rara = new PreferenciasUsuario();
        rara.setTema("azul");
        assertEquals("claro", PreferenciasUsuarioService.aMapa(rara, false).get("tema"));
    }

    @Test void sinSesionNoEntregaNada() {
        var error = assertThrows(ResponseStatusException.class, () -> servicio.obtener(null));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
    }
}
