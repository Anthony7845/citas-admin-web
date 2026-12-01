package pe.edu.senati.citas_admin_web.modelo;

/**
 * Datos de un usuario para comprobar el login.
 */
public record UsuarioLogin(
    Long id,
    String email,
    String password,
    Boolean activo,
    String rol
) {
}
