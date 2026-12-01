package pe.edu.senati.citas_admin_web.comun;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Ayudante de los Servlets: leer el JSON del body, responder JSON y sacar el id de la ruta.
 * Un @RestController hace todo esto solo; con Servlets lo hacemos nosotros.
 */
@Component
public class Json {

	private final ObjectMapper mapper; // el mismo convertidor JSON que usa Spring (Jackson)

	public Json(ObjectMapper mapper) {
		this.mapper = mapper;
	}

	/** Convierte el body de la petición en un objeto. Si el JSON está mal escrito: 400. */
	public <T> T leer(HttpServletRequest req, Class<T> tipo) {
		try {
			return mapper.readValue(req.getInputStream(), tipo);
		} catch (IOException e) {
			throw new IllegalArgumentException("El JSON enviado no es válido");
		}
	}

	/** Responde con un código HTTP y el objeto convertido a JSON. */
	public void enviar(HttpServletResponse resp, int estado, Object cuerpo) {
		try {
			resp.setStatus(estado);
			resp.setContentType("application/json");
			resp.setCharacterEncoding("UTF-8");
			mapper.writeValue(resp.getWriter(), cuerpo);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** Responde un error como { "status": 404, "message": "..." }. */
	public void error(HttpServletResponse resp, int estado, String mensaje) {
		Map<String, Object> cuerpo = new LinkedHashMap<>();
		cuerpo.put("status", estado);
		cuerpo.put("message", mensaje);
		enviar(resp, estado, cuerpo);
	}

	/** /api/servicios/5/... -> 5. /api/servicios -> null */
	public Long idDeRuta(HttpServletRequest req) {
		String[] partes = partes(req);
		if (partes.length == 0) {
			return null;
		}
		try {
			return Long.valueOf(partes[0]);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("El id de la ruta debe ser un número");
		}
	}

	/** /api/terapistas/5/servicios -> "servicios". /api/terapistas/5 -> null */
	public String subruta(HttpServletRequest req) {
		String[] partes = partes(req);
		return partes.length > 1 ? partes[1] : null;
	}

	private String[] partes(HttpServletRequest req) {
		String info = req.getPathInfo(); // lo que viene después de /api/servicios
		if (info == null || info.equals("/")) {
			return new String[0];
		}
		return info.substring(1).split("/");
	}
}
