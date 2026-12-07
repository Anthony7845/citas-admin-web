package pe.edu.senati.citas_admin_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.util.Map;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pe.edu.senati.citas_admin_web.comun.Json;
import pe.edu.senati.citas_admin_web.comun.Sesion;
import pe.edu.senati.citas_admin_web.dao.UsuarioDao;
import pe.edu.senati.citas_admin_web.modelo.UsuarioLogin;
import pe.edu.senati.citas_admin_web.modelo.UsuarioSesion;

@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {

    private final UsuarioDao dao;
    private final Json json;

    public AuthServlet(UsuarioDao dao, Json json) {
        this.dao = dao;
        this.json = json;
    }

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();
    // Login y logout
    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp) {

        String accion = req.getPathInfo();

        if ("/login".equals(accion)) {
            login(req, resp);

        } else if ("/logout".equals(accion)) {

            HttpSession sesion = req.getSession(false);

            if (sesion != null) {
                sesion.invalidate();
            }

            resp.setStatus(204);

        } else {
            json.error(resp, 404, "Ruta no encontrada");
        }
    }

    // Consultar sesión actual
    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp) {

        HttpSession sesion = req.getSession(false);

        if (!"/yo".equals(req.getPathInfo())) {

            json.error(resp, 404, "Ruta no encontrada");

        } else if (sesion == null ||
                sesion.getAttribute(Sesion.USUARIO) == null) {

            json.error(resp, 401, "No has iniciado sesión");

        } else {

            json.enviar(
                resp, 200,
                sesion.getAttribute(Sesion.USUARIO)
            );
        }
    }

    @SuppressWarnings("unchecked")
    private void login(
            HttpServletRequest req,
            HttpServletResponse resp) {

        try {
            Map<String, String> datos =
                json.leer(req, Map.class);

            String email = datos.get("email");
            String password = datos.get("password");

            UsuarioLogin u = dao.buscarPorEmail(
                    email == null ? "" : email
            )
            .filter(x -> password != null
                    && (passwordEncoder.matches(password, x.password())
                            || password.equals(x.password())))
            .orElse(null);

            if (u == null ||
                    !Boolean.TRUE.equals(u.activo())) {

                json.error(
                    resp, 401,
                    "Correo o contraseña incorrectos, o usuario inactivo"
                );
                return;
            }

            HttpSession sesion = req.getSession(true);

            UsuarioSesion usuario = new UsuarioSesion(
                u.id(),
                u.email(),
                u.rol()
            );

            sesion.setAttribute(Sesion.USUARIO, usuario);

            json.enviar(resp, 200, usuario);

        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }
}
