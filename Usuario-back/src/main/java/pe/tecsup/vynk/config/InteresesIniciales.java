package pe.tecsup.vynk.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import pe.tecsup.vynk.model.Interes;
import pe.tecsup.vynk.repository.InteresRepository;

import java.util.List;

/**
 * Crea los intereses disponibles en MongoDB al arrancar el backend. Es seguro repetirlo: solo agrega
 * los que faltan y nunca pisa los que ya existen (si alguien edita un nombre en la base, se respeta).
 * Son las mismas 7 categorías de la T&C Week (BaseDatosInicializador).
 */
@Component
public class InteresesIniciales implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(InteresesIniciales.class);

    /** (id, nombre, descripción); el orden de la lista es el orden en pantalla. */
    public static final List<Interes> CATALOGO = List.of(
            // Uno por cada categoría de la T&C Week: así «Para ti» recomienda por la categoría de la actividad.
            new Interes("deportes", "Deportes", "Fútbol, vóley, básquet, ajedrez y más: enfrentamientos y eliminatorias.", 1),
            new Interes("conferencias", "Conferencias y charlas", "Ponentes, charlas y talleres con agenda e inscripción.", 2),
            new Interes("concursos", "Concursos académicos", "Retos, olimpiadas y proyectos con puntajes y posiciones.", 3),
            new Interes("musica", "Música y talento", "Canto, bandas, baile, karaoke y freestyle.", 4),
            new Interes("arte", "Arte y creatividad", "Dibujo, fotografía, diseño y manualidades calificados por jurado.", 5),
            new Interes("tecnologia", "Tecnología y videojuegos", "Programación, robótica, IA y torneos de videojuegos.", 6),
            new Interes("cultura", "Cultura y recreación", "Teatro, ferias, gastronomía, gymkanas y actividades recreativas.", 7));

    private final InteresRepository repo;

    public InteresesIniciales(InteresRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            for (Interes interes : CATALOGO) {
                if (!repo.existsById(interes.getId())) {
                    repo.save(interes);
                    log.info("Interés creado: {}", interes.getId());
                }
            }
        } catch (Exception e) {
            // Si MongoDB no responde, el backend igual arranca; los intereses se crean en el próximo inicio.
            log.warn("No se pudieron crear los intereses iniciales (MongoDB no responde?): {}", e.getMessage());
        }
    }
}
