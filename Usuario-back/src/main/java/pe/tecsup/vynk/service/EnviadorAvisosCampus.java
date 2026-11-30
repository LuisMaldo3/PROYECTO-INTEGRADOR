package pe.tecsup.vynk.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
import pe.tecsup.vynk.model.DispositivoMovil;
import pe.tecsup.vynk.repository.DispositivoMovilRepository;

/**
 * Avisos del campus: cuando administración publica un aviso (o llega la hora de uno programado), se envía una
 * notificación a todos los celulares con la app. La app ya sabe mostrarla (tipo «aviso_campus») y la marca como vista
 * para que su revisión periódica no la repita.
 *
 * Cada aviso se reclama de forma atómica (campo «pushCampus»): sale una sola vez aunque haya dos servidores.
 * Los avisos con más de 24 h se marcan sin enviar, para no llenar los celulares con avisos viejos.
 * Sin credenciales de Firebase no hace nada (los avisos igual llegan por la revisión local de la app).
 */
@Service
@ConditionalOnProperty(name = "vynk.recordatorios.activo", havingValue = "true", matchIfMissing = true)
public class EnviadorAvisosCampus {
    private static final Logger log = LoggerFactory.getLogger(EnviadorAvisosCampus.class);
    static final String TIPO = "aviso_campus";
    static final String COLECCION = "avisos";
    static final Duration RECIENTE = Duration.ofHours(24);
    private static final Duration VIDA = Duration.ofDays(2);

    private final MongoTemplate mongo;
    private final DispositivoMovilRepository dispositivos;
    private final NotificadorPush push;

    public EnviadorAvisosCampus(MongoTemplate mongo, DispositivoMovilRepository dispositivos, NotificadorPush push) {
        this.mongo = mongo;
        this.dispositivos = dispositivos;
        this.push = push;
    }

    // Cada 5 s (no cada minuto como los recordatorios): un aviso publicado llega al celular casi al instante.
    // Sin Firebase configurado, revisar() sale sin consultar MongoDB, así que no cuesta nada.
    @Scheduled(fixedDelayString = "${vynk.avisos.intervalo-ms:5000}",
            initialDelayString = "${vynk.recordatorios.retraso-inicial-ms:20000}")
    public void revisar() {
        try {
            int enviados = enviarPendientes(Instant.now());
            if (enviados > 0) log.info("Avisos del campus: {} notificados", enviados);
        } catch (RuntimeException e) {
            log.error("No se pudo completar el ciclo de avisos del campus: {}", e.toString());
        }
    }

    /** Devuelve cuántos avisos se notificaron. */
    public int enviarPendientes(Instant ahora) {
        if (!push.disponible()) return 0;
        Date fecha = Date.from(ahora);
        // Los programados cuya hora ya llegó pasan a publicados (la misma transición que hace la lista de avisos).
        mongo.updateMulti(new Query(new Criteria().andOperator(
                        Criteria.where("estado").is("programado"), Criteria.where("publicarEn").lte(fecha))),
                new Update().set("estado", "publicado").set("publicadoEn", fecha), COLECCION);

        Query pendientes = new Query(new Criteria().andOperator(
                new Criteria().orOperator(Criteria.where("estado").is("publicado"), Criteria.where("estado").exists(false)),
                Criteria.where("pushCampus").exists(false)));
        pendientes.limit(50);
        int enviados = 0;
        for (Document aviso : mongo.find(pendientes, Document.class, COLECCION)) {
            Object id = aviso.get("_id");
            Instant publicado = instante(aviso.getOrDefault("publicadoEn", aviso.get("creadoEn")));
            boolean viejo = publicado == null || publicado.isBefore(ahora.minus(RECIENTE));
            // Reclamo atómico: si otra ejecución ya lo tomó, devuelve null y se salta.
            Document reclamado = mongo.findAndModify(
                    new Query(new Criteria().andOperator(Criteria.where("_id").is(id), Criteria.where("pushCampus").exists(false))),
                    new Update().set("pushCampus", viejo ? "omitido" : "enviado").set("pushCampusEn", fecha),
                    Document.class, COLECCION);
            if (reclamado == null || viejo) continue;
            if (entregarATodos(datos(aviso)) > 0) enviados++;
        }
        return enviados;
    }

    /** Lo que recibe la app: igual a lo que lee leerAvisoCampus() en Android. */
    static Map<String, String> datos(Document aviso) {
        Map<String, String> d = new LinkedHashMap<>();
        d.put("tipo", TIPO);
        d.put("avisoId", String.valueOf(aviso.get("_id")));
        d.put("titulo", recortar(texto(aviso.get("titulo")), 110));
        d.put("cuerpo", recortar(texto(aviso.get("mensaje")), 400));
        Instant publicado = instante(aviso.getOrDefault("publicadoEn", aviso.get("creadoEn")));
        d.put("publicadoEn", publicado == null ? "" : publicado.toString());
        d.put("imagen", imagen(aviso.get("portada")));
        return d;
    }

    /**
     * Imagen para la notificación desplegada: el id del archivo (24 hex; la app arma la dirección pública
     * /api/portadas/archivo/{id}) o una dirección https. Vacío si no tiene portada.
     */
    static String imagen(Object portada) {
        if (!(portada instanceof Map<?, ?> p)) return "";
        Object archivo = p.get("archivoId");
        if (archivo != null && String.valueOf(archivo).matches("[a-fA-F0-9]{24}")) return String.valueOf(archivo);
        Object url = p.get("url");
        String u = url == null ? "" : String.valueOf(url);
        if (u.startsWith("/api/portadas/archivo/")) return u.substring("/api/portadas/archivo/".length());
        return u.startsWith("https://") ? u : "";
    }

    int entregarATodos(Map<String, String> datos) {
        List<DispositivoMovil> celulares = dispositivos.findAll();
        Set<String> tokens = new LinkedHashSet<>();
        for (DispositivoMovil c : celulares) if (c.getToken() != null && !c.getToken().isBlank()) tokens.add(c.getToken());
        int entregados = 0;
        for (String token : tokens) {
            switch (push.enviar(token, datos, VIDA)) {
                case ENVIADO -> entregados++;
                case TOKEN_INVALIDO -> dispositivos.deleteByToken(token);
                case ERROR_TEMPORAL, ERROR_PERMANENTE -> { /* la revisión local de la app lo mostrará igual */ }
            }
        }
        return entregados;
    }

    static Instant instante(Object valor) {
        if (valor instanceof Date d) return d.toInstant();
        if (valor instanceof Instant i) return i;
        if (valor == null) return null;
        try { return Instant.parse(String.valueOf(valor)); }
        catch (RuntimeException e) { return null; }
    }

    private static String texto(Object valor) {
        return valor == null ? "" : String.valueOf(valor).trim();
    }

    private static String recortar(String texto, int maximo) {
        return texto.length() <= maximo ? texto : texto.substring(0, maximo);
    }
}
