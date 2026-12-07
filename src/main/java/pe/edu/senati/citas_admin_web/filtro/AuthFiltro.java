package pe.edu.senati.citas_admin_web.filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

import pe.edu.senati.citas_admin_web.comun.Html;
import pe.edu.senati.citas_admin_web.comun.Json;
import pe.edu.senati.citas_admin_web.comun.Sesion;
import pe.edu.senati.citas_admin_web.modelo.UsuarioSesion;

/**
 * Filtro de autenticacion:
 * Sin sesion devuelve 401 para API y redirige al login para paginas.
 * Sin rol autorizado devuelve 403.
 */
@WebFilter({"/api/*", "/web/*", "/horarios/*", "/hibernate/*", "/recepcionistas/*"})
public class AuthFiltro implements Filter {

    private static final Set<String> ROLES = Set.of("ADMIN");

    private final Json json;

    public AuthFiltro(Json json) {
        this.json = json;
    }

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        if (esPublica(req)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession sesion = req.getSession(false);

        boolean pagina = !req.getServletPath().startsWith("/api/");

        if (sesion == null
                || sesion.getAttribute(Sesion.USUARIO) == null) {

            if (pagina) {
                resp.sendRedirect("/web/login");
                return;
            }

            json.error(
                    resp,
                    401,
                    "Primero inicia sesión en POST /api/auth/login"
            );
            return;
        }

        UsuarioSesion usuario =
                (UsuarioSesion) sesion.getAttribute(Sesion.USUARIO);

        if (!ROLES.contains(usuario.rol())) {

            if (pagina) {
                resp.setStatus(403);

                Html.enviar(
                        req,
                        resp,
                        "Acceso denegado",
                        Html.error(
                                "Tu rol (" + usuario.rol()
                                        + ") no puede usar este módulo"
                        )
                );
                return;
            }

            json.error(
                    resp,
                    403,
                    "Tu rol (" + usuario.rol()
                            + ") no puede usar esta API"
            );
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean esPublica(HttpServletRequest req) {

        String ruta = req.getRequestURI();
        String metodo = req.getMethod();

        return ruta.equals("/api/auth/login")
                || ruta.equals("/web/login")
                || (metodo.equals("GET")
                    && ruta.startsWith("/api/parametros"))
                || (metodo.equals("GET")
                    && ruta.equals("/api/estado"));
    }
}
