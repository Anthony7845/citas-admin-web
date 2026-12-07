package pe.edu.senati.citas_admin_web.web;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_admin_web.comun.Html;
import pe.edu.senati.citas_admin_web.dao.RecepcionistaDao;
import pe.edu.senati.citas_admin_web.modelo.Recepcionista;

/**
 * Formulario de edición y acceso anterior al listado de recepcionistas:
 * GET /web/recepcionistas              reenvía al listado Thymeleaf
 * GET /web/recepcionistas/editar?id=5  formulario (al guardar: PUT /api/recepcionistas/5 con fetch)
 */
@WebServlet("/web/recepcionistas/*")
public class RecepcionistaWebServlet extends HttpServlet {

	private final RecepcionistaDao dao;

	public RecepcionistaWebServlet(RecepcionistaDao dao) {
		this.dao = dao;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
		try {
			if ("/editar".equals(req.getPathInfo())) {
				editar(req, resp);
			} else {
				req.getRequestDispatcher("/recepcionistas").forward(req, resp);
			}
		} catch (NumberFormatException e) {
			Html.enviar(req, resp, "Recepcionistas", Html.error("El identificador de la recepcionista debe ser un número."));
		}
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
		String html = """
				<form class="formulario" method="post" onsubmit="event.preventDefault();
					api('PUT', '/api/recepcionistas/%d', datosDe(this), '/web/recepcionistas?ok', event.submitter)">
				<div><label for="telefono">Teléfono</label>
				<input type="tel" id="telefono" name="telefono" maxlength="15" value="%s"></div>
				<div><label for="turno">Turno</label>
				<select id="turno" name="turno" required>%s</select></div>
				<div class="acciones">
				<button type="submit">Guardar</button>
				<a class="boton secundario" href="/web/recepcionistas">Cancelar</a>
				</div></form>
				""".formatted(id, Html.esc(recepcionista.getTelefono()), opcionesTurno(recepcionista.getTurno()));
		Html.enviar(req, resp, "Editar a " + nombreCompleto(recepcionista), html);
	}

	private String opcionesTurno(String turno) {
		return """
				<option value="MANANA"%s>Mañana</option>
				<option value="TARDE"%s>Tarde</option>
				""".formatted("MANANA".equals(turno) ? " selected" : "", "TARDE".equals(turno) ? " selected" : "");
	}

	private String nombreCompleto(Recepcionista recepcionista) {
		return recepcionista.getNombres() + " " + recepcionista.getApellidos();
	}
}
