package pe.tecsup.vynk.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** «Para ti» por tema: un evento de fútbol es de «deportes» aunque su nombre no diga «deportes». */
class TemasInteresTest {

    @Test void elFutbolEsDeDeportesYNoDeMusica() {
        Map<String, Object> futbol = Map.of("nombre", "Futbol", "areaTecsup", "Gestión y Producción");
        assertEquals(1, TemasInteres.afinidad(futbol, List.of("deportes")));
        assertEquals(0, TemasInteres.afinidad(futbol, List.of("musica", "ia")));
        assertEquals("deportes", RecomendacionesAppService.interesCoincidente(futbol, List.of("deportes")));
    }

    @Test void reconoceTildesYPalabrasDeCadaTema() {
        assertEquals(1, TemasInteres.afinidad(Map.of("nombre", "Torneo de Vóley mixto"), List.of("deportes")));
        assertEquals(1, TemasInteres.afinidad(Map.of("nombre", "Concierto de bandas"), List.of("musica")));
        assertEquals(1, TemasInteres.afinidad(Map.of("nombre", "Concurso de Marinera"), List.of("danza")));
    }

    @Test void lasPalabrasCortasNoSeBuscanDentroDeOtras() {
        assertEquals(0, TemasInteres.afinidad(Map.of("nombre", "Charla de industria 4.0"), List.of("ia")));
    }

    @Test void sinDatosNoFalla() {
        Map<String, Object> vacia = new HashMap<>();
        vacia.put("nombre", null);
        assertEquals(0, TemasInteres.afinidad(vacia, List.of("deportes")));
        assertEquals(0, TemasInteres.afinidad(Map.of("nombre", "Futbol"), null));
    }

    @Test void laSugerenciaFueraDeHorasLibresQuedaMarcada() {
        Map<String, Object> futbol = new LinkedHashMap<>(Map.of("id", "a1", "nombre", "Futbol", "fecha", "2026-11-29",
                "horaInicio", "16:24", "horaFin", "22:00"));
        var item = SugerenciasHuecosService.fueraDeHorasLibres(futbol, List.of("deportes"));
        assertEquals(false, item.get("cabeEnHorario"));
        assertEquals(true, item.get("fueraDeHorasLibres"));
        assertTrue(String.valueOf(item.get("motivo")).contains("deportes"));
    }

    @Test void explicaPorQueNoApareceUnaActividadDeTusIntereses() {
        Map<String, Object> inscrita = new LinkedHashMap<>(Map.of("id", "a1", "nombre", "Futbol", "fecha", "2026-11-29",
                "horaInicio", "16:24", "horaFin", "22:00", "razonOculta", "Ya estás inscrito: la encuentras en Mi agenda."));
        Map<String, Object> descartada = new LinkedHashMap<>(Map.of("id", "a2", "nombre", "Torneo de vóley",
                "fecha", "2026-11-30", "horaInicio", "10:00", "horaFin", "12:00"));
        Map<String, Object> ajena = new LinkedHashMap<>(Map.of("id", "a3", "nombre", "Recital de poesía",
                "fecha", "2026-11-30", "horaInicio", "10:00", "horaFin", "12:00"));
        var datos = new ContextoAgendaSugeridaService.Contexto(List.of(), List.of("deportes"),
                List.of(descartada, ajena), List.of(inscrita));
        var ocultas = SugerenciasHuecosService.explicarOcultas(datos, List.of(), java.util.Set.of("a2"));
        assertEquals(2, ocultas.size(), "la de poesía no es de deportes");
        assertEquals("a1", ocultas.get(0).get("id"));
        assertTrue(String.valueOf(ocultas.get(0).get("razon")).startsWith("Ya estás inscrito"));
        assertEquals("La marcaste como «No me interesa».", ocultas.get(1).get("razon"));
    }

    @Test void losInteresesDemoSeRelacionanPorSuNombre() {
        TemasInteres.registrarNombre("665f1a2b3c", "Futbol [Demo]");
        TemasInteres.registrarNombre("665f1a2b3d", "Programacion [Demo]");
        Map<String, Object> partido = Map.of("nombre", "Partido final", "categoria", "Deporte [Demo]");
        assertEquals(1, TemasInteres.afinidad(partido, List.of("665f1a2b3c")));
        assertEquals("futbol", RecomendacionesAppService.interesCoincidente(partido, List.of("665f1a2b3c")));
        assertEquals(1, TemasInteres.afinidad(Map.of("nombre", "Hackathon de software"), List.of("665f1a2b3d")));
        assertEquals(0, TemasInteres.afinidad(Map.of("nombre", "Recital de poesía"), List.of("665f1a2b3c")));
    }

    @Test void sinHoraDeFinSeEstimaEnVezDeOcultarla() {
        Map<String, Object> futbol = new HashMap<>(Map.of("nombre", "Futbol", "horaInicio", "23:22"));
        futbol.put("horaFin", null);
        var estimada = ContextoAgendaSugeridaService.conHoraFin(futbol);
        assertEquals("23:59", estimada.get("horaFin"));
        assertEquals(true, estimada.get("horaFinEstimada"));
        assertEquals("12:00", ContextoAgendaSugeridaService.conHoraFin(Map.of("horaInicio", "10:00", "horaFin", "")).get("horaFin"));
        assertEquals("11:00", ContextoAgendaSugeridaService.conHoraFin(Map.of("horaInicio", "10:00", "horaFin", "11:00")).get("horaFin"));
    }
}
