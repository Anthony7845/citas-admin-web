package pe.edu.senati.citas_admin_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.dao.DataIntegrityViolationException;

import pe.edu.senati.citas_admin_web.comun.Json;
import pe.edu.senati.citas_admin_web.dao.UsuarioDao;
import pe.edu.senati.citas_admin_web.dto.AuditoriaDTO;
import pe.edu.senati.citas_admin_web.modelo.Usuario;

@WebServlet("/api/usuarios/*")
public class UsuarioServlet extends HttpServlet {

    private final UsuarioDao dao;
    private final Json json;

    public UsuarioServlet(UsuarioDao dao, Json json) {
        this.dao = dao;
        this.json = json;
    }

    /**
     * GET /api/usuarios
     * GET /api/usuarios/{id}
     * GET /api/usuarios/resumen
     * GET /api/usuarios/{id}/auditoria
     */
    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp) {

        try {

            // Resumen de usuarios y auditorías
            if ("/resumen".equals(req.getPathInfo())) {
                json.enviar(resp, 200, dao.resumen());
                return;
            }

            Long id = json.idDeRuta(req);

            // Listar usuarios
            if (id == null) {
                String filtro = req.getParameter("email");
                json.enviar(resp, 200, dao.listar(filtro));
                return;
            }

            // Consultar auditorías de un usuario
            if ("auditoria".equals(json.subruta(req))) {

                if (dao.buscar(id).isEmpty()) {
                    json.error(resp, 404,
                            "No existe el usuario " + id);
                } else {
                    json.enviar(resp, 200, dao.auditoria(id));
                }

                return;
            }

            // Buscar usuario por ID
            dao.buscar(id).ifPresentOrElse(
                usuario -> json.enviar(resp, 200, usuario),
                () -> json.error(resp, 404,
                        "No existe el usuario " + id)
            );

        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    /**
     * POST /api/usuarios
     * POST /api/usuarios/{id}/auditoria
     */
    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp) {

        try {

            Long id = json.idDeRuta(req);

            // Registrar auditoría de un usuario
            if (id != null
                    && "auditoria".equals(json.subruta(req))) {

                AuditoriaDTO datos =
                        json.leer(req, AuditoriaDTO.class);

                validarAuditoria(datos);

                dao.agregarAuditoria(id, datos).ifPresentOrElse(
                    auditoria -> json.enviar(resp, 201, auditoria),
                    () -> json.error(resp, 404,
                            "No existe el usuario " + id)
                );

                return;
            }

            // Registrar usuario
            Usuario usuario = json.leer(req, Usuario.class);

            validar(usuario);

            json.enviar(resp, 201, dao.crear(usuario));

        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());

        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409,
                    "Ya existe un usuario con ese correo");
        }
    }

    /**
     * Validar los datos del usuario.
     */
    private void validar(Usuario usuario) {

        if (usuario.getEmail() == null
                || usuario.getEmail().isBlank()) {
            throw new IllegalArgumentException(
                    "Falta el campo Correo");
        }

        if (usuario.getEmail().length() > 100) {
            throw new IllegalArgumentException(
                    "Correo: máximo 100 caracteres");
        }

        if (!usuario.getEmail().matches(
                "[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException(
                    "Correo: no es un correo válido");
        }

        if (usuario.getPassword() == null
                || usuario.getPassword().isBlank()) {
            throw new IllegalArgumentException(
                    "Falta el campo Contraseña");
        }

        if (usuario.getPassword().length() > 60) {
            throw new IllegalArgumentException(
                    "Contraseña: máximo 60 caracteres");
        }

        if (usuario.getRolId() == null) {
            throw new IllegalArgumentException(
                    "Falta el campo Rol");
        }
    }

    /**
     * Validar los datos de auditoría.
     */
    private void validarAuditoria(AuditoriaDTO datos) {

        if (datos.accion() == null
                || datos.accion().isBlank()) {
            throw new IllegalArgumentException(
                    "Falta el campo Acción");
        }

        if (!datos.accion().matches(
                "LOGIN|CREAR|ACTUALIZAR|ELIMINAR")) {
            throw new IllegalArgumentException(
                    "La acción es LOGIN, CREAR, ACTUALIZAR o ELIMINAR");
        }

        if (datos.tabla() != null
                && datos.tabla().length() > 40) {
            throw new IllegalArgumentException(
                    "Tabla: máximo 40 caracteres");
        }
    }
}
