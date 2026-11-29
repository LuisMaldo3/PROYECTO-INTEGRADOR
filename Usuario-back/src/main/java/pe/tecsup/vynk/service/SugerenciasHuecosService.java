package pe.tecsup.vynk.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import pe.tecsup.vynk.model.DisponibilidadSemanal.BloqueOcupado;
import pe.tecsup.vynk.model.Inscripcion;

/** El cálculo de huecos se ejecuta en Java; Gemini solo ordena IDs previamente filtrados. */
@Service
public class SugerenciasHuecosService {
    private final ContextoAgendaSugeridaService contexto;
    private final DisponibilidadService disponibilidad;
    private final GeminiAgendaSugeridaService gemini;
    private final DescartesRecomendacionesService descartes;
    public SugerenciasHuecosService(ContextoAgendaSugeridaService contexto, DisponibilidadService disponibilidad,
                                  GeminiAgendaSugeridaService gemini, DescartesRecomendacionesService descartes) {
        this.contexto = contexto; this.disponibilidad = disponibilidad; this.gemini = gemini;
        this.descartes = descartes;
    }
    public record Franja(LocalTime inicio, LocalTime fin) {}
    private static final LocalTime ABRE = LocalTime.of(8, 0), CIERRA = LocalTime.of(21, 0);
    /** Cuántas sugerencias muestra «Para ti» como máximo. */
    static final int MAXIMO = 6;
    private static final Set<String> AREAS_TECSUP = Set.of("Gestión y Producción", "Tecnología Digital",
            "Minería y Procesos Químicos", "Electricidad y Electrónica", "Mecánica");

    /** US-20: nunca recomendar una competencia cancelada, llena o ajena a las cinco áreas. */
    public static boolean competenciaDisponible(Map<String, Object> actividad) {
        String estado = String.valueOf(actividad.getOrDefault("estado", "programada"));
        if (Set.of("cancelada", "finalizada", "inactiva").contains(estado.toLowerCase())) return false;
        Object cupos = actividad.get("cuposDisponibles");
        if (cupos instanceof Number numero && numero.intValue() <= 0) return false;
        String area = String.valueOf(actividad.getOrDefault("areaTecsup", "")).trim();
        return area.isEmpty() || "null".equals(area) || AREAS_TECSUP.contains(area);
    }
    public static List<Franja> huecos(LocalDate fecha, List<BloqueOcupado> clases, List<Inscripcion> inscripciones) {
        List<Franja> ocupadas = new ArrayList<>();
        int dia = fecha.getDayOfWeek().getValue();
        for (var b : clases) if (b.dia() == dia) {
            try {
                var ini = LocalTime.parse(b.inicio());
                var fin = LocalTime.parse(b.fin());
                if (ini.isBefore(fin)) ocupadas.add(new Franja(ini, fin));
            } catch (RuntimeException ignored) { /* Bloque no válido: no inventar horas. */ }
        }
        for (var i : inscripciones) if (fecha.toString().equals(i.getFecha())
                && !"cancelada".equalsIgnoreCase(i.getEstado())
                && !"cancelado".equalsIgnoreCase(i.getEstado())) {
            try {
                var ini = LocalTime.parse(i.getHoraInicio());
                var fin = LocalTime.parse(i.getHoraFin());
                if (ini.isBefore(fin)) ocupadas.add(new Franja(ini, fin));
            } catch (RuntimeException ignored) { /* Horas inválidas en inscripción. */ }
        }
        ocupadas.sort(Comparator.comparing(Franja::inicio));
        List<Franja> libres = new ArrayList<>();
        LocalTime actual = ABRE;
        for (Franja o : ocupadas) {
            if (o.inicio().isAfter(actual)) libres.add(new Franja(actual, o.inicio().isBefore(CIERRA) ? o.inicio() : CIERRA));
            if (o.fin().isAfter(actual)) actual = o.fin();
            if (!actual.isBefore(CIERRA)) break;
        }
        if (actual.isBefore(CIERRA)) libres.add(new Franja(actual, CIERRA));
        return libres.stream().filter(f -> f.inicio().isBefore(f.fin())).toList();
    }
    public static boolean cabe(Map<String, Object> a, List<Franja> huecos) {
        try {
            LocalTime ini = LocalTime.parse(String.valueOf(a.get("horaInicio")));
            LocalTime fin = LocalTime.parse(String.valueOf(a.get("horaFin")));
            return ini.isBefore(fin) && huecos.stream().anyMatch(h -> !ini.isBefore(h.inicio()) && !fin.isAfter(h.fin()));
        } catch (RuntimeException e) { return false; }
    }
    /** Las actividades válidas caben enteras en una franja libre del día correspondiente. */
    public static List<Map<String, Object>> filtrarCompatibles(List<Map<String, Object>> candidatas,
                                      List<BloqueOcupado> clases, List<Inscripcion> inscripciones) {
        Map<LocalDate, List<Franja>> huecosPorDia = new HashMap<>();
        List<Map<String, Object>> resultado = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (var actividad : candidatas) {
            if (!competenciaDisponible(actividad)) continue;
            try {
                String id = String.valueOf(actividad.get("id"));
                var fecha = LocalDate.parse(String.valueOf(actividad.get("fecha")));
                var disponibles = huecosPorDia.computeIfAbsent(fecha, d -> huecos(d, clases, inscripciones));
                if (!"null".equals(id) && ids.add(id) && cabe(actividad, disponibles)) resultado.add(actividad);
            } catch (RuntimeException ignored) { /* Fecha inválida: no recomendar. */ }
        }
        return resultado;
    }

