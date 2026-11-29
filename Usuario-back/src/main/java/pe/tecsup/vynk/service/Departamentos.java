package pe.tecsup.vynk.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bson.Document;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pe.tecsup.vynk.model.Inscripcion;

/**
 * Los cinco departamentos de Tecsup. En una competencia por equipos, cada departamento ES un equipo: el estudiante solo
 * se inscribe y queda en el equipo de su área; el organizador del departamento puede moverlo o quitarlo.
 * Mismos identificadores que usan los torneos y la web (td, quimica, mecanica, electricidad, dpg).
 */
public final class Departamentos {
    private Departamentos() {}

    /** Marca de las inscripciones que pertenecen al equipo de un departamento. */
    public static final String ROL = "departamento";

    public record Departamento(String id, String nombre, String area) {}

    public static final List<Departamento> TODOS = List.of(
            new Departamento("td", "TD", "Tecnología Digital"),
            new Departamento("quimica", "Química", "Minería y Procesos Químicos"),
            new Departamento("mecanica", "Mecánica", "Mecánica"),
            new Departamento("electricidad", "Electricidad", "Electricidad y Electrónica"),
            new Departamento("dpg", "DPG", "Gestión y Producción"));

    public static Departamento porId(String id) {
        for (Departamento d : TODOS) if (d.id().equals(id)) return d;
        return null;
    }

    public static Departamento porArea(String area) {
        for (Departamento d : TODOS) if (d.area().equals(area)) return d;
        return null;
    }

    public static boolean esDeDepartamento(Inscripcion i) {
        return i != null && ROL.equals(i.getRolEquipo());
    }

    /** Pone a la inscripción en el equipo de [d] (o sin equipo si es null). */
    public static void asignar(Inscripcion i, Departamento d, boolean verificada) {
        i.setRolEquipo(ROL);
        i.setEquipoId(d == null ? null : d.id());
        i.setNombreEquipo(d == null ? null : d.nombre());
        i.setAreaTecsup(d == null ? null : d.area());
        i.setAreaVerificada(d != null && verificada);
    }

    /** Cuántos estudiantes activos tiene el equipo de [d] en esta lista (sin contar [excluirId]). */
    public static long integrantes(List<Inscripcion> inscripciones, Departamento d, String excluirId) {
        if (d == null) return 0;
        return inscripciones.stream()
                .filter(i -> "inscrita".equals(i.getEstado()) && esDeDepartamento(i) && d.id().equals(i.getEquipoId()))
                .filter(i -> excluirId == null || !excluirId.equals(i.getId()))
                .count();
    }

    /** Si la actividad fija un máximo por equipo, no deja pasar de ese número. */
    public static void exigirLugar(List<Inscripcion> inscripciones, Document actividad, Departamento d, String excluirId) {
        if (d == null || !(actividad.get("maxIntegrantesEquipo") instanceof Number maximo) || maximo.intValue() <= 0) return;
        if (integrantes(inscripciones, d, excluirId) >= maximo.intValue())
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El equipo de " + d.nombre() + " ya está completo (" + maximo.intValue() + " integrantes).");
    }

    /** Los cinco departamentos para armar un selector en la web o la app. */
    public static List<Map<String, Object>> lista() {
        return TODOS.stream().map(d -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", d.id());
            m.put("nombre", d.nombre());
            m.put("area", d.area());
            return m;
        }).toList();
    }
}
