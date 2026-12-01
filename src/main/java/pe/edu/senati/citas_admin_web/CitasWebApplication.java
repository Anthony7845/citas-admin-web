package pe.edu.senati.citas_admin_web;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;

@SpringBootApplication
@ServletComponentScan // busca y registra las clases con @WebServlet, @WebFilter y @WebListener
public class CitasWebApplication {

	public static void main(String[] args) {
		// La misma hora en tu PC, en Codespaces y en la base H2 (hora de Perú)
		TimeZone.setDefault(TimeZone.getTimeZone("America/Lima"));
		SpringApplication.run(CitasWebApplication.class, args);
	}
}
