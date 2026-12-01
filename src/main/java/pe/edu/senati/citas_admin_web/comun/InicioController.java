package pe.edu.senati.citas_admin_web.comun;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** GET / : comprueba que la aplicación está viva y con qué perfil arrancó (estilo Spring, para comparar con los Servlets). */
@RestController
public class InicioController {

	private final Environment env;

	public InicioController(Environment env) {
		this.env = env;
	}

	@GetMapping("/")
	public Map<String, String> inicio() {
		Map<String, String> datos = new LinkedHashMap<>();
		datos.put("proyecto", "citas-admin-web");
		datos.put("perfil", String.join(",", env.getActiveProfiles()));
		datos.put("estado", "OK");
		return datos;
	}
}
