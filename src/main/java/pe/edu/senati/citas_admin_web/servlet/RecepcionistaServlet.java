package pe.edu.senati.citas_admin_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.senati.citas_admin_web.comun.Json;
import pe.edu.senati.citas_admin_web.dao.RecepcionistaDao;
import pe.edu.senati.citas_admin_web.modelo.Recepcionista;

/**
 * Servlet de recepcionistas:
 * GET    /api/recepcionistas?turno=...
 * GET    /api/recepcionistas/{id}
 * GET    /api/recepcionistas/{id}/cuenta
 * PUT    /api/recepcionistas/{id}
 */
@WebServlet("/api/recepcionistas/*")
public class RecepcionistaServlet extends HttpServlet {

	private final RecepcionistaDao dao;
	private final Json json;

	public RecepcionistaServlet(RecepcionistaDao dao, Json json) {
		this.dao = dao;
		this.json = json;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
		try {
			Long id = json.idDeRuta(req);
			if (id == null) {
				String filtro = req.getParameter("turno");
				json.enviar(resp, 200, dao.listar(filtro));
				return;
			}
			if ("cuenta".equals(json.subruta(req))) {
				dao.cuenta(id).ifPresentOrElse(
						cuenta -> json.enviar(resp, 200, cuenta),
						() -> json.error(resp, 404, "No existe la recepcionista " + id));
				return;
			}
			dao.buscar(id).ifPresentOrElse(
					recepcionista -> json.enviar(resp, 200, recepcionista),
					() -> json.error(resp, 404, "No existe la recepcionista " + id));
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		}
	}

	@Override
	protected void doPut(HttpServletRequest req, HttpServletResponse resp) {
		try {
			Long id = json.idDeRuta(req);
			if (id == null) {
				json.error(resp, 400, "Falta el id en la ruta: /api/recepcionistas/{id}");
				return;
			}
			Recepcionista recepcionista = json.leer(req, Recepcionista.class);
			validarCambio(recepcionista);
			if (!dao.actualizar(id, recepcionista)) {
				json.error(resp, 404, "No existe la recepcionista " + id);
				return;
			}
			json.enviar(resp, 200, dao.buscar(id).orElseThrow());
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		} catch (DataIntegrityViolationException e) {
			json.error(resp, 409, "No se pudo guardar: un dato ya existe o un id no existe");
		}
	}

	/** Solo se revisan los campos que se pueden cambiar. */
	private void validarCambio(Recepcionista recepcionista) {
		if (recepcionista.getTelefono() != null && recepcionista.getTelefono().length() > 15) {
			throw new IllegalArgumentException("Teléfono: máximo 15 caracteres");
		}
		if (recepcionista.getTurno() == null || recepcionista.getTurno().isBlank()) {
			throw new IllegalArgumentException("Falta el campo Turno");
		}
		if (recepcionista.getTurno() != null && !recepcionista.getTurno().matches("MANANA|TARDE")) {
			throw new IllegalArgumentException("El turno es MANANA o TARDE");
		}
	}
}
