package pe.edu.senati.citas_admin_web.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import pe.edu.senati.citas_admin_web.comun.Html;
import pe.edu.senati.citas_admin_web.dao.HorarioDao;
import pe.edu.senati.citas_admin_web.modelo.Horario;

/** Lista HTML con filtro GET; los botones llaman a DELETE /api/horarios/{id} con fetch. */
@WebServlet("/web/horarios")
public class HorarioWebServlet extends HttpServlet {

	private final HorarioDao dao;

	public HorarioWebServlet(HorarioDao dao) {
		this.dao = dao;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String filtro = Html.param(req, "terapistaId");
		StringBuilder html = new StringBuilder(formulario(filtro));
		try {
			Long terapistaId = filtro == null ? null : Long.valueOf(filtro);
			List<Horario> horarios = dao.listar(terapistaId);
			html.append("<div style=\"overflow-x:auto\"><table><thead><tr>"
					+ "<th>Id</th><th>Terapista</th><th>Día (1 = lunes ... 7 = domingo)</th>"
					+ "<th>Hora de inicio</th><th>Hora de fin</th><th>Acción</th>"
					+ "</tr></thead><tbody>");
			for (Horario horario : horarios) {
				html.append("<tr><td>").append(horario.getId()).append("</td>")
						.append("<td>").append(Html.esc(horario.getTerapistaId())).append("</td>")
						.append("<td>").append(Html.esc(horario.getDiaSemana())).append("</td>")
						.append("<td>").append(Html.esc(horario.getHoraInicio())).append("</td>")
						.append("<td>").append(Html.esc(horario.getHoraFin())).append("</td>")
						.append("<td><button type=\"button\" class=\"peligro\" onclick=\"if (confirm('¿Borrar este horario?')) ")
						.append("api('DELETE', '/api/horarios/").append(horario.getId())
						.append("', null, location.href)\">Borrar</button></td></tr>");
			}
			if (horarios.isEmpty()) {
				html.append("<tr><td colspan=\"6\">No se encontraron horarios para este terapista.</td></tr>");
			}
			html.append("</tbody></table></div>");
		} catch (NumberFormatException e) {
			html.append(Html.error("Revisa el filtro: el número no tiene un formato válido"));
		}
		Html.enviar(req, resp, "Horarios", html.toString());
	}

	private String formulario(String filtro) {
		return "<form method=\"get\" action=\"/web/horarios\">"
				+ "<label for=\"terapistaId\">Terapista (id)</label>"
				+ "<input type=\"number\" id=\"terapistaId\" name=\"terapistaId\" value=\""
				+ Html.esc(filtro) + "\">"
				+ "<button type=\"submit\">Filtrar</button> "
				+ "<a href=\"/web/horarios\">Quitar filtro</a></form>";
	}
}
