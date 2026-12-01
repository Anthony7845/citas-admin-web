
package pe.edu.senati.citas_admin_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.dao.DataIntegrityViolationException;

import pe.edu.senati.citas_admin_web.comun.Json;
import pe.edu.senati.citas_admin_web.dao.UsuarioDao;
import pe.edu.senati.citas_admin_web.modelo.Usuario;

/**
 * Servlet de usuarios:
 * GET  /api/usuarios?email=...
 * GET  /api/usuarios/{id}
 * POST /api/usuarios
 */
@WebServlet("/api/usuarios/*")
public class UsuarioServlet extends HttpServlet {

    private final UsuarioDao dao;
    private final Json json;

    public UsuarioServlet(UsuarioDao dao, Json json) {
        this.dao = dao;
        this.json = json;
    }

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp) {

        try {
            Long id = json.idDeRuta(req);

            if (id == null) {
                String filtro = req.getParameter("email");

                json.enviar(resp, 200, dao.listar(filtro));
                return;
            }

            dao.buscar(id).ifPresentOrElse(
                usuario -> json.enviar(resp, 200, usuario),
                () -> json.error(
                    resp, 404,
                    "No existe el usuario " + id
                )
            );

        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp) {

        try {
            Usuario usuario = json.leer(req, Usuario.class);

            validar(usuario);

            json.enviar(resp, 201, dao.crear(usuario));

        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());

        } catch (DataIntegrityViolationException e) {
            json.error(
                resp, 409,
                "Ya existe un usuario con ese correo"
            );
        }
    }

    // Validaciones de los datos del usuario
    private void validar(Usuario usuario) {

        if (usuario.getEmail() == null
                || usuario.getEmail().isBlank()) {
            throw new IllegalArgumentException(
                "Falta el campo Correo"
            );
        }

        if (usuario.getEmail().length() > 100) {
            throw new IllegalArgumentException(
                "Correo: máximo 100 caracteres"
            );
        }

        if (!usuario.getEmail().matches(
                "[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException(
                "Correo: no es un correo válido"
            );
        }

        if (usuario.getPassword() == null
                || usuario.getPassword().isBlank()) {
            throw new IllegalArgumentException(
                "Falta el campo Contraseña"
            );
        }

        if (usuario.getPassword().length() > 60) {
            throw new IllegalArgumentException(
                "Contraseña: máximo 60 caracteres"
            );
        }

        if (usuario.getRolId() == null) {
            throw new IllegalArgumentException(
                "Falta el campo Rol"
            );
        }
    }
}
