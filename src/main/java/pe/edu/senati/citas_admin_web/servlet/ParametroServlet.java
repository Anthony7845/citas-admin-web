package pe.edu.senati.citas_admin_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.senati.citas_admin_web.comun.Json;
import pe.edu.senati.citas_admin_web.dao.ParametroDao;
import pe.edu.senati.citas_admin_web.modelo.Parametro;

/**
 * Servlet de parámetros:
 *   GET    /api/parametros?clave=...
 *   GET    /api/parametros/{id}
 *   POST   /api/parametros
 *   PUT    /api/parametros/{id}
 *   DELETE /api/parametros/{id}
 */
@WebServlet("/api/parametros/*")
public class ParametroServlet extends HttpServlet {

	private final ParametroDao dao;
	private final Json json;

	public ParametroServlet(ParametroDao dao, Json json) {
		this.dao = dao;
		this.json = json;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
		try {
			Long id = json.idDeRuta(req);
			if (id == null) {
				String filtro = req.getParameter("clave");
				json.enviar(resp, 200, dao.listar(filtro));
				return;
			}
			dao.buscar(id).ifPresentOrElse(
					parametro -> json.enviar(resp, 200, parametro),
					() -> json.error(resp, 404, "No existe el parámetro " + id));
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
		try {
			Parametro parametro = json.leer(req, Parametro.class);
			validar(parametro);
			json.enviar(resp, 201, dao.crear(parametro));
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		} catch (DataIntegrityViolationException e) {
			json.error(resp, 409, "Ya existe un parámetro con esa clave");
		}
	}

	@Override
	protected void doPut(HttpServletRequest req, HttpServletResponse resp) {
		try {
			Long id = json.idDeRuta(req);
			if (id == null) {
				json.error(resp, 400, "Falta el id en la ruta: /api/parametros/{id}");
				return;
			}
			Parametro parametro = json.leer(req, Parametro.class);
			validar(parametro);
			if (!dao.actualizar(id, parametro)) {
				json.error(resp, 404, "No existe el parámetro " + id);
				return;
			}
			json.enviar(resp, 200, dao.buscar(id).orElseThrow());
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		} catch (DataIntegrityViolationException e) {
			json.error(resp, 409, "Ya existe un parámetro con esa clave");
		}
	}

	@Override
	protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
		try {
			Long id = json.idDeRuta(req);
			if (id == null || !dao.borrar(id)) {
				json.error(resp, 404, "No existe el parámetro " + id);
				return;
			}
			resp.setStatus(204); // 204: hecho, sin contenido
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		} catch (DataIntegrityViolationException e) {
			json.error(resp, 409, "No se puede borrar: otros registros lo usan");
		}
	}

	/** Con Servlets las validaciones se escriben a mano. */
	private void validar(Parametro parametro) {
		if (parametro.getClave() == null || parametro.getClave().isBlank()) {
			throw new IllegalArgumentException("Falta el campo Clave");
		}
		if (parametro.getClave() != null && parametro.getClave().length() > 40) {
			throw new IllegalArgumentException("Clave: máximo 40 caracteres");
		}
		if (parametro.getClave() != null && !parametro.getClave().matches("[A-Z_]+")) {
			throw new IllegalArgumentException("La clave va en MAYÚSCULAS y con _");
		}
		if (parametro.getValor() == null || parametro.getValor().isBlank()) {
			throw new IllegalArgumentException("Falta el campo Valor");
		}
		if (parametro.getValor() != null && parametro.getValor().length() > 100) {
			throw new IllegalArgumentException("Valor: máximo 100 caracteres");
		}
		if (parametro.getDescripcion() != null && parametro.getDescripcion().length() > 255) {
			throw new IllegalArgumentException("Descripción: máximo 255 caracteres");
		}
	}
}
