package pe.edu.senati.citas_admin_web.web;

import java.io.IOException;
import java.time.format.DateTimeParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_admin_web.comun.Html;
import pe.edu.senati.citas_admin_web.dao.ParametroDao;
import pe.edu.senati.citas_admin_web.modelo.Parametro;

/**
 * Páginas de parámetros escritas con out.println (sin Thymeleaf):
 *   GET /web/parametros       lista
 *   GET /web/parametros?id=5  detalle  (botón: DELETE /api/parametros/5 con fetch)
 */
@WebServlet("/web/parametros")
public class ParametroWebServlet extends HttpServlet {

	private final ParametroDao dao;

	public ParametroWebServlet(ParametroDao dao) {
		this.dao = dao;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		try {
			Long id = Html.id(req);
			if (id == null) {
				lista(req, resp);
			} else {
				detalle(req, resp, id);
			}
		} catch (NumberFormatException | DateTimeParseException e) {
			Html.enviar(req, resp, "Parámetros", Html.error("Revisa la URL: el número o la fecha no tiene un formato válido"));
		}
	}

	private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String filtro = Html.param(req, "clave");
		StringBuilder html = new StringBuilder();
		html.append("<form method=\"get\"><label>Clave (empieza con)</label><input type=\"text\" name=\"clave\" value=\"" + Html.esc(filtro) + "\"><button>Filtrar</button> <a href=\"/web/parametros\">Quitar filtro</a></form>");
		html.append("<table><tr><th>Id</th><th>Clave</th><th>Valor</th><th>Acción</th></tr>");
		for (Parametro parametro : dao.listar(filtro)) {
			html.append("<tr><td>" + parametro.getId() + "</td>"
					+ "<td>" + Html.esc(parametro.getClave()) + "</td>"
					+ "<td>" + Html.esc(parametro.getValor()) + "</td>"
					+ "<td><a href=\"/web/parametros?id=" + parametro.getId() + "\">Ver</a></td>"
					+ "</tr>");
		}
		html.append("</table>");
		Html.enviar(req, resp, "Parámetros", html.toString());
	}

	private void detalle(HttpServletRequest req, HttpServletResponse resp, Long id) throws IOException {
		Parametro parametro = dao.buscar(id).orElse(null);
		if (parametro == null) {
			resp.setStatus(404);
			Html.enviar(req, resp, "No encontrado", Html.error("No existe el parámetro " + id));
			return;
		}
		StringBuilder html = new StringBuilder("<table>"
				+ "<tr><th>Id</th><td>" + parametro.getId() + "</td></tr>"
				+ "<tr><th>Clave</th><td>" + Html.esc(parametro.getClave()) + "</td></tr>"
				+ "<tr><th>Valor</th><td>" + Html.esc(parametro.getValor()) + "</td></tr>"
				+ "<tr><th>Descripción</th><td>" + Html.esc(parametro.getDescripcion()) + "</td></tr>"
				+ "</table>");
		// DELETE con fetch: un formulario no puede enviar DELETE
		html.append("<button class=\"peligro\" onclick=\"if (confirm('¿Borrar este registro?')) "
				+ "api('DELETE', '/api/parametros/" + id + "', null, '/web/parametros?ok')\">Borrar</button>");
		html.append(" <a class=\"boton\" href=\"/web/parametros\">Volver</a>");
		Html.enviar(req, resp, parametro.getClave(), html.toString());
	}
}
