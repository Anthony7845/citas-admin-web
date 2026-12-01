package pe.edu.senati.citas_admin_web.web;

import java.io.IOException;
import java.time.format.DateTimeParseException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.dao.DataIntegrityViolationException;

import pe.edu.senati.citas_admin_web.comun.Html;
import pe.edu.senati.citas_admin_web.dao.UsuarioDao;
import pe.edu.senati.citas_admin_web.modelo.Usuario;

@WebServlet("/web/usuarios/*")
public class UsuarioWebServlet extends HttpServlet {

    private final UsuarioDao dao;

    public UsuarioWebServlet(UsuarioDao dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        try {
            if ("/nuevo".equals(req.getPathInfo())) {
                Html.enviar(
                        req,
                        resp,
                        "Nuevo: usuario",
                        formulario(new Usuario())
                );
            } else {
                lista(req, resp);
            }

        } catch (NumberFormatException | DateTimeParseException e) {
            Html.enviar(
                    req,
                    resp,
                    "Usuarios",
                    Html.error("Revisa el filtro: el numero o la fecha no tiene un formato valido")
            );
        }
    }

    /**
     * Registra un usuario desde el formulario.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        Usuario usuario = new Usuario();

        try {
            leer(req, usuario);
            validar(usuario);

            dao.crear(usuario);

            resp.sendRedirect("/web/usuarios?ok");

        } catch (NumberFormatException | DateTimeParseException e) {

            Html.enviar(
                    req,
                    resp,
                    "Nuevo: usuario",
                    Html.error("Revisa los numeros y las fechas")
                            + formulario(usuario)
            );

        } catch (IllegalArgumentException e) {

            Html.enviar(
                    req,
                    resp,
                    "Nuevo: usuario",
                    Html.error(e.getMessage())
                            + formulario(usuario)
            );

        } catch (DataIntegrityViolationException e) {

            Html.enviar(
                    req,
                    resp,
                    "Nuevo: usuario",
                    Html.error("Ya existe un usuario con ese correo")
                            + formulario(usuario)
            );
        }
    }

    /**
     * Lista los usuarios y permite filtrar por correo.
     */
    private void lista(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        String filtro = Html.param(req, "email");

        StringBuilder html = new StringBuilder();

        html.append(
                "<form method=\"get\">"
                + "<label>Correo (empieza con)</label>"
                + "<input type=\"text\" name=\"email\" value=\""
                + Html.esc(filtro) + "\">"
                + "<button>Filtrar</button>"
                + " <a href=\"/web/usuarios\">Quitar filtro</a>"
                + "</form>"
        );

        html.append(
                "<a class=\"boton\" href=\"/web/usuarios/nuevo\">Nuevo</a>"
        );

        html.append(
                "<table>"
                + "<tr><th>Id</th><th>Correo</th><th>Rol</th><th>Activo</th></tr>"
        );

        for (Usuario usuario : dao.listar(filtro)) {

            html.append(
                    "<tr>"
                    + "<td>" + usuario.getId() + "</td>"
                    + "<td>" + Html.esc(usuario.getEmail()) + "</td>"
                    + "<td>" + Html.esc(usuario.getRolNombre()) + "</td>"
                    + "<td>" + Html.esc(usuario.getActivo()) + "</td>"
                    + "</tr>"
            );
        }

        html.append("</table>");

        Html.enviar(req, resp, "Usuarios", html.toString());
    }

    /**
     * Construye el formulario para registrar usuarios.
     */
    private String formulario(Usuario usuario) {

        return "<form method=\"post\" action=\"/web/usuarios/nuevo\">"

                + "<label>Correo</label>"
                + "<input type=\"email\" name=\"email\" value=\""
                + Html.esc(usuario.getEmail()) + "\" required>"

                + "<label>Contraseña</label>"
                + "<input type=\"password\" name=\"password\" required>"

                + "<label>Rol</label>"
                + "<select name=\"rolId\" required>"
                + opcionesRoles(usuario)
                + "</select>"

                + "<br><button>Guardar</button>"
                + " <a href=\"/web/usuarios\">Cancelar</a>"
                + "</form>";
    }

    /**
     * Carga los roles disponibles desde la base de datos.
     */
    private String opcionesRoles(Usuario usuario) {

        StringBuilder html = new StringBuilder();

        html.append("<option value=\"\">Seleccionar rol</option>");

        for (var rol : dao.listarRoles()) {

            Long id = ((Number) rol.get("id")).longValue();
            String nombre = String.valueOf(rol.get("nombre"));

            boolean seleccionado =
                    usuario.getRolId() != null
                    && usuario.getRolId().equals(id);

            html.append("<option value=\"")
                    .append(id)
                    .append("\"")
                    .append(seleccionado ? " selected" : "")
                    .append(">")
                    .append(Html.esc(nombre))
                    .append("</option>");
        }

        return html.toString();
    }

    /**
     * Convierte los parametros del formulario a los tipos correspondientes.
     */
    private void leer(HttpServletRequest req, Usuario usuario) {

        usuario.setEmail(Html.param(req, "email"));

        usuario.setPassword(Html.param(req, "password"));

        String rolId = Html.param(req, "rolId");

        usuario.setRolId(
                rolId == null || rolId.isBlank()
                        ? null
                        : Long.valueOf(rolId)
        );
    }

    /**
     * Valida los datos del usuario.
     */
    private void validar(Usuario usuario) {

        if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            throw new IllegalArgumentException("Falta el campo Correo");
        }

        if (usuario.getEmail().length() > 100) {
            throw new IllegalArgumentException("Correo: maximo 100 caracteres");
        }

        if (!usuario.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Correo: no es un correo valido");
        }

        if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
            throw new IllegalArgumentException("Falta el campo Contraseña");
        }

        if (usuario.getPassword().length() > 60) {
            throw new IllegalArgumentException("Contraseña: maximo 60 caracteres");
        }

        if (usuario.getRolId() == null) {
            throw new IllegalArgumentException("Falta el campo Rol");
        }
    }
}
