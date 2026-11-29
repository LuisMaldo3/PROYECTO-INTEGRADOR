package pe.tecsup.vynk.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * US-84: cómo quiere ver la app cada persona. Un documento por usuario (su id es el del usuario), así la
 * preferencia lo acompaña si cambia de celular o reinstala la app. Sin documento se usan los valores por defecto.
 */
@Document("preferencias_usuario")
public class PreferenciasUsuario {
    public static final String TEMA_POR_DEFECTO = "claro";
    public static final String ORDEN_POR_DEFECTO = "intereses";

    @Id private String usuarioId;
    /** claro, oscuro o sistema. */
    private String tema = TEMA_POR_DEFECTO;
    /** Orden del catálogo: intereses (primero lo que te interesa) o fecha. */
    private String ordenCatalogo = ORDEN_POR_DEFECTO;
    private Instant actualizadoEn;

    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String v) { usuarioId = v; }
    public String getTema() { return tema; }
    public void setTema(String v) { tema = v; }
    public String getOrdenCatalogo() { return ordenCatalogo; }
    public void setOrdenCatalogo(String v) { ordenCatalogo = v; }
    public Instant getActualizadoEn() { return actualizadoEn; }
    public void setActualizadoEn(Instant v) { actualizadoEn = v; }
}
