package pe.edu.senati.citas_admin_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import pe.edu.senati.citas_admin_web.comun.Json;

/** GET /api/estado: lee los datos que los listeners guardan en el ServletContext. */
@WebServlet("/api/estado")
public class EstadoServlet extends HttpServlet {

	private final Json json;

	public EstadoServlet(Json json) {
		this.json = json;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
		Map<String, Object> estado = new LinkedHashMap<>();
		estado.put("inicio", getServletContext().getAttribute("inicio"));
		estado.put("sesionesActivas", getServletContext().getAttribute("sesionesActivas"));
		json.enviar(resp, 200, estado);
	}
}
