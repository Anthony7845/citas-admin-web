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
		String html = saludo + """
				<nav class="modulos" aria-label="Acceso a los módulos">
				<a class="modulo" href="/web/recepcionistas"><strong>Recepcionistas</strong>
				<span>Consulta cuentas y actualiza teléfonos y turnos.</span>
				<span class="modulo-flecha" aria-hidden="true">→</span></a>
				<a class="modulo" href="/web/usuarios"><strong>Usuarios</strong>
				<span>Busca usuarios y registra cuentas con un rol.</span>
				<span class="modulo-flecha" aria-hidden="true">→</span></a>
				<a class="modulo" href="/web/horarios"><strong>Horarios</strong>
				<span>Consulta los horarios de atención por terapista.</span>
				<span class="modulo-flecha" aria-hidden="true">→</span></a>
				<a class="modulo" href="/web/parametros"><strong>Parámetros</strong>
				<span>Consulta los valores de configuración.</span>
				<span class="modulo-flecha" aria-hidden="true">→</span></a>
				</nav>
				<details class="diagnostico"><summary>Estado de la aplicación</summary><div class="tabla">
				<table><tbody><tr><th>La aplicación arrancó</th><td>%s</td></tr>
				<tr><th>Sesiones activas</th><td>%d</td></tr></tbody></table>
				</div></details>
				""".formatted(Html.esc(inicio), activas.get());
		Html.enviar(req, resp, "Módulo Administrador", html);
	}
}
