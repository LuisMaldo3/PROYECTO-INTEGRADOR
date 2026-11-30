package pe.tecsup.vynk.service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Actividad nueva: cuando administración publica una actividad, llega una notificación a todos los celulares
 * («Nueva actividad», nombre, día, hora, lugar y su portada). Tocarla abre el detalle para inscribirse.
 *
 * Igual que los avisos del campus: cada actividad se reclama de forma atómica (campo «pushNueva»), así sale una sola
 * vez. Las creadas hace más de 24 h, las canceladas y las que ya pasaron se marcan sin enviar (al instalar esto no
 * se notifica todo el catálogo viejo).
 */
@Service
@ConditionalOnProperty(name = "vynk.recordatorios.activo", havingValue = "true", matchIfMissing = true)
public class EnviadorActividadesNuevas {
    private static final Logger log = LoggerFactory.getLogger(EnviadorActividadesNuevas.class);
    static final String TIPO = "actividad_nueva";
    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private static final String[] DIAS = {"lun", "mar", "mié", "jue", "vie", "sáb", "dom"};
    private static final String[] MESES = {"ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"};

    private final MongoTemplate mongo;
    private final EnviadorAvisosCampus avisos;
    private final NotificadorPush push;

    public EnviadorActividadesNuevas(MongoTemplate mongo, EnviadorAvisosCampus avisos, NotificadorPush push) {
        this.mongo = mongo;
        this.avisos = avisos;
        this.push = push;
    }

    @Scheduled(fixedDelayString = "${vynk.avisos.intervalo-ms:5000}",
            initialDelayString = "${vynk.recordatorios.retraso-inicial-ms:20000}")
    public void revisar() {
        try {
            int enviadas = enviarPendientes(Instant.now());
            if (enviadas > 0) log.info("Actividades nuevas: {} notificadas", enviadas);
        } catch (RuntimeException e) {
            log.error("No se pudo completar el ciclo de actividades nuevas: {}", e.toString());
        }
    }

    public int enviarPendientes(Instant ahora) {
        if (!push.disponible()) return 0;
        Date fecha = Date.from(ahora);
        Query pendientes = new Query(Criteria.where("pushNueva").exists(false));
        pendientes.limit(50);
        int enviadas = 0;
        for (Document act : mongo.find(pendientes, Document.class, "actividades")) {
            Object id = act.get("_id");
            Instant creada = EnviadorAvisosCampus.instante(act.get("creadaEn"));
            boolean omitir = creada == null || creada.isBefore(ahora.minus(EnviadorAvisosCampus.RECIENTE))
                    || "cancelada".equals(act.get("estado")) || yaPaso(act.get("fecha"), ahora);
            Document reclamada = mongo.findAndModify(
                    new Query(new Criteria().andOperator(Criteria.where("_id").is(id), Criteria.where("pushNueva").exists(false))),
                    new Update().set("pushNueva", omitir ? "omitido" : "enviado").set("pushNuevaEn", fecha),
                    Document.class, "actividades");
            if (reclamada == null || omitir) continue;
            if (avisos.entregarATodos(datos(act)) > 0) enviadas++;
        }
        return enviadas;
    }

    Map<String, String> datos(Document act) {
        Map<String, String> d = new LinkedHashMap<>();
        d.put("tipo", TIPO);
        d.put("actividadId", String.valueOf(act.get("_id")));
        d.put("titulo", recortar(texto(act.get("nombre")), 110));
        d.put("categoria", nombreDe("categorias", act.get("categoriaId")));
        d.put("cuerpo", cuando(texto(act.get("fecha")), texto(act.get("horaInicio")), texto(act.get("horaFin")),
                nombreDe("ubicaciones", act.get("ubicacionId"))));
        d.put("imagen", EnviadorAvisosCampus.imagen(act.get("portada")));
        return d;
    }

    /** «dom 29 nov · 16:00 – 17:30 · Cancha B» (lo que falte se omite). */
    static String cuando(String fecha, String inicio, String fin, String lugar) {
        StringBuilder t = new StringBuilder();
        try {
            LocalDate f = LocalDate.parse(fecha);
            t.append(DIAS[f.getDayOfWeek().getValue() - 1]).append(' ').append(f.getDayOfMonth()).append(' ')
                    .append(MESES[f.getMonthValue() - 1]);
        } catch (RuntimeException e) { /* sin fecha válida */ }
        if (!inicio.isBlank()) t.append(t.length() > 0 ? " · " : "").append(inicio).append(fin.isBlank() ? "" : " – " + fin);
        if (!lugar.isBlank()) t.append(t.length() > 0 ? " · " : "").append(lugar);
        return t.length() > 0 ? t.toString() : "Toca para ver los detalles e inscribirte.";
    }

    private static boolean yaPaso(Object fecha, Instant ahora) {
        try { return LocalDate.parse(String.valueOf(fecha)).isBefore(LocalDate.ofInstant(ahora, LIMA)); }
        catch (RuntimeException e) { return false; }
    }

    private String nombreDe(String coleccion, Object id) {
        if (id == null) return "";
        Document doc = mongo.findById(id, Document.class, coleccion);
        return doc == null ? "" : texto(doc.get("nombre"));
    }

    private static String texto(Object v) { return v == null ? "" : String.valueOf(v).trim(); }
    private static String recortar(String t, int max) { return t.length() <= max ? t : t.substring(0, max); }
}
