package pe.edu.senati.citas_admin_web.web;

import java.io.IOException;
import java.time.format.DateTimeParseException;
import java.util.List;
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
		StringBuilder html = new StringBuilder("""
				<form method="get" action="/web/parametros" class="filtros">
				<div class="campo"><label for="clave">Clave (empieza con)</label>
				<input type="text" id="clave" name="clave" value="%s"></div>
				<button type="submit">Filtrar</button>
				<a class="boton secundario" href="/web/parametros">Quitar filtro</a></form>
				""".formatted(Html.esc(filtro)));
		List<Parametro> parametros = dao.listar(filtro);
		if (parametros.isEmpty()) {
			html.append("<p class=\"tabla vacio\">No se encontraron parámetros.</p>");
		} else {
			html.append(tabla(parametros));
		}
		Html.enviar(req, resp, "Parámetros", html.toString());
	}

	private String tabla(List<Parametro> parametros) {
		StringBuilder html = new StringBuilder("""
				<div class="tabla" role="region" aria-label="Listado de parámetros" tabindex="0">
				<table class="tabla-listado"><thead><tr>
				<th scope="col">Id</th><th scope="col">Clave</th><th scope="col">Valor</th><th scope="col">Acciones</th>
				</tr></thead><tbody>
				""");
		for (Parametro parametro : parametros) {
			String clave = Html.esc(parametro.getClave());
			html.append("""
					<tr><td>%d</td><th scope="row" class="principal">%s</th><td>%s</td>
					<td><a class="boton secundario" href="/web/parametros?id=%d" aria-label="Ver parámetro %s">Ver</a></td></tr>
					""".formatted(parametro.getId(), clave, Html.esc(parametro.getValor()), parametro.getId(), clave));
		}
		return html.append("</tbody></table></div>").toString();
	}

	private void detalle(HttpServletRequest req, HttpServletResponse resp, Long id) throws IOException {
		Parametro parametro = dao.buscar(id).orElse(null);
		if (parametro == null) {
			resp.setStatus(404);
			Html.enviar(req, resp, "No encontrado", Html.error("No existe el parámetro " + id));
			return;
		}
		String html = """
				<div class="tabla"><table><tbody>
				<tr><th scope="row">Id</th><td>%d</td></tr>
				<tr><th scope="row">Clave</th><td>%s</td></tr>
				<tr><th scope="row">Valor</th><td>%s</td></tr>
				<tr><th scope="row">Descripción</th><td>%s</td></tr>
				</tbody></table></div>
				<div class="acciones acciones-finales">
				<a class="boton secundario" href="/web/parametros">Volver</a>
				<button type="button" class="peligro" onclick="if (confirm('¿Borrar este parámetro?'))
				api('DELETE', '/api/parametros/%d', null, '/web/parametros?ok', this)">Borrar</button>
				</div>
				""".formatted(id, Html.esc(parametro.getClave()), Html.esc(parametro.getValor()),
				Html.esc(parametro.getDescripcion()), id);
		Html.enviar(req, resp, parametro.getClave(), html);
	}
}