    public Map<String, Object> generar(String usuario) {
        var configuracion = disponibilidad.obtener(usuario);
        if (!configuracion.isConfirmado()) return Map.of("configurado", false, "origen", "sin_horario", "aviso", "Sube tu horario y confirma las horas detectadas para recibir recomendaciones.", "actividades", List.of(), "huecos", List.of());
        var datos = contexto.reunir(usuario);
        List<BloqueOcupado> clases = configuracion.getBloques() == null ? List.of() : configuracion.getBloques();
        Map<LocalDate, List<Franja>> porFecha = new LinkedHashMap<>();
        // Excluir ANTES de ordenar con IA y antes de completar alternativas por reglas.
        List<Map<String, Object>> elegibles = filtrarCompatibles(
                DescartesRecomendacionesService.excluir(datos.disponibles(), descartes.idsDescartados(usuario)),
                clases, datos.inscritas());
        for (var a : elegibles) {
            var fecha = LocalDate.parse(String.valueOf(a.get("fecha")));
            porFecha.computeIfAbsent(fecha, d -> huecos(d, clases, datos.inscritas()));
        }
        var ocupadas = datos.inscritas().stream().map(i -> Map.of("fecha", String.valueOf(i.getFecha()), "inicio", String.valueOf(i.getHoraInicio()), "fin", String.valueOf(i.getHoraFin()))).toList();
        var selecciones = gemini.elegir(datos.intereses(), elegibles, ocupadas);
        Map<String, Map<String, Object>> porId = elegibles.stream().collect(Collectors.toMap(a -> String.valueOf(a.get("id")), a -> a, (a,b)->a));
        List<Map<String, Object>> prioridad = new ArrayList<>();
        Map<String, String> motivos = new HashMap<>();
        for (var eleccion : selecciones) {
            var actividad = porId.get(eleccion.id());
            if (actividad != null) { prioridad.add(actividad); motivos.put(eleccion.id(), eleccion.motivo()); }
        }
        boolean usaIa = !prioridad.isEmpty();
        // Completar la selección de Gemini con opciones compatibles si devolvió pocos IDs.
        // La validación final es determinista y descarta cruces entre sugerencias.
        Set<String> seleccionadas = new HashSet<>();
        prioridad.forEach(a -> seleccionadas.add(String.valueOf(a.get("id"))));
        elegibles.stream().sorted(Comparator
            .<Map<String, Object>>comparingInt(a -> -AgendaSugeridaService.relevancia(a, datos.intereses()))
            .thenComparing(a -> String.valueOf(a.get("fecha")))
            .thenComparing(a -> String.valueOf(a.get("horaInicio"))))
            .filter(a -> seleccionadas.add(String.valueOf(a.get("id"))))
            .forEach(prioridad::add);
        var elegidas = AgendaSugeridaService.sinCruces(datos.inscritas(), prioridad, motivos, MAXIMO);
        List<Map<String, Object>> salida = new ArrayList<>();
        for (var a : elegidas) {
            var fecha = LocalDate.parse(String.valueOf(a.get("fecha")));
            var ini = LocalTime.parse(String.valueOf(a.get("horaInicio")));
            var fin = LocalTime.parse(String.valueOf(a.get("horaFin")));
            var hueco = porFecha.get(fecha).stream().filter(h -> !ini.isBefore(h.inicio()) && !fin.isAfter(h.fin())).findFirst().orElseThrow();
            var item = new LinkedHashMap<>(a);
            item.put("huecoInicio", hueco.inicio().toString());
            item.put("huecoFin", hueco.fin().toString());
            // Solo el backend emite este certificado tras comprobar todos los cruces.
            item.put("cabeEnHorario", true);
            item.put("motivo", MotivosHorarioService.explicacion(item, datos.intereses(), fecha,
                    hueco.inicio(), hueco.fin()));
            item.put("motivoHorario", MotivosHorarioService.detalle(hueco.inicio(), hueco.fin()));
            salida.add(item);
        }
        // «Para ti» no debe esconder lo que coincide con tus intereses: si una actividad de tus temas no cabe entera en
        // tus horas libres (choca con una clase o termina después de las 21:00), igual se muestra, DESPUÉS de las que
        // sí caben y marcada para que revises si puedes ir. Nunca se propone una que choque con tus inscripciones.
        if (salida.size() < MAXIMO) {
            Set<String> yaEstan = new HashSet<>();
            salida.forEach(a -> yaEstan.add(String.valueOf(a.get("id"))));
            List<Map<String, Object>> deInteres = DescartesRecomendacionesService.excluir(datos.disponibles(),
                            descartes.idsDescartados(usuario)).stream()
                    .filter(SugerenciasHuecosService::competenciaDisponible)
                    .filter(a -> !yaEstan.contains(String.valueOf(a.get("id"))))
                    .filter(a -> TemasInteres.afinidad(a, datos.intereses()) > 0)
                    .sorted(Comparator.<Map<String, Object>>comparingInt(a -> -TemasInteres.afinidad(a, datos.intereses()))
                            .thenComparing(a -> String.valueOf(a.get("fecha")))
                            .thenComparing(a -> String.valueOf(a.get("horaInicio"))))
                    .toList();
            // Todas las de tus intereses se muestran, aunque se crucen entre sí o con algo en lo que ya estás
            // inscrito: el estudiante decide. El sello «Revisa tu horario» y el motivo dicen por qué.
            for (var a : deInteres) {
                if (salida.size() >= MAXIMO) break;
                boolean chocaConInscripcion = AgendaSugeridaService.sinCruces(datos.inscritas(), List.of(a), motivos, 1).isEmpty();
                var item = fueraDeHorasLibres(a, datos.intereses());
                if (chocaConInscripcion) item.put("motivoHorario", "Se cruza con una actividad en la que ya estás inscrito.");
                else if (!filtrarCompatibles(List.of(a), clases, datos.inscritas()).isEmpty()) {
                    // Cabe en tus horas libres; solo se cruza con otra sugerencia de esta lista.
                    String tema = RecomendacionesAppService.interesCoincidente(a, datos.intereses());
                    item.put("motivo", "Es de tu interés" + (tema == null ? "" : " en " + tema)
                            + " y cabe en tus horas libres, pero se cruza con otra sugerencia: elige la que prefieras.");
                    item.put("motivoHorario", "Se cruza con otra sugerencia de esta lista.");
                }
                salida.add(item);
            }
        }
        // Sin nada de tus temas ni en tus horas libres: «Para ti» no queda en blanco si hay actividades publicadas.
        // Se muestran las próximas que no chocan con tus inscripciones, avisando que no son de tus intereses.
        if (salida.isEmpty()) {
            List<Map<String, Object>> proximas = DescartesRecomendacionesService.excluir(datos.disponibles(),
                            descartes.idsDescartados(usuario)).stream()
                    .filter(SugerenciasHuecosService::competenciaDisponible)
                    .sorted(Comparator.<Map<String, Object>, String>comparing(a -> String.valueOf(a.get("fecha")))
                            .thenComparing(a -> String.valueOf(a.get("horaInicio"))))
                    .toList();
            for (var a : AgendaSugeridaService.sinCruces(datos.inscritas(), proximas, motivos, MAXIMO))
                salida.add(proximaSinInteres(a));
        }
        List<Map<String, Object>> ocultas = explicarOcultas(datos, salida, descartes.idsDescartados(usuario));
        List<Map<String, String>> intervalos = new ArrayList<>();
        porFecha.entrySet().stream().sorted(Map.Entry.comparingByKey()).limit(25).forEach(ent -> {
            for (Franja h : ent.getValue()) if (intervalos.size() < 70)
                intervalos.add(Map.of("fecha", ent.getKey().toString(), "inicio", h.inicio().toString(), "fin", h.fin().toString()));
        });
        boolean algunaIa = usaIa && salida.stream().anyMatch(a -> motivos.containsKey(String.valueOf(a.get("id"))));
        return Map.of("configurado", true, "origen", salida.isEmpty() ? "sin_actividades" : algunaIa ? "ia" : "reglas",
            "aviso", "Disponibilidad semanal confirmada. Franja de sugerencias: 08:00 a 21:00 (hora de Lima). Verifica tus compromisos adicionales.",
            "actividades", salida, "huecos", intervalos, "ocultas", ocultas);
    }

