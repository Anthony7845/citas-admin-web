package pe.edu.senati.citas_admin_web.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import pe.edu.senati.citas_admin_web.comun.Html;
import pe.edu.senati.citas_admin_web.comun.Sesion;
import pe.edu.senati.citas_admin_web.modelo.UsuarioSesion;

/** Inicio del módulo: usuario de la sesión y datos compartidos por los listeners. */
@WebServlet("/web/inicio")
public class InicioWebServlet extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		HttpSession sesion = req.getSession(false);
		UsuarioSesion usuario = sesion == null ? null : (UsuarioSesion) sesion.getAttribute(Sesion.USUARIO);
		String saludo = usuario == null
				? "<p>Todavía no iniciaste sesión. <a href=\"/web/login\">Iniciar sesión</a></p>"
				: "<p>Hola, <b>" + Html.esc(usuario.email()) + "</b> (rol " + Html.esc(usuario.rol()) + ").</p>";

		Object inicio = getServletContext().getAttribute("inicio");
		AtomicInteger activas = (AtomicInteger) getServletContext().getAttribute("sesionesActivas");
		String html = saludo
				+ "<ul>"
				+ "<li><a href=\"/web/parametros\">Parámetros</a> (integrante 1)</li>"
				+ "<li><a href=\"/web/recepcionistas\">Recepcionistas</a> (integrante 2)</li>"
				+ "<li><a href=\"/web/usuarios\">Usuarios</a> (integrante 3)</li>"
				+ "<li><a href=\"/web/horarios\">Horarios</a> (integrante 4)</li>"
				+ "</ul>"
				+ "<table><tbody><tr><th>La aplicación arrancó</th><td>" + Html.esc(inicio) + "</td></tr>"
				+ "<tr><th>Sesiones activas</th><td>" + activas.get() + "</td></tr></tbody></table>";
		Html.enviar(req, resp, "Módulo Administrador", html);
	}
}
