package pe.tecsup.vynk.service;

import java.text.Normalizer;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Relaciona cada interés del estudiante con las palabras con que los organizadores suelen nombrar sus actividades.
 *
 * Antes el interés se buscaba literal: «deportes» no coincidía con una actividad llamada «Fútbol», y por eso un evento
 * recién publicado no aparecía en «Para ti» aunque fuera justo de los intereses del alumno. Aquí cada interés tiene su
 * familia de palabras (sin tildes, en minúsculas). Las palabras cortas se buscan como palabra completa («ia» no es
 * «industria»); las frases y palabras largas, como parte del texto («futbol» encuentra «futbolito»).
 */
public final class TemasInteres {
    private TemasInteres() {}

    static final Map<String, List<String>> PALABRAS = Map.ofEntries(
            // Intereses de las 7 categorías de la T&C Week (deportes, conferencias, concursos, musica, arte,
            // tecnologia, cultura). Los demás se quedan para estudiantes que eligieron intereses antiguos.
            Map.entry("conferencias", List.of("conferencia", "conferencias", "charla", "charlas", "ponencia",
                    "ponente", "ponentes", "taller", "talleres", "webinar", "seminario", "panel", "foro", "conversatorio",
                    "tec talk", "masterclass", "capacitacion", "workshop")),
            Map.entry("arte", List.of("arte", "artes", "artistico", "artistica", "creatividad", "creativo", "creativa",
                    "pintura", "dibujo", "ilustracion", "fotografia", "fotografico", "diseno", "mural", "muralismo",
                    "escultura", "manualidades", "origami", "caricatura", "cortometraje", "animacion", "cosplay")),
            Map.entry("cultura", List.of("cultura", "cultural", "culturales", "recreacion", "recreativo", "recreativa",
                    "teatro", "obra", "cuentacuentos", "feria", "kermes", "tradicion", "tradiciones", "folklore",
                    "danzas tipicas", "gastronomia", "comida", "cine", "pelicula", "juegos de mesa", "gymkana",
                    "gincana", "yincana", "integracion", "literatura", "libro", "libros")),
            Map.entry("teatro", List.of("teatro", "teatral", "obra", "escenica", "escenicas", "cuentacuentos",
                    "actuacion", "improvisacion", "stand up", "comedia", "clown", "titeres")),
            Map.entry("musica", List.of("musica", "musical", "concierto", "banda", "canto", "cantante", "orquesta",
                    "coro", "dj", "rock", "rap", "guitarra", "piano", "festival musical", "talento", "talentos",
                    "karaoke", "karaduo", "freestyle", "baile", "danza", "coreografia", "show")),
            Map.entry("danza", List.of("danza", "danzas", "baile", "bailes", "bailar", "coreografia", "marinera",
                    "salsa", "huayno", "kpop", "k pop", "caporales", "tinkus")),
            Map.entry("libros", List.of("libro", "libros", "literatura", "lectura", "autor", "autores", "poesia",
                    "escritura", "novela", "cuento", "cuentos", "feria del libro")),
            Map.entry("tecnologia", List.of("tecnologia", "tecnologica", "tecnologico", "innovacion",
                    "software", "programacion", "hackaton", "hackathon", "robotica", "robot", "arduino", "electronica",
                    "ciberseguridad", "cloud", "iot", "tec talk", "charla tec", "desarrollo web",
                    "videojuego", "videojuegos", "gamer", "gaming", "esports", "e sports", "fifa", "valorant",
                    "free fire", "inteligencia artificial", "machine learning", "impresion 3d", "drones")),
            Map.entry("ia", List.of("ia", "inteligencia artificial", "machine learning", "ciencia de datos",
                    "chatgpt", "gemini", "deep learning", "redes neuronales")),
            Map.entry("emprendimiento", List.of("emprendimiento", "emprender", "emprendedor", "emprendedores",
                    "negocio", "negocios", "startup", "pitch", "marketing", "finanzas", "liderazgo")),
            Map.entry("videojuegos", List.of("videojuego", "videojuegos", "gamer", "gaming", "esports", "e sports",
                    "fifa", "lol", "valorant", "free fire", "dota", "consola", "smash")),
            Map.entry("deportes", List.of("deporte", "deportes", "deportivo", "deportiva", "deportivas", "futbol",
                    "fulbito", "futsal", "voley", "voleibol", "basquet", "basket", "baloncesto", "ajedrez", "atletismo",
                    "natacion", "gymkana", "gincana", "yincana", "maraton", "tenis", "ping pong",
                    "frontón", "fronton", "ciclismo", "crossfit", "karate", "taekwondo", "boxeo", "olimpiada",
                    "olimpiadas", "cancha")),
            Map.entry("gastronomia", List.of("gastronomia", "gastronomica", "comida", "comidas", "cocina", "chef",
                    "postre", "postres", "reposteria", "platos", "ceviche", "bebidas", "degustacion", "feria gastronomica")),
            Map.entry("concursos", List.of("concurso", "concursos", "academico", "academica", "academicos",
                    "olimpiada", "olimpiadas", "trivia", "quiz", "rally", "certamen", "reto", "retos", "challenge",
                    "debate", "oratoria", "matematica", "matematicas", "fisica", "quimica", "ortografia",
                    "proyecto", "proyectos", "hackathon", "hackaton", "puntaje"))
    );