    /** Próxima actividad que no es de tus temas: solo se usa para que «Para ti» no quede vacío. */
    static Map<String, Object> proximaSinInteres(Map<String, Object> actividad) {
        var item = new LinkedHashMap<>(actividad);
        item.put("cabeEnHorario", false);
        item.put("fueraDeHorasLibres", true);
        item.put("motivo", "Próxima actividad publicada. No coincide con tus intereses ni cabe entera en tus horas libres.");
        item.put("motivoHorario", "Revisa tu horario antes de inscribirte.");
        return item;
    }

    /**
     * Diagnóstico de «Para ti» (GET /api/recomendaciones/diagnostico): cada actividad publicada con el motivo por el
     * que aparece o no. Sirve para entender por qué no sale un evento recién creado por el administrador.
     */
    public Map<String, Object> diagnostico(String usuario) {
        var configuracion = disponibilidad.obtener(usuario);
        var datos = contexto.reunir(usuario);
        var resultado = generar(usuario);
        Set<String> mostradas = new HashSet<>();
        Object lista = resultado.get("actividades");
        if (lista instanceof List<?> l) for (Object o : l) if (o instanceof Map<?, ?> m) mostradas.add(String.valueOf(m.get("id")));
        Set<String> descartadas = descartes.idsDescartados(usuario);
        List<Map<String, Object>> todas = new ArrayList<>(datos.disponibles());
        todas.addAll(datos.ocultas());
        List<BloqueOcupado> clases = configuracion.getBloques() == null ? List.of() : configuracion.getBloques();
        List<Map<String, Object>> filas = new ArrayList<>();
        for (var a : todas) {
            String id = String.valueOf(a.get("id"));
            String tema = RecomendacionesAppService.interesCoincidente(a, datos.intereses());
            String razon;
            if (mostradas.contains(id)) razon = "Aparece en «Para ti».";
            else if (a.get("razonOculta") != null) razon = String.valueOf(a.get("razonOculta"));
            else if (descartadas.contains(id)) razon = "La marcaste como «No me interesa».";
            else if (!competenciaDisponible(a)) razon = "Está cancelada, finalizada, sin cupos o fuera de las cinco áreas.";
            else if (!configuracion.isConfirmado()) razon = "Primero confirma tu horario semanal.";
            else if (filtrarCompatibles(List.of(a), clases, datos.inscritas()).isEmpty())
                razon = tema == null ? "No coincide con tus intereses y no cabe en tus horas libres."
                        : "Es de tus intereses pero choca con una actividad en la que estás inscrito.";
            else razon = "Cabe en tus horas libres, pero ya hay " + MAXIMO + " sugerencias.";
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("id", id);
            fila.put("nombre", a.get("nombre"));
            fila.put("fecha", a.get("fecha"));
            fila.put("horaInicio", a.get("horaInicio"));
            fila.put("horaFin", a.get("horaFin"));
            fila.put("estado", a.get("estado"));
            fila.put("areaTecsup", a.get("areaTecsup"));
            fila.put("tema", tema);
            fila.put("mostrada", mostradas.contains(id));
            fila.put("razon", razon);
            filas.add(fila);
        }
        filas.sort(Comparator.comparing((Map<String, Object> f) -> String.valueOf(f.get("fecha")))
                .thenComparing(f -> String.valueOf(f.get("horaInicio"))));
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("version", "para-ti-3");
        r.put("horarioConfirmado", configuracion.isConfirmado());
        r.put("intereses", datos.intereses());
        r.put("publicadas", filas.size());
        r.put("mostradas", mostradas.size());
        r.put("actividades", filas);
        return r;
    }

