package gt.edu.umg.skynet.seguridad.security;

import gt.edu.umg.skynet.seguridad.error.ReglaNegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CP-01 (REQ-014): validacion de la politica de contrasenas.
 */
class PasswordPolicyTest {

    @Test
    @DisplayName("Rechaza contrasena debil sin mayuscula, numero ni simbolo")
    void rechazaPasswordDebil() {
        assertFalse(PasswordPolicy.esValida("abc123"));
        assertFalse(PasswordPolicy.esValida("abcdefgh"));
        assertFalse(PasswordPolicy.esValida("Abcdefg1"));
        assertFalse(PasswordPolicy.esValida("Abcdef1! "));
        assertThrows(ReglaNegocioException.class, () -> PasswordPolicy.validar("abc123"));
    }

    @Test
    @DisplayName("Acepta contrasena que cumple los cuatro requisitos")
    void aceptaPasswordFuerte() {
        assertTrue(PasswordPolicy.esValida("Admin2026!"));
        assertTrue(PasswordPolicy.esValida("Tecnico#7"));
        assertDoesNotThrow(() -> PasswordPolicy.validar("Super2026!"));
    }
}
