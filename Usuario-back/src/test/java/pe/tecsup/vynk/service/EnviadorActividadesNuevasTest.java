package pe.tecsup.vynk.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;

/** Texto e imagen de la notificación de actividad nueva. */
class EnviadorActividadesNuevasTest {

    @Test
    void cuandoArmaDiaHoraYLugar() {
        assertEquals("dom 29 nov · 16:00 – 17:30 · Cancha B", EnviadorActividadesNuevas.cuando("2026-11-29", "16:00", "17:30", "Cancha B"));
        assertEquals("16:00 · Auditorio", EnviadorActividadesNuevas.cuando("", "16:00", "", "Auditorio"));
        assertEquals("Toca para ver los detalles e inscribirte.", EnviadorActividadesNuevas.cuando("", "", "", ""));
    }

    @Test
    void imagenDeLaPortada() {
        assertEquals("65f0a1b2c3d4e5f6a7b8c9d0", EnviadorAvisosCampus.imagen(Map.of("archivoId", "65f0a1b2c3d4e5f6a7b8c9d0")));
        assertEquals("https://upload.wikimedia.org/a.jpg", EnviadorAvisosCampus.imagen(Map.of("url", "https://upload.wikimedia.org/a.jpg")));
        assertEquals("", EnviadorAvisosCampus.imagen(null));
    }
}
