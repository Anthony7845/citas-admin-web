package pe.edu.senati.citas_admin_web.modelo;

import java.io.Serializable;

/**
 * Lo que se guarda en la sesión HTTP después del login.
 */
public record UsuarioSesion(
    Long id,
    String email,
    String rol
) implements Serializable {
}
