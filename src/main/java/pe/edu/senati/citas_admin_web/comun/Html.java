package pe.edu.senati.citas_admin_web.comun;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import pe.edu.senati.citas_admin_web.modelo.UsuarioSesion;

/**
 * Ayuda para escribir páginas HTML desde un Servlet: cabecera, menú, pie, estilos y un poco de JavaScript.
 * Todo el HTML se arma con texto en Java. En la clase 4, Thymeleaf reemplaza esta clase por plantillas .html
 */
public final class Html {

	/** Enlaces del menú: ruta y texto. */
	private static final String[][] MENU = {
			{"/web/inicio", "Inicio"},
			{"/web/parametros", "Parámetros"},
			{"/web/recepcionistas", "Recepcionistas"},
			{"/web/usuarios", "Usuarios"},
			{"/web/horarios", "Horarios"}
	};

	private static final String ESTILOS = """
			body { font-family: Segoe UI, Arial, sans-serif; margin: 0; background: #F3F4F6; color: #111827; }
			nav { background: #1E3A8A; padding: 10px 20px; display: flex; gap: 16px; align-items: center; }
			nav a { color: white; text-decoration: none; font-weight: 600; }
			nav .usuario { margin-left: auto; color: #BFDBFE; }
			main { max-width: 1000px; margin: 20px auto; background: white; padding: 20px 28px; border-radius: 10px; }
			table { border-collapse: collapse; width: 100%; }
			th, td { border-bottom: 1px solid #E5E7EB; padding: 6px 8px; text-align: left; }
			th { background: #EFF6FF; }
			label { display: block; margin-top: 10px; font-weight: 600; }
			input, select { padding: 6px; width: 100%; max-width: 360px; }
			input[type=checkbox] { width: auto; }
			button, .boton { background: #2563EB; color: white; border: 0; padding: 7px 14px; border-radius: 6px;
					cursor: pointer; text-decoration: none; display: inline-block; margin-top: 10px; }
			.peligro { background: #DC2626; }
			.ok { background: #DCFCE7; color: #166534; padding: 8px; border-radius: 6px; }
			.error { background: #FEE2E2; color: #991B1B; padding: 8px; border-radius: 6px; }
			footer { text-align: center; color: #6B7280; font-size: 13px; margin: 20px; }
			""";

	/** fetch() para llamar a la API con PUT o DELETE (un formulario HTML solo sabe hacer GET y POST). */
	private static final String SCRIPT = """
			async function api(metodo, url, datos, volverA) {
				const opciones = { method: metodo, headers: {} };
				if (datos) {
					opciones.headers["Content-Type"] = "application/json";
					opciones.body = JSON.stringify(datos);
				}
				const r = await fetch(url, opciones);   // la cookie JSESSIONID va sola
				if (r.ok) { location.href = volverA; return; }
				let texto = "Error " + r.status;
				try { texto = (await r.json()).message; } catch (e) { }
				const caja = document.getElementById("msg");
				caja.textContent = texto;
				caja.className = "error";
			}
			function datosDe(form) {                // formulario -> objeto para el JSON
				const datos = Object.fromEntries(new FormData(form));
				for (const k in datos) { if (datos[k] === "") datos[k] = null; }
				form.querySelectorAll("input[type=checkbox]").forEach(c => datos[c.name] = c.checked);
				return datos;
			}
			""";

	private Html() {
	}

	/** Escribe la página completa: cabecera + menú + cuerpo + pie. */
	public static void enviar(HttpServletRequest req, HttpServletResponse resp, String titulo, String cuerpo) throws IOException {
		resp.setContentType("text/html;charset=UTF-8");
		PrintWriter out = resp.getWriter();
		out.println("<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"UTF-8\">");
		out.println("<title>" + esc(titulo) + " · citas-admin-web</title>");
		out.println("<style>" + ESTILOS + "</style></head><body>");
		out.println(menu(req));
		out.println("<main><h1>" + esc(titulo) + "</h1>");
		if (req.getParameter("ok") != null) {
			out.println("<p class=\"ok\">Listo: los cambios se guardaron.</p>");
		}
		out.println("<p id=\"msg\"></p>");
		out.println(cuerpo);
		out.println("</main><footer>citas-admin-web · página escrita con out.println desde un Servlet</footer>");
		out.println("<script>" + SCRIPT + "</script></body></html>");
	}

	private static String menu(HttpServletRequest req) {
		StringBuilder sb = new StringBuilder("<nav>");
		for (String[] enlace : MENU) {
			sb.append("<a href=\"").append(enlace[0]).append("\">").append(enlace[1]).append("</a>");
		}
		HttpSession sesion = req.getSession(false);
		Object usuario = sesion == null ? null : sesion.getAttribute(Sesion.USUARIO);
		if (usuario instanceof UsuarioSesion u) {
			sb.append("<span class=\"usuario\">").append(esc(u.email())).append(" (").append(esc(u.rol())).append(")</span>");
			sb.append("<a href=\"/web/salir\">Salir</a>");
		} else {
			sb.append("<a class=\"usuario\" href=\"/web/login\">Iniciar sesión</a>");
		}
		return sb.append("</nav>").toString();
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
		return "<p class=\"error\">" + esc(texto) + "</p>";
	}
}
