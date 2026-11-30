package pe.tecsup.vynk.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import pe.tecsup.vynk.model.Roles;
import pe.tecsup.vynk.model.Usuario;
import pe.tecsup.vynk.repository.UsuarioRepository;
import pe.tecsup.vynk.service.Departamentos;

/**
 * Departamento del estudiante. Se pide UNA vez, al entrar por primera vez (obligatorio, no se puede saltar):
 * con él se inscribe automáticamente en el equipo de su departamento en las competencias y suma puntos para él, sin
 * volver a elegir en cada inscripción ni cruzarse con otros departamentos.
 *
 * El estudiante solo puede elegirlo si aún no tiene uno. Para cambiarlo después debe pedirlo al administrador (en el
 * panel queda marcado como «declarado» para que lo revise), así nadie se pasa de un departamento a otro a mitad del
 * evento.
 */
@RestController
@RequestMapping("/api/mi-departamento")
public class MiDepartamentoController {

    private final UsuarioRepository usuarios;

    public MiDepartamentoController(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    /** { requerido, departamento: {id, nombre, area} | null, declarado, verificado, opciones: [...] } */
    @GetMapping
    public Map<String, Object> estado(@AuthenticationPrincipal Jwt jwt) {
        return respuesta(exigirUsuario(jwt));
    }

    /** Cuerpo: { "departamento": "mecanica" }. Solo la primera vez. */
    @PutMapping
    public Map<String, Object> elegir(@AuthenticationPrincipal Jwt jwt, @RequestBody(required = false) Map<String, Object> body) {
        Usuario u = exigirUsuario(jwt);
        if (Departamentos.porArea(u.getAreaTecsup()) != null)
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Tu departamento ya está registrado. Si es un error, pide al administrador que lo cambie.");
        Object valor = body == null ? null : body.get("departamento");
        Departamentos.Departamento d = Departamentos.porId(valor == null ? null : String.valueOf(valor).trim());
        if (d == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Elige uno de los cinco departamentos.");
        u.setAreaTecsup(d.area());
        u.setAreaVerificada(true);   // cuenta para los puntos de su departamento desde ya (igual que al inscribirse)
        u.setAreaDeclarada(true);    // lo eligió él: el administrador lo ve como «por revisar» y puede corregirlo
        usuarios.save(u);
        return respuesta(u);
    }

    private Map<String, Object> respuesta(Usuario u) {
        Departamentos.Departamento d = Departamentos.porArea(u.getAreaTecsup());
        Map<String, Object> r = new LinkedHashMap<>();
        // Solo los estudiantes deben elegirlo; organizadores y administradores no compiten.
        r.put("requerido", d == null && Roles.USUARIO.equals(u.getRol()));
        r.put("departamento", d == null ? null : Map.of("id", d.id(), "nombre", d.nombre(), "area", d.area()));
        r.put("declarado", u.isAreaDeclarada());
        r.put("verificado", u.isAreaVerificada());
        r.put("opciones", Departamentos.lista());
        return r;
    }

    private Usuario exigirUsuario(Jwt jwt) {
        if (jwt == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Inicia sesión");
        Usuario usuario = usuarios.findByCorreo(jwt.getSubject()).or(() -> usuarios.findById(jwt.getSubject()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no registrado"));
        if (!usuario.isActivo()) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cuenta inactiva");
        return usuario;
    }
}
