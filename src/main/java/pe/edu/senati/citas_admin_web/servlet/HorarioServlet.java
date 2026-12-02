package pe.edu.senati.citas_admin_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import pe.edu.senati.citas_admin_web.comun.Json;
import pe.edu.senati.citas_admin_web.dao.HorarioDao;
import pe.edu.senati.citas_admin_web.dao.HorarioRechazadaException;
import pe.edu.senati.citas_admin_web.dto.HorarioNuevaDTO;

/** Horarios con DTO y GET /api/horarios/dias para el reporte con SQL nativo. */
@WebServlet("/api/horarios/*")
public class HorarioServlet extends HttpServlet {

	private final HorarioDao dao;
	private final Json json;

	public HorarioServlet(HorarioDao dao, Json json) {
		this.dao = dao;
		this.json = json;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
		try {
			if ("/dias".equals(req.getPathInfo())) {
				json.enviar(resp, 200, dao.reporte());
				return;
			}
			if (!rutaValida(req, resp)) {
				return;
			}
			Long id = json.idDeRuta(req);
			if (id == null) {
				json.enviar(resp, 200, dao.listar(filtroTerapista(req)));
				return;
			}
			dao.buscar(id).ifPresentOrElse(
					horario -> json.enviar(resp, 200, horario),
					() -> json.error(resp, 404, "No existe el horario " + id));
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
		try {
			if (!rutaValida(req, resp)) {
				return;
			}
			if (json.idDeRuta(req) != null) {
				resp.setHeader("Allow", "GET, HEAD, DELETE, OPTIONS");
				json.error(resp, 405, "Para crear un horario usa POST /api/horarios");
				return;
			}
			HorarioNuevaDTO horario = json.leer(req, HorarioNuevaDTO.class);
			validar(horario);
			json.enviar(resp, 201, dao.crear(horario));
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		} catch (HorarioRechazadaException e) {
			json.error(resp, e.getEstado(), e.getMessage());
		} catch (DuplicateKeyException e) {
			json.error(resp, 409, "Ese terapista ya tiene un horario ese día y a esa hora");
		} catch (DataIntegrityViolationException e) {
			json.error(resp, 409, "No se puede crear el horario: verifica que el terapista exista");
		}
	}

	@Override
	protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
		try {
			if (!rutaValida(req, resp)) {
				return;
			}
			Long id = json.idDeRuta(req);
			if (id == null || !dao.borrar(id)) {
				json.error(resp, 404, "No existe el horario " + id);
				return;
			}
			resp.setStatus(204);
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		} catch (DataIntegrityViolationException e) {
			json.error(resp, 409, "No se puede borrar: otros registros lo usan");
		}
	}

	private boolean rutaValida(HttpServletRequest req, HttpServletResponse resp) {
		String ruta = req.getPathInfo();
		if (ruta != null && !ruta.equals("/") && !ruta.matches("/[^/]+/?")) {
			json.error(resp, 404, "No existe esa ruta de horarios");
			return false;
		}
		return true;
	}

	private Long filtroTerapista(HttpServletRequest req) {
		String valor = req.getParameter("terapistaId");
		if (valor == null) {
			return null;
		}
		try {
			return Long.valueOf(valor);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("El terapistaId debe ser un número");
		}
	}

	/** Con Servlets las validaciones se escriben a mano. */
	private void validar(HorarioNuevaDTO horario) {
		if (horario == null) {
			throw new IllegalArgumentException("El JSON enviado debe ser un horario");
		}
		if (horario.terapistaId() == null) {
			throw new IllegalArgumentException("Falta el campo Terapista");
		}
		if (horario.terapistaId() <= 0) {
			throw new IllegalArgumentException("El Terapista debe tener un id mayor que cero");
		}
		if (horario.diaSemana() == null) {
			throw new IllegalArgumentException("Falta el campo Día (1 = lunes ... 7 = domingo)");
		}
		if (horario.diaSemana() < 1 || horario.diaSemana() > 7) {
			throw new IllegalArgumentException("Día (1 = lunes ... 7 = domingo): debe estar entre 1 y 7");
		}
		if (horario.horaInicio() == null) {
			throw new IllegalArgumentException("Falta el campo Hora de inicio");
		}
		if (horario.horaFin() == null) {
			throw new IllegalArgumentException("Falta el campo Hora de fin");
		}
		if (!horario.horaInicio().isBefore(horario.horaFin())) {
			throw new IllegalArgumentException("La hora de inicio debe ser anterior a la hora de fin");
		}
	}
}
