package pe.tecsup.vynk.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Map;
import org.junit.jupiter.api.Test;
import pe.tecsup.vynk.dto.LoginResponse;
import pe.tecsup.vynk.dto.UsuarioDto;
import pe.tecsup.vynk.service.AuthService;
import pe.tecsup.vynk.service.PreferenciasUsuarioService;

/** US-84 T02: las preferencias llegan junto con el inicio de sesión, y si fallan se entra igual. */
class AuthControllerPreferenciasTest {
    final AuthService auth = mock(AuthService.class);
    final PreferenciasUsuarioService preferencias = mock(PreferenciasUsuarioService.class);
    final AuthController controller = new AuthController(auth, preferencias);
    final LoginResponse base = new LoginResponse("tok", new UsuarioDto("u1", "Ana", "ana@tecsup.edu.pe", "usuario"));

    @Test void agregaLasPreferenciasDeLaCuenta() {
        when(preferencias.paraUsuario("u1")).thenReturn(Map.of("tema", "oscuro"));
        LoginResponse r = controller.conPreferencias(base);
        assertEquals("tok", r.token());
        assertEquals("oscuro", r.preferencias().get("tema"));
    }

    @Test void siNoSePuedenLeerSeEntraSinEllas() {
        when(preferencias.paraUsuario("u1")).thenThrow(new IllegalStateException("Mongo caído"));
        LoginResponse r = controller.conPreferencias(base);
        assertEquals("tok", r.token());
        assertNull(r.preferencias());
    }
}
