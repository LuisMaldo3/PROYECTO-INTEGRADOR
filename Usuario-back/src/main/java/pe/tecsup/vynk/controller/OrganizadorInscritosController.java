package pe.tecsup.vynk.controller;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.text.Normalizer;
import java.util.List;
import pe.tecsup.vynk.model.Inscripcion;
import pe.tecsup.vynk.service.OrganizadorCuposService;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.tecsup.vynk.model.Usuario;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pe.tecsup.vynk.repository.InscripcionRepository;
import pe.tecsup.vynk.repository.UsuarioRepository;
import pe.tecsup.vynk.service.OrganizadorAccessService;
import pe.tecsup.vynk.service.Departamentos;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/organizador/actividades/{actividadId}/inscritos")
public class OrganizadorInscritosController {
    private final OrganizadorAccessService acceso;
    private final InscripcionRepository inscripciones;
    private final UsuarioRepository usuarios;
    public OrganizadorInscritosController(OrganizadorAccessService acceso, InscripcionRepository inscripciones,
                                         UsuarioRepository usuarios) {
        this.acceso = acceso;
        this.inscripciones = inscripciones;
        this.usuarios = usuarios;
    }
    @GetMapping
    public Map<String, Object> listar(@AuthenticationPrincipal Jwt jwt, @PathVariable String actividadId,
                                      @RequestParam(name = "buscar", defaultValue = "") String buscar) {
        Usuario responsable = acceso.exigirOrganizador(jwt);
        // El organizador principal ve a todos; el encargado de un departamento, solo a los de su departamento
        // (y a los que aún no tienen equipo, para asignarlos).
        org.bson.Document actividad;
        String areaPropia = null;
        try {
            actividad = acceso.exigirActividadPropia(responsable, actividadId);
        } catch (ResponseStatusException e) {
            if (e.getStatusCode().value() != 404) throw e;
            actividad = acceso.exigirActividadAsignada(responsable, actividadId);
            areaPropia = acceso.areaCoordinador(actividad, responsable);
        }
        if (buscar.length() > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La búsqueda supera 100 caracteres");
        String filtro = normalizar(buscar.trim());
        var inscritos = inscripciones.findByActividadId(actividadId);
        List<Map<String, Object>> resultado = new ArrayList<>();
        Map<String, Inscripcion> porAlumno = new HashMap<>();
        for (Inscripcion i : inscritos) if ("inscrita".equalsIgnoreCase(i.getEstado()))
            porAlumno.put(i.getEstudianteId(), i);
        for (var i : inscritos) {
            if (!"inscrita".equalsIgnoreCase(i.getEstado())) continue;
            boolean deDepartamento = Departamentos.esDeDepartamento(i);
            Departamentos.Departamento departamento = deDepartamento ? Departamentos.porId(i.getEquipoId()) : null;
            if (areaPropia != null && (departamento == null || !areaPropia.equals(departamento.area()))) continue;
            var alumno = usuarios.findById(i.getEstudianteId());
            Map<String, Object> dato = new LinkedHashMap<>();
            dato.put("estudianteId", i.getEstudianteId());
            dato.put("inscripcionId", i.getId());
            dato.put("nombre", alumno.map(Usuario::getNombre).filter(n -> !n.isBlank()).orElse("Estudiante sin datos"));
            dato.put("correo", alumno.map(Usuario::getCorreo).orElse(""));
            dato.put("nombreEquipo", i.getNombreEquipo());
            dato.put("areaTecsup", i.isAreaVerificada() ? i.getAreaTecsup() : null);
            // Solo el organizador responsable ve a los integrantes: nunca se envían estos datos al catálogo público.
            List<Map<String, String>> miembros = new ArrayList<>();
            for (String idMiembro : i.getIntegrantes()) {
                var miembro = usuarios.findById(idMiembro);
                if (miembro.isPresent()) miembros.add(Map.of("nombre", miembro.get().getNombre() == null ? "" : miembro.get().getNombre(),
                        "correo", miembro.get().getCorreo() == null ? "" : miembro.get().getCorreo()));
            }
            dato.put("integrantes", miembros);
            dato.put("modalidad", i.getNombreEquipo() == null ? "individual" : "equipos");
            dato.put("rolEquipo", i.getRolEquipo());
            dato.put("equipoId", i.getEquipoId());
            dato.put("porDepartamento", deDepartamento);
            dato.put("departamento", departamento == null ? null : departamento.id());
            dato.put("departamentoNombre", departamento == null ? null : departamento.nombre());
            // Quitar: el organizador general o el encargado de ese departamento. Mover: solo el general.
            dato.put("puedeGestionar", deDepartamento);
            dato.put("puedeMover", deDepartamento && areaPropia == null);
            dato.put("equipoHabilitado", OrganizadorCuposService.esCapitan(i)
                    && OrganizadorCuposService.equipoConfirmado(i, porAlumno));
            dato.put("integrantesConfirmados", OrganizadorCuposService.esCapitan(i)
                    ? i.getIntegrantes().stream().filter(id -> {
                        Inscripcion miembro = porAlumno.get(id);
                        return miembro != null && i.getId().equals(miembro.getEquipoId());
                    }).count() : 0L);
            resultado.add(dato);
        }
        resultado.sort(Comparator.comparing(a -> normalizar(String.valueOf(a.get("nombre")))));
        int totalInscritos = resultado.size();
        if (!filtro.isBlank()) {
            resultado.removeIf(a -> !normalizar(String.valueOf(a.get("nombre"))).contains(filtro)
                    && !normalizar(String.valueOf(a.get("correo"))).contains(filtro)
                    && !normalizar(String.valueOf(a.get("nombreEquipo"))).contains(filtro)
                    && !normalizar(String.valueOf(a.get("areaTecsup"))).contains(filtro));
        }
        long equiposRegistrados = inscritos.stream().filter(i -> "inscrita".equals(i.getEstado()))
                .filter(OrganizadorCuposService::esCapitan).count();
        long equiposConfirmados = inscritos.stream().filter(i -> "inscrita".equals(i.getEstado()))
                .filter(OrganizadorCuposService::esCapitan)
                .filter(i -> OrganizadorCuposService.equipoConfirmado(i, porAlumno)).count();
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("actividad", acceso.resumen(actividad));
        respuesta.put("total", resultado.size());
        respuesta.put("totalInscritos", totalInscritos);
        respuesta.put("inscritos", resultado);
        respuesta.put("equiposRegistrados", equiposRegistrados);
        respuesta.put("equiposConfirmados", equiposConfirmados);
        respuesta.put("departamentos", Departamentos.lista());
        respuesta.put("areaEncargada", areaPropia);
        return respuesta;
    }

    /** Inscripción de un equipo por departamento que este organizador puede mover o quitar. */
    private Inscripcion gestionable(Usuario responsable, org.bson.Document actividad, String actividadId, String inscripcionId) {
        if (inscripcionId == null || !inscripcionId.matches("[a-zA-Z0-9_-]{1,100}"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identificador de inscripción inválido");
        Inscripcion i = inscripciones.findById(inscripcionId)
                .filter(x -> actividadId.equals(x.getActividadId()) && "inscrita".equals(x.getEstado()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscripción no encontrada"));
        if (!Departamentos.esDeDepartamento(i))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta inscripción no pertenece a un equipo por departamento");
        if (!acceso.esPrincipal(actividad, responsable)) {
            String area = acceso.areaCoordinador(actividad, responsable);
            Departamentos.Departamento actual = Departamentos.porId(i.getEquipoId());
            if (area == null || actual == null || !area.equals(actual.area()))
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el organizador de ese departamento puede cambiar a este estudiante");
        }
        return i;
    }

    /**
     * Mueve a un estudiante al equipo de otro departamento (respeta el máximo por equipo). Solo el organizador general
     * de la actividad: cada departamento tiene su encargado y uno no puede pasar estudiantes al equipo de otro.
     */
    @PatchMapping("/{inscripcionId}/departamento")
    public Map<String, Object> moverDepartamento(@AuthenticationPrincipal Jwt jwt, @PathVariable String actividadId,
                                                 @PathVariable String inscripcionId, @RequestBody Map<String, Object> body) {
        Usuario responsable = acceso.exigirOrganizador(jwt);
        org.bson.Document actividad = acceso.exigirActividadAsignada(responsable, actividadId);
        if (!acceso.esPrincipal(actividad, responsable))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el organizador general de la actividad puede cambiar a un estudiante de departamento.");
        Inscripcion i = gestionable(responsable, actividad, actividadId, inscripcionId);
        Departamentos.Departamento nuevo = Departamentos.porId(body == null || body.get("departamento") == null
                ? null : String.valueOf(body.get("departamento")));
        if (nuevo == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Elige uno de los cinco departamentos");
        if (!nuevo.id().equals(i.getEquipoId())) {
            Departamentos.exigirLugar(inscripciones.findByActividadId(actividadId), actividad, nuevo, i.getId());
            Departamentos.asignar(i, nuevo, true);
            i = inscripciones.save(i);
        }
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("inscripcionId", i.getId());
        datos.put("departamento", nuevo.id());
        datos.put("departamentoNombre", nuevo.nombre());
        return datos;
    }

    /** Quita a un estudiante de la competencia y devuelve su cupo (organizador general o encargado de su departamento). */
    @DeleteMapping("/{inscripcionId}")
    public Map<String, Object> quitar(@AuthenticationPrincipal Jwt jwt, @PathVariable String actividadId,
                                      @PathVariable String inscripcionId) {
        Usuario responsable = acceso.exigirOrganizador(jwt);
        org.bson.Document actividad = acceso.exigirActividadAsignada(responsable, actividadId);
        Inscripcion i = gestionable(responsable, actividad, actividadId, inscripcionId);
        i.setEstado("cancelada");
        inscripciones.save(i);
        acceso.liberarCupo(actividad);
        return Map.of("quitado", true, "inscripcionId", i.getId());
    }

    /** US-57: bitácora de sustituciones confirmadas; nunca devuelve datos de actividades ajenas. */
    @GetMapping("/historial")
    public Map<String, Object> historial(@AuthenticationPrincipal Jwt jwt, @PathVariable String actividadId) {
        Usuario responsable = acceso.exigirOrganizador(jwt);
        acceso.exigirActividadPropia(responsable, actividadId);
        List<Map<String, Object>> movimientos = new ArrayList<>();
        for (Inscripcion inscripcion : inscripciones.findByActividadId(actividadId)) {
            if (inscripcion.getHistorialReemplazos() == null) continue;
            for (Map<String, Object> cambio : inscripcion.getHistorialReemplazos()) {
                if (cambio == null) continue;
                Map<String, Object> fila = new LinkedHashMap<>();
                fila.put("inscripcionId", inscripcion.getId());
                Object fecha = cambio.get("fecha");
                fila.put("fecha", fecha instanceof java.util.Date d ? d.toInstant().toString()
                        : fecha == null ? "" : String.valueOf(fecha));
                fila.put("estudianteRetirado", nombreDeHistorial(cambio, "nombreRetirado", "estudianteRetiradoId"));
                fila.put("estudianteNuevo", nombreDeHistorial(cambio, "nombreNuevo", "estudianteNuevoId"));
                fila.put("motivo", cambio.get("motivo") == null ? "" : String.valueOf(cambio.get("motivo")));
                fila.put("nombreEquipo", cambio.get("nombreEquipo") == null ? "" : String.valueOf(cambio.get("nombreEquipo")));
                movimientos.add(fila);
            }
        }
        movimientos.sort(Comparator.comparing((Map<String, Object> fila) -> String.valueOf(fila.get("fecha"))).reversed());
        int total = movimientos.size();
        // Un historial extenso no debe saturar el panel; se muestran los últimos 200 movimientos.
        return Map.of("total", total, "historial", movimientos.subList(0, Math.min(total, 200)));
    }

    private String nombreDeHistorial(Map<String, Object> cambio, String claveNombre, String claveId) {
        Object nombreOriginal = cambio.get(claveNombre);
        if (nombreOriginal instanceof String nombre && !nombre.isBlank()) return nombre;
        Object id = cambio.get(claveId);
        if (id == null) return "Estudiante (sin datos)";
        return usuarios.findById(String.valueOf(id)).map(Usuario::getNombre)
                .filter(n -> n != null && !n.isBlank()).orElse("Estudiante (cuenta no disponible)");
    }

    private static String normalizar(String valor) {
        return Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }
}
