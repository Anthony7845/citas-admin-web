package pe.edu.senati.citas_admin_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_admin_web.comun.Json;
import pe.edu.senati.citas_admin_web.dao.HibernateDao;

@WebServlet("/api/hibernate/*")
public class HibernateServlet extends HttpServlet {

	private final HibernateDao dao;
	private final Json json;

	public HibernateServlet(HibernateDao dao, Json json) {
		this.dao = dao;
		this.json = json;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
		String ruta = req.getPathInfo();
		if ("/estadisticas".equals(ruta)) {
			json.enviar(resp, 200, dao.resumen());
		} else if ("/primer-nivel".equals(ruta)) {
			primerNivel(req, resp);
		} else {
			json.error(resp, 404, "Ruta no encontrada");
		}
	}

	@Override
	protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
		if (!"/estadisticas".equals(req.getPathInfo())) {
			json.error(resp, 404, "Ruta no encontrada");
			return;
		}
		dao.reiniciar();
		resp.setStatus(204);
	}

	private void primerNivel(HttpServletRequest req, HttpServletResponse resp) {
		String parametro = req.getParameter("id");
		long id;
		try {
			id = parametro == null ? 1L : Long.parseLong(parametro);
		} catch (NumberFormatException e) {
			json.error(resp, 400, "El id debe ser un número entero positivo");
			return;
		}
		if (id <= 0) {
			json.error(resp, 400, "El id debe ser un número entero positivo");
			return;
		}
		dao.primerNivel(id).ifPresentOrElse(
				datos -> json.enviar(resp, 200, datos),
				() -> json.error(resp, 404, "No existe el parámetro " + id));
	}
}
