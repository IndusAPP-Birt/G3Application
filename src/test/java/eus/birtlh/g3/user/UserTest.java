package eus.birtlh.g3.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserTest {

    @Test
    @DisplayName("La cuenta se crea habilitada con los datos recibidos")
    void crearUsuario_dejaLaCuentaHabilitadaYConservaLosDatos() {
        User user = crearUsuario("García");

        assertAll(
                () -> assertTrue(user.isEnabled()),
                () -> assertEquals("USR1357945", user.getUserCode()),
                () -> assertEquals("Ane", user.getName()),
                () -> assertEquals("García", user.getLastName()),
                () -> assertEquals("ane.garcia@example.com", user.getEmail()),
                () -> assertEquals("hash-de-prueba", user.getPasswordHashForAuthentication()),
                () -> assertEquals(Role.ROLE_INSPECTOR, user.getRole())
        );
    }

    @Test
    @DisplayName("El usuario puede crearse sin apellidos")
    void crearUsuario_admiteApellidosNulos() {
        User user = crearUsuario(null);

        assertNull(user.getLastName());
    }

    @Test
    @DisplayName("La cuenta queda deshabilitada")
    void deshabilitarUsuario_marcaLaCuentaComoDeshabilitada() {
        User user = crearUsuario("García");

        user.disable();

        assertFalse(user.isEnabled());
    }

    @Test
    @DisplayName("La cuenta vuelve a quedar habilitada")
    void habilitarUsuario_rehabilitaLaCuenta() {
        User user = crearUsuario("García");
        user.disable();
        assertFalse(user.isEnabled());

        user.enable();

        assertTrue(user.isEnabled());
    }

    private User crearUsuario(String lastName) {
        return new User(
                "USR1357945",
                "Ane",
                lastName,
                "ane.garcia@example.com",
                "hash-de-prueba",
                Role.ROLE_INSPECTOR
        );
    }
}
