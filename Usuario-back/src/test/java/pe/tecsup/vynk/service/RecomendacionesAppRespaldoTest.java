package pe.tecsup.vynk.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import pe.tecsup.vynk.model.InteresesDeUsuario;

/** «Para ti» no se queda vacío cuando ninguna actividad cabe entera en las horas libres. */
class RecomendacionesAppRespaldoTest {
    final SugerenciasHuecosService huecos = mock(SugerenciasHuecosService.class);
    final AgendaSugeridaService agenda = mock(AgendaSugeridaService.class);
    final InteresesService intereses = mock(InteresesService.class);
    final DisponibilidadService disponibilidad = mock(DisponibilidadService.class);
    final RecomendacionesAppService servicio = new RecomendacionesAppService(huecos, agenda, intereses, disponibilidad);
    static final Instant AHORA = Instant.parse("2026-11-27T15:00:00Z");
    static final Map<String, Object> FERIA = Map.of("id", "a1", "nombre", "Feria de emprendimiento", "fecha", "2026-11-30",
            "horaInicio", "14:00", "horaFin", "16:00", "tipoActividad", "actividad", "cuposDisponibles", 40);

    void conHorario(List<Map<String, Object>> queCaben) {
        when(huecos.generar("ana")).thenReturn(Map.of("configurado", true, "origen", "ia", "aviso", "técnico",
                "actividades", queCaben));
        when(disponibilidad.usuarioId("ana")).thenReturn("u1");
        InteresesDeUsuario guardados = new InteresesDeUsuario();
        guardados.setIntereses(List.of("emprendimiento"));
        when(intereses.deUsuario("u1")).thenReturn(guardados);
    }

    @Test void siNadaCabeEnLasHorasLibresOfreceLasDeSusIntereses() {
        conHorario(List.of());
        when(agenda.generar("ana")).thenReturn(Map.of("origen", "ia", "actividades", List.of(FERIA)));

        Map<String, Object> r = servicio.generar("ana", AHORA);

        assertEquals(1, r.get("total"));
        assertTrue(String.valueOf(r.get("aviso")).contains("revisa si puedes asistir"));
        assertFalse(String.valueOf(r.get("aviso")).contains("Disponibilidad semanal"));
    }

    @Test void siCabenNoPideNadaMasYElAvisoEsClaro() {
        conHorario(List.of(FERIA));
        Map<String, Object> r = servicio.generar("ana", AHORA);
        assertEquals(1, r.get("total"));
        assertEquals("Elegidas para ti y dentro de tus horas libres (de 08:00 a 21:00).", r.get("aviso"));
        verify(agenda, never()).generar(any());
    }

    @Test void sinNingunaActividadLoExplicaSinTecnicismos() {
        conHorario(List.of());
        when(agenda.generar("ana")).thenReturn(Map.of("origen", "sin_actividades", "actividades", List.of()));
        Map<String, Object> r = servicio.generar("ana", AHORA);
        assertEquals(0, r.get("total"));
        assertTrue(String.valueOf(r.get("aviso")).startsWith("Por ahora no hay actividades"));
    }
}
