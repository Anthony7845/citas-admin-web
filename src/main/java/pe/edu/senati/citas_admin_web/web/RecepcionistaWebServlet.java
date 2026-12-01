package pe.edu.senati.citas_admin_web.web;

import java.io.IOException;
import java.time.format.DateTimeParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_admin_web.comun.Html;
import pe.edu.senati.citas_admin_web.dao.RecepcionistaDao;
import pe.edu.senati.citas_admin_web.modelo.Recepcionista;

/**
 * Páginas de recepcionistas escritas con out.println (sin Thymeleaf):
 * GET /web/recepcionistas              lista
 * GET /web/recepcionistas/editar?id=5  formulario (al guardar: PUT /api/recepcionistas/5 con fetch)
 */
@WebServlet("/web/recepcionistas/*")
public class RecepcionistaWebServlet extends HttpServlet {

	private final RecepcionistaDao dao;

	public RecepcionistaWebServlet(RecepcionistaDao dao) {
		this.dao = dao;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		try {
			if ("/editar".equals(req.getPathInfo())) {
				editar(req, resp);
			} else {
				lista(req, resp);
			}
		} catch (NumberFormatException | DateTimeParseException e) {
			Html.enviar(req, resp, "Recepcionistas", Html.error("Revisa la URL: el número o la fecha no tiene un formato válido"));
		}
	}

	private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String filtro = Html.param(req, "turno");
		StringBuilder html = new StringBuilder();
		html.append("<form method=\"get\"><label>Turno</label><input type=\"text\" name=\"turno\" value=\"" + Html.esc(filtro) + "\"><button>Filtrar</button> <a href=\"/web/recepcionistas\">Quitar filtro</a></form>");

		html.append("<table><tr><th>Id</th><th>Usuario</th><th>Nombres</th><th>Apellidos</th><th>DNI</th><th>Teléfono</th><th>Turno</th><th>Acción</th></tr>");
		for (Recepcionista recepcionista : dao.listar(filtro)) {
			html.append("<tr><td>" + recepcionista.getId() + "</td>"
					+ "<td>" + Html.esc(recepcionista.getUsuarioId()) + "</td>"
					+ "<td>" + Html.esc(recepcionista.getNombres()) + "</td>"
					+ "<td>" + Html.esc(recepcionista.getApellidos()) + "</td>"
					+ "<td>" + Html.esc(recepcionista.getDni()) + "</td>"
					+ "<td>" + Html.esc(recepcionista.getTelefono()) + "</td>"
					+ "<td>" + Html.esc(recepcionista.getTurno()) + "</td>"
					+ "<td><a href=\"/web/recepcionistas/editar?id=" + recepcionista.getId() + "\">Editar</a></td>"
					+ "</tr>");
		}
		html.append("</table>");
		Html.enviar(req, resp, "Recepcionistas", html.toString());
	}

	/** Formulario con los datos actuales. Al guardar, el JavaScript envía PUT /api/recepcionistas/{id} con fetch. */
	private void editar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		Long id = Html.id(req);
		Recepcionista recepcionista = id == null ? null : dao.buscar(id).orElse(null);
		if (recepcionista == null) {
			resp.setStatus(404);
			Html.enviar(req, resp, "No encontrado", Html.error("No existe ese registro"));
			return;
		}
		String html = "<form onsubmit=\"event.preventDefault(); "
				+ "api('PUT', '/api/recepcionistas/" + id + "', datosDe(this), '/web/recepcionistas?ok')\">"
				+ "<label>Teléfono</label><input type=\"text\" name=\"telefono\" value=\"" + Html.esc(recepcionista.getTelefono()) + "\">"
				+ "<label>Turno</label><input type=\"text\" name=\"turno\" value=\"" + Html.esc(recepcionista.getTurno()) + "\">"
				+ "<br><button>Guardar</button> <a href=\"/web/recepcionistas\">Cancelar</a></form>";
		Html.enviar(req, resp, "Editar: " + recepcionista.getNombres() + " " + recepcionista.getApellidos(), html);
	}
}
