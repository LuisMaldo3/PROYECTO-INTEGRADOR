package pe.tecsup.vynk.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.web.server.ResponseStatusException;
import pe.tecsup.vynk.model.Roles;
import pe.tecsup.vynk.model.Usuario;
import pe.tecsup.vynk.repository.UsuarioRepository;

/** Identidad y autorización CENTRALIZADA: nunca se acepta organizadorId enviado por el cliente. */
@Service
public class OrganizadorAccessService {
    public static final List<String> AREAS = List.of("Gestión y Producción", "Tecnología Digital",
            "Minería y Procesos Químicos", "Electricidad y Electrónica", "Mecánica");
    private final MongoTemplate mongo;
    private final UsuarioRepository usuarios;

    public OrganizadorAccessService(MongoTemplate mongo, UsuarioRepository usuarios) {
        this.mongo = mongo;
        this.usuarios = usuarios;
    }

    public Usuario exigirOrganizador(Jwt jwt) {
        if (jwt == null || jwt.getSubject() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Inicia sesión");
        }
        Usuario usuario = usuarios.findById(jwt.getSubject())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
        if (!usuario.isActivo() || !Roles.ORGANIZADOR.equalsIgnoreCase(usuario.getRol())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo un organizador activo puede acceder");
        }
        return usuario;
    }

    public List<Document> misActividades(Usuario organizador) {
        List<Criteria> asignaciones = new java.util.ArrayList<>();
        asignaciones.add(Criteria.where("organizadorId").is(organizador.getId()));
        asignaciones.add(Criteria.where("organizador.id").is(organizador.getId()));
        for (String area : AREAS) {
            asignaciones.add(Criteria.where("encargadosPorArea." + area).is(organizador.getId()));
            // El panel (Django) guarda cada encargado como {id, nombre}: también se busca por su id.
            asignaciones.add(Criteria.where("encargadosPorArea." + area + ".id").is(organizador.getId()));
        }
        List<Document> docs = mongo.find(new Query(new Criteria().orOperator(
                asignaciones.toArray(Criteria[]::new))), Document.class, "actividades");
        docs.sort(Comparator.comparing((Document d) -> texto(d.get("fecha")))
                .thenComparing(d -> texto(d.get("horaInicio")))
                .thenComparing(d -> texto(d.get("nombre"))));
        return docs;
    }

    public Document exigirActividadPropia(Usuario organizador, String actividadId) {
        if (actividadId == null || !actividadId.matches("[a-fA-F0-9]{24}|[a-zA-Z0-9_-]{1,100}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identificador de actividad inválido");
        }
        Object id = ObjectId.isValid(actividadId) ? new ObjectId(actividadId) : actividadId;
        Document doc = mongo.findOne(new Query(Criteria.where("_id").is(id)), Document.class, "actividades");
        if (doc == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Actividad no encontrada");
        Object propietario = doc.get("organizadorId");
        if (propietario == null && doc.get("organizador") instanceof Map<?, ?> datos) {
            propietario = datos.get("id");
        }
        if (!organizador.getId().equals(texto(propietario))) {
            // No filtrar datos de actividades ajenas ni revelar si existen.
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Actividad no encontrada");
        }
        return doc;
    }

    public boolean esPrincipal(Document actividad, Usuario usuario) {
        Object id = actividad.get("organizadorId");
        if (id == null && actividad.get("organizador") instanceof Map<?, ?> datos) id = datos.get("id");
        return usuario.getId().equals(texto(id));
    }

    public String areaCoordinador(Document actividad, Usuario usuario) {
        if (!(actividad.get("encargadosPorArea") instanceof Map<?, ?> asignaciones)) return null;
        for (String area : AREAS) {
            Object encargado = asignaciones.get(area);
            // El panel guarda {id, nombre}; versiones anteriores guardaban solo el id.
            Object id = encargado instanceof Map<?, ?> datos ? datos.get("id") : encargado;
            if (usuario.getId().equals(texto(id))) return area;
        }
        return null;
    }

    /** Exige titularidad o asignación a una de las cinco áreas institucionales. */
    public Document exigirActividadAsignada(Usuario usuario, String actividadId) {
        if (actividadId == null || !actividadId.matches("[a-fA-F0-9]{24}|[a-zA-Z0-9_-]{1,100}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identificador de actividad inválido");
        }
        Object id = ObjectId.isValid(actividadId) ? new ObjectId(actividadId) : actividadId;
        Document doc = mongo.findOne(new Query(Criteria.where("_id").is(id)), Document.class, "actividades");
        if (doc == null || (!esPrincipal(doc, usuario) && areaCoordinador(doc, usuario) == null)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Actividad no encontrada");
        }
        return doc;
    }

    /** Devuelve un cupo a la actividad (cuando el organizador quita a un inscrito). Nunca baja de cero. */
    public void liberarCupo(Document actividad) {
        mongo.updateFirst(new Query(new Criteria().andOperator(Criteria.where("_id").is(actividad.get("_id")),
                        Criteria.where("participantesInscritos").gt(0))),
                new Update().inc("participantesInscritos", -1), "actividades");
    }

    public Map<String, Object> resumen(Document doc) {
        Map<String, Object> a = new LinkedHashMap<>();
        a.put("id", texto(doc.get("_id")));
        for (String campo : List.of("nombre", "descripcion", "fecha", "horaInicio", "horaFin", "estado", "categoriaId", "ubicacionId", "maximoParticipantes", "tipoActividad", "modalidad", "maxIntegrantesEquipo", "reglasCompetencia", "puntosPorPuesto", "areaTecsup", "encargadosPorArea")) {
            a.put(campo, doc.get(campo));
        }
        a.put("unidadCupo", "competencia".equals(doc.get("tipoActividad")) && "equipos".equals(doc.get("modalidad")) ? "equipos" : "estudiantes");
        a.put("participantesInscritos", doc.get("participantesInscritos") instanceof Number n ? n.intValue() : 0);
        return a;
    }

    private static String texto(Object o) { return o == null ? "" : String.valueOf(o); }
}
