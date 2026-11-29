package pe.tecsup.vynk.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import pe.tecsup.vynk.model.Inscripcion;

/** En las competencias por equipos, cada departamento es un equipo. */
class DepartamentosTest {
    private Inscripcion inscrito(String id, String departamento) {
        Inscripcion i = new Inscripcion();
        i.setId(id);
        i.setEstado("inscrita");
        Departamentos.asignar(i, Departamentos.porId(departamento), true);
        return i;
    }

    @Test void elAreaDelEstudianteDefineSuEquipo() {
        assertEquals("mecanica", Departamentos.porArea("Mecánica").id());
        assertEquals("td", Departamentos.porArea("Tecnología Digital").id());
        assertNull(Departamentos.porArea("Otra"));
        Inscripcion i = inscrito("i1", "quimica");
        assertEquals("Química", i.getNombreEquipo());
        assertEquals("Minería y Procesos Químicos", i.getAreaTecsup());
        assertEquals(Departamentos.ROL, i.getRolEquipo());
    }

    @Test void respetaElMaximoPorEquipoSinContarseASiMismo() {
        List<Inscripcion> lista = List.of(inscrito("a", "td"), inscrito("b", "td"), inscrito("c", "dpg"));
        Document actividad = new Document("maxIntegrantesEquipo", 2);
        assertEquals(2, Departamentos.integrantes(lista, Departamentos.porId("td"), null));
        assertThrows(ResponseStatusException.class, () -> Departamentos.exigirLugar(lista, actividad, Departamentos.porId("td"), null));
        Departamentos.exigirLugar(lista, actividad, Departamentos.porId("td"), "a"); // moverse dentro del mismo equipo
        Departamentos.exigirLugar(lista, actividad, Departamentos.porId("dpg"), null);
    }
}
