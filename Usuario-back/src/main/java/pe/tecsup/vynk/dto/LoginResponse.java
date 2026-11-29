package pe.tecsup.vynk.dto;

import java.util.Map;

/** US-84 T02: junto con el token llegan las preferencias de la cuenta, para aplicarlas apenas se entra. */
public record LoginResponse(String token, UsuarioDto usuario, Map<String, Object> preferencias) {
    public LoginResponse(String token, UsuarioDto usuario) {
        this(token, usuario, null);
    }

    public LoginResponse conPreferencias(Map<String, Object> valores) {
        return new LoginResponse(token, usuario, valores);
    }
}