    /**
     * Actividades de tus intereses que «Para ti» no muestra, con el motivo en palabras del estudiante:
     * ya inscrito, sin cupos, fecha pasada, marcada «No me interesa», cancelada o con cruce con tus inscripciones.
     */
    static List<Map<String, Object>> explicarOcultas(ContextoAgendaSugeridaService.Contexto datos,
                                                    List<Map<String, Object>> mostradas, Set<String> descartadas) {
        if (datos.intereses() == null || datos.intereses().isEmpty()) return List.of();
        Set<String> vistas = new HashSet<>();
        mostradas.forEach(a -> vistas.add(String.valueOf(a.get("id"))));
        List<Map<String, Object>> candidatas = new ArrayList<>(datos.ocultas());
        for (var a : datos.disponibles()) {
            String id = String.valueOf(a.get("id"));
            if (vistas.contains(id)) continue;
            String razon = descartadas != null && descartadas.contains(id) ? "La marcaste como «No me interesa»."
                    : !competenciaDisponible(a) ? "Está cancelada, finalizada, sin cupos o fuera de las cinco áreas."
                    : mostradas.size() >= MAXIMO ? "Ya hay " + MAXIMO + " sugerencias arriba; también la ves en el catálogo."
                    : "Se cruza con una actividad en la que ya estás inscrito.";
            var copia = new LinkedHashMap<>(a);
            copia.put("razonOculta", razon);
            candidatas.add(copia);
        }
        List<Map<String, Object>> salida = new ArrayList<>();
        for (var a : candidatas) {
            // Las de fechas pasadas no sirven al estudiante y tapaban las vigentes (el límite es 8).
            if (ContextoAgendaSugeridaService.FECHA_PASADA.equals(a.get("razonOculta"))) continue;
            if (salida.size() >= 8 || TemasInteres.afinidad(a, datos.intereses()) == 0) continue;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", String.valueOf(a.get("id")));
            item.put("nombre", String.valueOf(a.getOrDefault("nombre", "Actividad")));
            item.put("fecha", a.get("fecha"));
            item.put("horaInicio", a.get("horaInicio"));
            item.put("horaFin", a.get("horaFin"));
            item.put("tema", RecomendacionesAppService.interesCoincidente(a, datos.intereses()));
            item.put("razon", a.get("razonOculta"));
            salida.add(item);
        }
        return salida;
    }

    /** Sugerencia de tus intereses que no cabe en tus horas libres: se marca para que la web y la app lo avisen. */
    static Map<String, Object> fueraDeHorasLibres(Map<String, Object> actividad, List<String> intereses) {
        var item = new LinkedHashMap<>(actividad);
        String tema = RecomendacionesAppService.interesCoincidente(actividad, intereses);
        item.put("cabeEnHorario", false);
        item.put("fueraDeHorasLibres", true);
        item.put("motivo", "Es de tu interés" + (tema == null ? "" : " en " + tema)
                + ", pero no cabe entera en tus horas libres: revisa si puedes asistir.");
        item.put("motivoHorario", Boolean.TRUE.equals(actividad.get("horaFinEstimada"))
                ? "No tiene hora de fin publicada; la calculamos hasta las " + actividad.get("horaFin") + ". Revisa si puedes asistir."
                : "Se cruza con tu horario de clases o termina después de las 21:00.");
        return item;
    }
}
