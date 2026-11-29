package pe.tecsup.vynk.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.util.Date;
import java.util.Map;
import org.bson.Document;
import org.junit.jupiter.api.Test;

/** Lo que manda el servidor al publicar un aviso coincide con lo que lee la app (leerAvisoCampus). */
class EnviadorAvisosCampusTest {
    @Test
    void armaElAvisoQueEntiendeLaApp() {
        Document aviso = new Document();
        aviso.put("_id", "6650a1b2c3d4e5f601234567");
        aviso.put("titulo", "  Cambio de horario del auditorio ");
        aviso.put("mensaje", "x".repeat(500));
        aviso.put("publicadoEn", Date.from(Instant.parse("2026-11-26T15:00:00Z")));

        Map<String, String> datos = EnviadorAvisosCampus.datos(aviso);

        assertEquals("aviso_campus", datos.get("tipo"));
        assertEquals("6650a1b2c3d4e5f601234567", datos.get("avisoId"));
        assertEquals("Cambio de horario del auditorio", datos.get("titulo"));
        assertEquals(400, datos.get("cuerpo").length());
        assertEquals("2026-11-26T15:00:00Z", datos.get("publicadoEn"));
    }

    @Test
    void leeFechasDeDjangoYDeSpring() {
        assertEquals(Instant.parse("2026-11-26T15:00:00Z"), EnviadorAvisosCampus.instante("2026-11-26T15:00:00Z"));
        assertEquals(Instant.parse("2026-11-26T15:00:00Z"), EnviadorAvisosCampus.instante(Date.from(Instant.parse("2026-11-26T15:00:00Z"))));
        assertNull(EnviadorAvisosCampus.instante("no es fecha"));
        assertNull(EnviadorAvisosCampus.instante(null));
    }
}
