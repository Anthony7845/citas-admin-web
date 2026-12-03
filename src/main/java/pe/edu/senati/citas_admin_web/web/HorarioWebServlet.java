package pe.edu.senati.citas_admin_web.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import pe.edu.senati.citas_admin_web.comun.Html;
import pe.edu.senati.citas_admin_web.dao.HorarioDao;
import pe.edu.senati.citas_admin_web.dto.HorarioDTO;
import pe.edu.senati.citas_admin_web.dto.ReporteDTO;

/** Lista HTML con filtro GET; los botones llaman a DELETE /api/horarios/{id} con fetch. */
@WebServlet("/web/horarios/*")
public class HorarioWebServlet extends HttpServlet {

	private static final Locale ESPANOL = Locale.forLanguageTag("es-PE");
	/** La misma consulta nativa de HorarioDao.reporte(), visible para compararla con la consola. */
	private static final String SQL_REPORTE = """
			SELECT CONCAT(t.nombres, ' ', t.apellidos), COUNT(*)
			FROM horarios h JOIN terapistas t ON t.id = h.terapista_id
			GROUP BY t.id, t.nombres, t.apellidos
			ORDER BY 2 DESC
			""";
	private final HorarioDao dao;

	public HorarioWebServlet(HorarioDao dao) {
		this.dao = dao;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String ruta = req.getPathInfo();
		if ("/reporte".equals(ruta) || "/reporte/".equals(ruta)) {
			reporte(req, resp);
			return;
		}
		if (ruta != null && !ruta.equals("/")) {
			resp.setStatus(404);
			Html.enviar(req, resp, "Horarios", Html.error("No existe esa página de horarios"));
			return;
		}
		String filtro = Html.param(req, "terapistaId");
		StringBuilder html = new StringBuilder(formulario(filtro));
		html.append("<p><a class=\"boton\" href=\"/web/horarios/reporte\">"
				+ "Ver reporte: días de atención por terapista</a></p>");
		try {
			Long terapistaId = filtro == null ? null : Long.valueOf(filtro);
			List<HorarioDTO> horarios = dao.listar(terapistaId);
			if (horarios.isEmpty()) {
				html.append("<p class=\"tabla vacio\">No se encontraron horarios para este terapista.</p>");
			} else {
				html.append(tabla(horarios));
			}
		} catch (NumberFormatException e) {
			html.append(Html.error("Revisa el filtro: el número no tiene un formato válido"));
		}
		Html.enviar(req, resp, "Horarios", html.toString());
	}

	/** Reto 3: muestra los resultados del DAO y el SQL nativo que los produce. */
	private void reporte(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		StringBuilder html = new StringBuilder("""
				<div class="tabla" role="region" aria-label="Días de atención por terapista" tabindex="0">
				<table><thead><tr><th scope="col">Nombre</th><th scope="col">Días</th></tr></thead><tbody>
				""");
		List<ReporteDTO> filas = dao.reporte();
		for (ReporteDTO fila : filas) {
			html.append("<tr><th scope=\"row\">").append(Html.esc(fila.nombre()))
					.append("</th><td>").append(Html.esc(fila.cantidad())).append("</td></tr>");
		}
		if (filas.isEmpty()) {
			html.append("<tr><td colspan=\"2\">No hay horarios registrados.</td></tr>");
		}
		html.append("</tbody></table></div><h2>El SQL nativo</h2>")
				.append("<pre style=\"white-space:pre-wrap;overflow-wrap:anywhere\"><code>")
				.append(Html.esc(SQL_REPORTE)).append("</code></pre>")
				.append("<p><a class=\"boton secundario\" href=\"/web/horarios\">Volver</a></p>");
		Html.enviar(req, resp, "Días de atención por terapista", html.toString());
	}

	private String formulario(String filtro) {
		return """
				<form method="get" action="/web/horarios" class="filtros">
				<div class="campo"><label for="terapistaId">Terapista (ID)</label>
				<input type="number" id="terapistaId" name="terapistaId" value="%s"></div>
				<button type="submit">Filtrar</button>
				<a class="boton secundario" href="/web/horarios">Quitar filtro</a></form>
				""".formatted(Html.esc(filtro));
	}

	private String tabla(List<HorarioDTO> horarios) {
		StringBuilder html = new StringBuilder("""
				<div class="tabla" role="region" aria-label="Listado de horarios" tabindex="0">
				<table class="tabla-listado"><thead><tr>
				<th scope="col">Id</th><th scope="col">Terapista</th><th scope="col">Día</th>
				<th scope="col">Hora de inicio</th><th scope="col">Hora de fin</th><th scope="col">Acción</th>
				</tr></thead><tbody>
				""");
		for (HorarioDTO horario : horarios) {
			String dia = DayOfWeek.of(horario.diaSemana()).getDisplayName(TextStyle.FULL, ESPANOL);
			html.append("""
					<tr><td>%d</td><th scope="row" class="principal">%s</th><td>%s</td><td>%s</td><td>%s</td>
					<td><button type="button" class="peligro" aria-label="Borrar horario %d"
					onclick="if (confirm('¿Borrar este horario?')) api('DELETE', '/api/horarios/%d', null, location.href, this)">Borrar</button></td></tr>
					""".formatted(horario.id(), Html.esc(horario.terapista()), Html.esc(dia),
					Html.esc(horario.horaInicio()), Html.esc(horario.horaFin()), horario.id(), horario.id()));
		}
		return html.append("</tbody></table></div>").toString();
	}
}
