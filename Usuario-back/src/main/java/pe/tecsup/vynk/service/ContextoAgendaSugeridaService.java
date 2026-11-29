package pe.tecsup.vynk.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.tecsup.vynk.controller.CatalogoController;
import pe.tecsup.vynk.model.Inscripcion;
import pe.tecsup.vynk.repository.InscripcionRepository;
import pe.tecsup.vynk.repository.UsuarioRepository;

/** Datos exclusivamente del alumno autenticado; el cliente nunca envía un ID de otro usuario. */
@Service
public class ContextoAgendaSugeridaService {
    private final UsuarioRepository usuarios;
    private final InscripcionRepository inscripciones;
    private final InteresesService intereses;
    private final CatalogoController catalogo;

    public ContextoAgendaSugeridaService(UsuarioRepository usuarios, InscripcionRepository inscripciones,
                                         InteresesService intereses, CatalogoController catalogo) {
        this.usuarios = usuarios;
        this.inscripciones = inscripciones;
        this.intereses = intereses;
        this.catalogo = catalogo;
    }

    /**
     * [ocultas]: actividades publicadas que no se pueden sugerir, cada una con «razonOculta» (ya inscrito, sin cupos,
     * fecha pasada…). «Para ti» las usa para explicar por qué no aparece algo de tus intereses.
     */
    public record Contexto(List<Inscripcion> inscritas, List<String> intereses,
                           List<Map<String, Object>> disponibles, List<Map<String, Object>> ocultas) {
        public Contexto(List<Inscripcion> inscritas, List<String> intereses, List<Map<String, Object>> disponibles) {
            this(inscritas, intereses, disponibles, List.of());
        }
    }

    static final String FECHA_PASADA = "Su fecha ya pasó.";

    /** Copia con «horaFin» estimada si falta (y «horaFinEstimada»: true); si no falta, la misma actividad. */
    static Map<String, Object> conHoraFin(Map<String, Object> a) {
        Object fin = a.get("horaFin");
        if (fin != null && !String.valueOf(fin).isBlank() && !"null".equals(String.valueOf(fin))) return a;
        try {
            LocalTime inicio = LocalTime.parse(String.valueOf(a.get("horaInicio")));
            LocalTime estimada = inicio.isAfter(LocalTime.of(21, 59)) ? LocalTime.of(23, 59) : inicio.plusHours(2);
            Map<String, Object> copia = new LinkedHashMap<>(a);
            copia.put("horaFin", estimada.toString());
            copia.put("horaFinEstimada", true);
            return copia;
        } catch (RuntimeException e) {
            return a;
        }
    }

    private static Map<String, Object> oculta(Map<String, Object> actividad, String razon) {
        Map<String, Object> copia = new LinkedHashMap<>(actividad);
        copia.put("razonOculta", razon);
        return copia;
    }

    public Contexto reunir(String sujeto) {
        if (sujeto == null || sujeto.isBlank()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        var usuario = usuarios.findById(sujeto)
                .or(() -> usuarios.findByCorreo(sujeto))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
        if (!usuario.isActivo()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);

        List<Inscripcion> todas = inscripciones.findByEstudianteId(usuario.getId()).stream()
                .filter(i -> i != null && !"cancelada".equalsIgnoreCase(i.getEstado())
                        && !"cancelado".equalsIgnoreCase(i.getEstado()))
                .toList();
        // US-77-T06: la agenda de un integrante cuyo equipo ya no está activo no queda ocupada por esa competencia.
        var sincronizadas = EquiposAgenda.sincronizar(todas, inscripciones::findById,
                inscripciones::findByEstudianteIdAndActividadId);
        List<Inscripcion> sinEquipo = sincronizadas.sinEquipo();
        List<Inscripcion> actuales = todas.stream().filter(i -> !sinEquipo.contains(i)).toList();
        List<String> preferencias = intereses.deUsuario(usuario.getId()).getIntereses();
        if (preferencias == null) preferencias = List.of();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> publicadas = (List<Map<String, Object>>) catalogo.listar().get("actividades");
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
        List<Map<String, Object>> elegibles = new ArrayList<>();
        List<Map<String, Object>> ocultas = new ArrayList<>();
        if (publicadas != null) for (var a : publicadas) {
            if (a == null || a.get("id") == null) continue;
            String id = String.valueOf(a.get("id"));
            // Se compara con todas: una inscripción sin equipo sigue registrada y no se puede volver a inscribir.
            if (todas.stream().anyMatch(i -> id.equals(i.getActividadId()))) {
                ocultas.add(oculta(a, "Ya estás inscrito: la encuentras en Mi agenda.")); continue;
            }
            Object cupos = a.get("cuposDisponibles");
            if (cupos instanceof Number n && n.intValue() <= 0) { ocultas.add(oculta(a, "Ya no quedan cupos.")); continue; }
            // El administrador puede publicar sin hora de fin: se estima (2 horas, como máximo hasta las 23:59)
            // para poder revisar cruces, en vez de dejar la actividad fuera de «Para ti».
            a = conHoraFin(a);
            try {
                LocalDate fecha = LocalDate.parse(String.valueOf(a.get("fecha")));
                LocalTime inicio = LocalTime.parse(String.valueOf(a.get("horaInicio")));
                LocalTime fin = LocalTime.parse(String.valueOf(a.get("horaFin")));
                if (fecha.isBefore(hoy)) { ocultas.add(oculta(a, FECHA_PASADA)); continue; }
                if (!inicio.isBefore(fin)) { ocultas.add(oculta(a, "La hora de fin no es posterior a la de inicio.")); continue; }
            } catch (Exception ignored) { // No proponer eventos con fecha u hora inventada.
                ocultas.add(oculta(a, "Tiene la fecha o la hora incompleta.")); continue;
            }
            elegibles.add(a);
        }
        return new Contexto(actuales, List.copyOf(preferencias), List.copyOf(elegibles), List.copyOf(ocultas));
    }
}
