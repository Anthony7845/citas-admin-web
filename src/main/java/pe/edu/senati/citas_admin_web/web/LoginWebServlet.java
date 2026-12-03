package pe.edu.senati.citas_admin_web.web;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;

import pe.edu.senati.citas_admin_web.comun.Html;
import pe.edu.senati.citas_admin_web.comun.Sesion;
import pe.edu.senati.citas_admin_web.dao.UsuarioDao;
import pe.edu.senati.citas_admin_web.modelo.UsuarioLogin;
import pe.edu.senati.citas_admin_web.modelo.UsuarioSesion;

/**
 * Login con página:
 * GET /web/login     muestra el formulario
 * POST /web/login    valida las credenciales
 * GET /web/salir     cierra la sesión
 */
@WebServlet({"/web/login", "/web/salir"})
public class LoginWebServlet extends HttpServlet {

   private final UsuarioDao dao;
private final PasswordEncoder passwordEncoder;

public LoginWebServlet(UsuarioDao dao, PasswordEncoder passwordEncoder) {
    this.dao = dao;
    this.passwordEncoder = passwordEncoder;
}
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        if ("/web/salir".equals(req.getServletPath())) {

            HttpSession sesion = req.getSession(false);

            if (sesion != null) {
                sesion.invalidate();
            }

            resp.sendRedirect("/web/login?salio");
            return;
        }

        String aviso = req.getParameter("salio") != null
                ? "<p class=\"ok\" role=\"status\">Cerraste sesión.</p>"
                : "";

        Html.enviar(
                req,
                resp,
                "Iniciar sesión",
                aviso + formulario("")
        );
    }

    /**
     * El formulario envía POST con email y password.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        String email = Html.param(req, "email");
        String password = req.getParameter("password");

        UsuarioLogin u = dao.buscarPorEmail(email == null ? "" : email)
                .filter(x -> passwordEncoder.matches(password, x.password()))
                .orElse(null);

        if (u == null || !Boolean.TRUE.equals(u.activo())) {

            resp.setStatus(401);

            Html.enviar(
                    req,
                    resp,
                    "Iniciar sesión",
                    Html.error("Correo o contraseña incorrectos, o usuario inactivo")
                            + formulario(email)
            );

            return;
        }

        HttpSession sesion = req.getSession(true);

        sesion.setAttribute(
                Sesion.USUARIO,
                new UsuarioSesion(u.id(), u.email(), u.rol())
        );

        resp.sendRedirect("/web/inicio");
    }

    /**
     * Construye el formulario HTML de inicio de sesión.
     */
    private String formulario(String email) {

        return """
                <form method="post" action="/web/login" class="formulario">
                <div><label for="email">Correo</label>
                <input type="email" id="email" name="email" value="%s" autocomplete="username" required></div>
                <div><label for="password">Contraseña</label>
                <input type="password" id="password" name="password" autocomplete="current-password" required></div>
                <button type="submit">Entrar</button>
                </form>
                """.formatted(Html.esc(email));
    }
    
}
