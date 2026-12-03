package pe.edu.senati.citas_admin_web.web;

import java.io.IOException;
import java.time.format.DateTimeParseException;
import java.util.List;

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
                        "Nuevo usuario",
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
                    "Nuevo usuario",
                    Html.error("Revisa los numeros y las fechas")
                            + formulario(usuario)
            );

        } catch (IllegalArgumentException e) {

            Html.enviar(
                    req,
                    resp,
                    "Nuevo usuario",
                    Html.error(e.getMessage())
                            + formulario(usuario)
            );

        } catch (DataIntegrityViolationException e) {

            Html.enviar(
                    req,
                    resp,
                    "Nuevo usuario",
                    Html.error("Ya existe un usuario con ese correo")
                            + formulario(usuario)
            );
        }
    }

    /**
     * Lista los usuarios y permite filtrar por correo.
     */
    private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String filtro = Html.param(req, "email");
        StringBuilder html = new StringBuilder("""
                <form method="get" action="/web/usuarios" class="filtros">
                <div class="campo"><label for="email">Correo (empieza con)</label>
                <input type="text" id="email" name="email" value="%s"></div>
                <button type="submit">Filtrar</button>
                <a class="boton secundario" href="/web/usuarios">Quitar filtro</a>
                <a class="boton nuevo" href="/web/usuarios/nuevo">Nuevo usuario</a>
                </form>
                """.formatted(Html.esc(filtro)));
        List<Usuario> usuarios = dao.listar(filtro);
        if (usuarios.isEmpty()) {
            html.append("<p class=\"tabla vacio\">No se encontraron usuarios.</p>");
        } else {
            html.append(tabla(usuarios));
        }
        Html.enviar(req, resp, "Usuarios", html.toString());
    }

    private String tabla(List<Usuario> usuarios) {
        StringBuilder html = new StringBuilder("""
                <div class="tabla" role="region" aria-label="Listado de usuarios" tabindex="0">
                <table class="tabla-listado"><thead><tr>
                <th scope="col">Id</th><th scope="col">Correo</th><th scope="col">Rol</th><th scope="col">Estado</th>
                </tr></thead><tbody>
                """);
        for (Usuario usuario : usuarios) {
            boolean activo = Boolean.TRUE.equals(usuario.getActivo());
            html.append("""
                    <tr><td>%d</td><th scope="row" class="principal">%s</th><td>%s</td>
                    <td><span class="estado%s">%s</span></td></tr>
                    """.formatted(usuario.getId(), Html.esc(usuario.getEmail()), Html.esc(usuario.getRolNombre()),
                    activo ? "" : " estado-inactivo", activo ? "Activo" : "Inactivo"));
        }
        return html.append("</tbody></table></div>").toString();
    }

    private String formulario(Usuario usuario) {
        return """
                <form method="post" action="/web/usuarios/nuevo" class="formulario">
                <div><label for="email">Correo</label>
                <input type="email" id="email" name="email" maxlength="100" value="%s" required></div>
                <div><label for="password">Contraseña</label>
                <input type="password" id="password" name="password" maxlength="60" autocomplete="new-password" required></div>
                <div><label for="rolId">Rol</label>
                <select id="rolId" name="rolId" required>%s</select></div>
                <div class="acciones"><button type="submit">Guardar</button>
                <a class="boton secundario" href="/web/usuarios">Cancelar</a></div>
                </form>
                """.formatted(Html.esc(usuario.getEmail()), opcionesRoles(usuario));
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