    /** Texto plano de la actividad donde se buscan los temas: nombre, descripción, categoría y área. */
    public static String textoDe(Map<String, Object> actividad) {
        if (actividad == null) return "";
        // Sin el área: «Tecnología Digital» o «Electricidad y Electrónica» harían que todo pareciera de tecnología.
        return plano(actividad.get("nombre") + " " + actividad.get("descripcion") + " " + actividad.get("categoriaId")
                + " " + actividad.get("categoria"));
    }

    /**
     * Nombre de cada interés del catálogo (id → nombre). Los intereses creados a mano en la base (por ejemplo
     * «Futbol [Demo]» con un id cualquiera) solo se pueden relacionar por su nombre, así que InteresesService lo
     * registra aquí cada vez que lee el catálogo.
     */
    private static final Map<String, String> NOMBRES = new ConcurrentHashMap<>();

    public static void registrarNombre(String id, String nombre) {
        if (id != null && !id.isBlank() && nombre != null && !nombre.isBlank()) NOMBRES.put(id, nombre);
    }

    /** Nombre legible del interés sin la marca «[Demo]» (null si no está registrado). */
    public static String nombreDe(String id) {
        String nombre = id == null ? null : NOMBRES.get(id);
        return nombre == null ? null : nombre.replaceAll("(?i)\\s*\\[?\\bdemo\\b\\]?\\s*", " ").strip();
    }

    /** «Futbol [Demo]» → «futbol»; «programacion-demo» → «programacion». */
    static String clave(String texto) {
        return (" " + plano(texto) + " ").replace(" demo ", " ").strip();
    }

    /** Familia de palabras de una clave: la suya, o la del tema que la contiene («futbol» → deportes). */
    static List<String> familia(String clave) {
        if (PALABRAS.containsKey(clave)) return PALABRAS.get(clave);
        for (var e : PALABRAS.entrySet())
            for (String palabra : e.getValue()) if (plano(palabra).equals(clave)) return e.getValue();
        return List.of();
    }

    /** Si la actividad (ya en texto plano) trata del interés [id]: por su id, su nombre o las palabras de su tema. */
    public static boolean coincide(String textoPlano, String id) {
        if (id == null || id.isBlank() || textoPlano == null || textoPlano.isBlank()) return false;
        Set<String> claves = new LinkedHashSet<>();
        claves.add(clave(id));
        if (NOMBRES.containsKey(id)) claves.add(clave(NOMBRES.get(id)));
        for (String c : claves) {
            if (c.isBlank()) continue;
            if (contiene(textoPlano, c)) return true;
            for (String palabra : familia(c)) if (contiene(textoPlano, plano(palabra))) return true;
        }
        return false;
    }

    /** Cuántos de los intereses del estudiante toca la actividad (para ordenar «Para ti»). */
    public static int afinidad(Map<String, Object> actividad, List<String> intereses) {
        if (intereses == null || intereses.isEmpty()) return 0;
        String texto = textoDe(actividad);
        int total = 0;
        for (String id : intereses) if (coincide(texto, id)) total++;
        return total;
    }

    private static boolean contiene(String texto, String buscado) {
        if (buscado.isBlank()) return false;
        // Palabra completa siempre; dentro de otra palabra solo si es larga (evita «ia» en «industria»).
        return (" " + texto + " ").contains(" " + buscado + " ") || (buscado.length() >= 5 && texto.contains(buscado));
    }

    public static String plano(String s) {
        String sinTildes = Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase(Locale.ROOT).replace("null", " ").replaceAll("[^a-z0-9]+", " ").strip();
    }
}
