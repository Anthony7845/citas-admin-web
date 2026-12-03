package pe.edu.senati.citas_admin_web.comun;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import pe.edu.senati.citas_admin_web.modelo.UsuarioSesion;

/** Estructura compartida por las vistas generadas desde los servlets. */
public final class Html {

	private static final String[][] MENU = {
		{"/web/inicio", "Inicio"},
		{"/web/hibernate", "Hibernate"},
		{"/web/recepcionistas", "Recepcionistas"},
		{"/web/usuarios", "Usuarios"},
		{"/web/horarios", "Horarios"},
		{"/web/parametros", "Parámetros"}
	};

	private Html() {
	}

	public static void enviar(HttpServletRequest req, HttpServletResponse resp, String titulo, String cuerpo) throws IOException {
		boolean acceso = "/web/login".equals(req.getServletPath());
		resp.setContentType("text/html;charset=UTF-8");
		PrintWriter out = resp.getWriter();
		out.println("<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"UTF-8\">");
		out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">");
		out.println("<title>" + esc(titulo) + " · Administración de citas</title>");
		out.println("<link rel=\"stylesheet\" href=\"/css/admin.css\">");
		out.println("<script src=\"/js/admin.js\" defer></script></head>");
		out.println(acceso ? "<body class=\"acceso\">" : "<body class=\"panel\">");
		if (!acceso) {
			out.println("<a class=\"saltar\" href=\"#contenido\">Ir al contenido</a>");
			out.println(menu(req));
		}
		out.println("<main id=\"contenido\" tabindex=\"-1\"><header class=\"encabezado\">");
		if (acceso) {
			out.println("<p class=\"marca\">Administración de citas</p>");
		}
		out.println("<h1>" + esc(titulo) + "</h1></header>");
		if (req.getParameter("ok") != null) {
			out.println("<p class=\"ok\" role=\"status\">Los cambios se guardaron.</p>");
		}
		out.println("<div id=\"msg\" role=\"status\" aria-atomic=\"true\"></div>");
		out.println(cuerpo);
		out.println("</main></body></html>");
	}

	private static String menu(HttpServletRequest req) {
		StringBuilder sb = new StringBuilder("""
				<aside class="lateral">
				<a class="marca" href="/web/inicio">Administración de citas</a>
				<nav aria-label="Módulos">
				""");
		for (String[] enlace : MENU) {
			sb.append("<a href=\"").append(enlace[0]).append("\"");
			if (enlace[0].equals(req.getServletPath())) {
				sb.append(req.getPathInfo() == null && req.getQueryString() == null
						? " aria-current=\"page\"" : " aria-current=\"location\"");
			}
			sb.append(">").append(enlace[1]).append("</a>");
		}
		sb.append("</nav><div class=\"sesion\">");
		HttpSession sesion = req.getSession(false);
		Object usuario = sesion == null ? null : sesion.getAttribute(Sesion.USUARIO);
		if (usuario instanceof UsuarioSesion u) {
			sb.append("<span class=\"usuario\">").append(esc(u.email())).append("</span>");
			sb.append("<a href=\"/web/salir\">Cerrar sesión</a>");
		} else {
			sb.append("<a href=\"/web/login\">Iniciar sesión</a>");
		}
		return sb.append("</div></aside>").toString();
	}

	/** Escapa el texto: un nombre como <script>alert(1)</script> se muestra, no se ejecuta. */
	public static String esc(Object valor) {
		if (valor == null) {
			return "";
		}
		return valor.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
				.replace("\"", "&quot;").replace("'", "&#39;");
	}

	/** Parámetro del formulario o de la URL; null si no vino o está vacío. */
	public static String param(HttpServletRequest req, String nombre) {
		String valor = req.getParameter(nombre);
		return valor == null || valor.isBlank() ? null : valor.trim();
	}

	/** El ?id=5 de la URL; null si no vino. */
	public static Long id(HttpServletRequest req) {
		String valor = param(req, "id");
		return valor == null ? null : Long.valueOf(valor);
	}

	public static String error(String texto) {
		return "<p class=\"error\" role=\"alert\">" + esc(texto) + "</p>";
	}
}
