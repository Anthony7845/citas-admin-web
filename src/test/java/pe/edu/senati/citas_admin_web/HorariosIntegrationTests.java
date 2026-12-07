package pe.edu.senati.citas_admin_web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletContext;
import jakarta.persistence.EntityManagerFactory;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import pe.edu.senati.citas_admin_web.dao.HorarioDao;

import static org.assertj.core.api.Assertions.assertThat;

/** Prueba HTTP real: Tomcat registra los @WebServlet y @WebListener; la persistencia usa H2. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"spring.datasource.url=jdbc:h2:mem:horarios_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password="
})
@ActiveProfiles("demo")
@Import(HorariosIntegrationTests.SesionesDePrueba.class)
@Sql({"/db/h2/schema.sql", "/db/h2/data.sql"})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class HorariosIntegrationTests {

	private static final String NUEVO = """
			{"terapistaId":2,"diaSemana":7,"horaInicio":"09:00","horaFin":"13:00"}
			""";
	private static final String ADMIN = """
			{"email":"admin@terapias.pe","password":"Clave123"}
			""";

	@LocalServerPort
	private int puerto;

	@Autowired
	private ObjectMapper mapper;

	@Autowired
	private ServletContext contexto;

	@Autowired
	private EntityManagerFactory entityManagerFactory;

	@Autowired
	private HorarioDao horarioDao;

	private HttpClient cliente;

	@BeforeEach
	void prepararCliente() throws Exception {
		cliente = nuevoCliente();
		// Después de integrar c1-usuarios, las peticiones deben llevar la sesión ADMIN.
		if (hayLogin()) {
			assertThat(abrirSesion(cliente).statusCode()).isEqualTo(200);
		}
	}

	@AfterEach
	void cerrarSesionAdmin() throws Exception {
		if (hayLogin()) {
			cerrarSesion(cliente);
		}
	}

	@Test
	void listaTodosYFiltraLosSeisHorariosDeMaria() throws Exception {
		HttpResponse<String> todos = pedir("GET", "/api/horarios", null);
		assertThat(todos.statusCode()).isEqualTo(200);
		assertThat(json(todos).size()).isEqualTo(31);

		HttpResponse<String> filtrados = pedir("GET", "/api/horarios?terapistaId=1", null);
		assertThat(filtrados.statusCode()).isEqualTo(200);
		assertThat(json(filtrados).size()).isEqualTo(6);
		for (JsonNode horario : json(filtrados)) {
			assertThat(horario.path("terapista").asText()).isEqualTo("María Gutiérrez León");
			assertThat(horario.has("terapistaId")).isFalse();
		}

		HttpResponse<String> vacios = pedir("GET", "/api/horarios?terapistaId=99999", null);
		assertThat(vacios.statusCode()).isEqualTo(200);
		assertThat(json(vacios).isEmpty()).isTrue();
	}

	@Test
	void buscaPorIdYDevuelve404SiNoExiste() throws Exception {
		HttpResponse<String> respuesta = pedir("GET", "/api/horarios/1", null);
		assertThat(respuesta.statusCode()).isEqualTo(200);
		assertThat(respuesta.headers().firstValue("Content-Type").orElse("")).contains("application/json");
		assertThat(json(respuesta).path("id").asLong()).isEqualTo(1);
		assertThat(json(respuesta).path("horaInicio").asText()).isEqualTo("08:00:00");
		assertThat(json(respuesta).path("terapista").asText()).isEqualTo("María Gutiérrez León");
		assertThat(json(respuesta).size()).isEqualTo(5);
		assertError(pedir("GET", "/api/horarios/99999", null), 404, "No existe el horario 99999");
	}

	@Test
	void rechazaIdYFiltroQueNoSonNumeros() throws Exception {
		assertError(pedir("GET", "/api/horarios/abc", null), 400,
				"El id de la ruta debe ser un número");
		assertError(pedir("DELETE", "/api/horarios/abc", null), 400,
				"El id de la ruta debe ser un número");
		assertError(pedir("GET", "/api/horarios?terapistaId=abc", null), 400,
				"El terapistaId debe ser un número");
	}

	@Test
	void creaDetectaDuplicadoYBorraElHorario() throws Exception {
		HttpResponse<String> creado = pedir("POST", "/api/horarios", NUEVO);
		assertThat(creado.statusCode()).isEqualTo(201);
		assertThat(json(creado).path("terapista").asText()).isEqualTo("Carlos Paredes Ríos");
		long id = json(creado).path("id").asLong();
		assertThat(id).isGreaterThan(31);
		assertThat(json(pedir("GET", "/api/horarios/" + id, null)).path("horaFin").asText())
				.isEqualTo("13:00:00");
		assertError(pedir("POST", "/api/horarios", NUEVO), 409,
				"Ese terapista ya tiene un horario ese día y a esa hora");

		HttpResponse<String> borrado = pedir("DELETE", "/api/horarios/" + id, null);
		assertThat(borrado.statusCode()).isEqualTo(204);
		assertThat(borrado.body()).isEmpty();
		assertThat(pedir("GET", "/api/horarios/" + id, null).statusCode()).isEqualTo(404);
		assertThat(pedir("DELETE", "/api/horarios/" + id, null).statusCode()).isEqualTo(404);
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"null", "{}", "{mal escrito}",
			"{\"diaSemana\":1,\"horaInicio\":\"09:00\",\"horaFin\":\"13:00\"}",
			"{\"terapistaId\":0,\"diaSemana\":1,\"horaInicio\":\"09:00\",\"horaFin\":\"13:00\"}",
			"{\"terapistaId\":2,\"horaInicio\":\"09:00\",\"horaFin\":\"13:00\"}",
			"{\"terapistaId\":2,\"diaSemana\":0,\"horaInicio\":\"09:00\",\"horaFin\":\"13:00\"}",
			"{\"terapistaId\":2,\"diaSemana\":9,\"horaInicio\":\"09:00\",\"horaFin\":\"13:00\"}",
			"{\"terapistaId\":2,\"diaSemana\":7,\"horaFin\":\"13:00\"}",
			"{\"terapistaId\":2,\"diaSemana\":7,\"horaInicio\":\"09:00\"}",
			"{\"terapistaId\":2,\"diaSemana\":7,\"horaInicio\":\"25:00\",\"horaFin\":\"13:00\"}",
			"{\"terapistaId\":2,\"diaSemana\":7,\"horaInicio\":\"13:00\",\"horaFin\":\"09:00\"}",
			"{\"terapistaId\":2,\"diaSemana\":7,\"horaInicio\":\"09:00\",\"horaFin\":\"09:00\"}"
	})
	void rechazaHorariosInvalidos(String cuerpo) throws Exception {
		HttpResponse<String> respuesta = pedir("POST", "/api/horarios", cuerpo);
		assertThat(respuesta.statusCode()).isEqualTo(400);
		assertThat(json(respuesta).path("status").asInt()).isEqualTo(400);
		assertThat(json(respuesta).path("message").asText()).isNotBlank();
		assertThat(json(pedir("GET", "/api/horarios", null)).size()).isEqualTo(31);
	}

	@Test
	void crearIgnoraElIdRecibidoSinSobrescribirUnHorarioExistente() throws Exception {
		JsonNode original = json(pedir("GET", "/api/horarios/1", null));
		HttpResponse<String> creado = pedir("POST", "/api/horarios",
				NUEVO.replace("{", "{\"id\":1,"));
		assertThat(creado.statusCode()).isEqualTo(201);
		long id = json(creado).path("id").asLong();
		assertThat(id).isGreaterThan(31);
		assertThat(json(pedir("GET", "/api/horarios/1", null))).isEqualTo(original);
		assertThat(pedir("DELETE", "/api/horarios/" + id, null).statusCode()).isEqualTo(204);
	}

	@Test
	void distingueUnTerapistaInexistenteDeUnHorarioDuplicado() throws Exception {
		assertError(pedir("POST", "/api/horarios", NUEVO.replace("\"terapistaId\":2", "\"terapistaId\":99999")),
				400, "No existe: revisa terapista");
	}

	@Test
	void listarTraeHorariosYTerapistasEnUnSoloSelectSinNMasUno() {
		var estadisticas = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
		assertThat(estadisticas.isStatisticsEnabled()).isTrue();
		long antes = estadisticas.getPrepareStatementCount();
		var horarios = horarioDao.listar(null);
		assertThat(horarios).hasSize(31);
		assertThat(horarios.stream().map(horario -> horario.terapista()).distinct().count()).isEqualTo(6);
		assertThat(estadisticas.getPrepareStatementCount() - antes).isEqualTo(1);
	}

	@Test
	void reporteNativoCuentaLosHorariosYReflejaLasAltasYBajas() throws Exception {
		HttpResponse<String> respuesta = pedir("GET", "/api/horarios/dias", null);
		assertThat(respuesta.statusCode()).isEqualTo(200);
		JsonNode reporte = json(respuesta);
		assertThat(reporte.size()).isEqualTo(6);
		long total = 0;
		long anterior = Long.MAX_VALUE;
		for (JsonNode fila : reporte) {
			long cantidad = fila.path("cantidad").asLong();
			assertThat(fila.path("nombre").asText()).isNotBlank();
			assertThat(cantidad).isLessThanOrEqualTo(anterior);
			assertThat(fila.path("total").isNull()).isTrue();
			assertThat(cantidad).isEqualTo(fila.path("nombre").asText().equals("Diego Ramírez Soto") ? 1 : 6);
			total += cantidad;
			anterior = cantidad;
		}
		assertThat(total).isEqualTo(31);

		HttpResponse<String> creado = pedir("POST", "/api/horarios", NUEVO);
		assertThat(creado.statusCode()).isEqualTo(201);
		for (JsonNode fila : json(pedir("GET", "/api/horarios/dias", null))) {
			if (fila.path("nombre").asText().equals("Carlos Paredes Ríos")) {
				assertThat(fila.path("cantidad").asLong()).isEqualTo(7);
			}
		}
		assertThat(pedir("DELETE", "/api/horarios/" + json(creado).path("id").asLong(), null).statusCode())
				.isEqualTo(204);
	}

	@Test
	void reporteNativoTambienExigeUnaSesionAdmin() throws Exception {
		assertThat(pedir(nuevoCliente(), "GET", "/api/horarios/dias", null).statusCode()).isEqualTo(401);
	}

	@Test
	void unaSubrutaNoPuedeLeerCrearNiBorrarUnHorario() throws Exception {
		for (String metodo : new String[] {"GET", "POST", "DELETE"}) {
			assertThat(pedir(metodo, "/api/horarios/1/otra", NUEVO).statusCode()).isEqualTo(404);
		}
		assertThat(pedir("GET", "/api/horarios/1", null).statusCode()).isEqualTo(200);
		assertThat(pedir("POST", "/api/horarios/1", NUEVO).statusCode()).isEqualTo(405);
	}

	@Test
	void estadoMuestraElInicioYCuentaLaCreacionYCierreDeSesionesReales() throws Exception {
		HttpResponse<String> inicial = pedir("GET", "/api/estado", null);
		assertThat(inicial.statusCode()).isEqualTo(200);
		String inicio = json(inicial).path("inicio").asText();
		assertThat(LocalDateTime.parse(inicio)).isNotNull();
		int sesiones = json(inicial).path("sesionesActivas").asInt();

		HttpClient primeraSesion = nuevoCliente();
		HttpClient otroCliente = nuevoCliente();
		try {
			HttpResponse<String> sesion = abrirSesion(primeraSesion);
			assertThat(sesion.headers().firstValue("Set-Cookie").orElse("")).contains("JSESSIONID");
			assertSesiones(sesiones + 1);
			abrirSesion(primeraSesion); // Reutilizar la cookie no crea otra sesión.
			assertSesiones(sesiones + 1);
			abrirSesion(otroCliente);
			assertSesiones(sesiones + 2);
			cerrarSesion(primeraSesion);
			assertSesiones(sesiones + 1);
			cerrarSesion(otroCliente);
			assertSesiones(sesiones);
			assertThat(json(pedir("GET", "/api/estado", null)).path("inicio").asText()).isEqualTo(inicio);
		} finally {
			cerrarSesion(primeraSesion);
			cerrarSesion(otroCliente);
		}
	}

	@Test
	void inicioWebMuestraElUsuarioYLosDatosRealesDeLosListeners() throws Exception {
		JsonNode estado = json(pedir("GET", "/api/estado", null));
		HttpResponse<String> pagina = pedir("GET", "/web/inicio", null);
		assertThat(pagina.statusCode()).isEqualTo(200);
		assertThat(pagina.headers().firstValue("Content-Type").orElse(""))
				.contains("text/html").containsIgnoringCase("UTF-8");
		assertThat(pagina.body()).contains("Módulo Administrador", "admin@terapias.pe", "ADMIN",
				"/web/parametros", "/web/recepcionistas", "/web/usuarios", "/web/horarios",
				estado.path("inicio").asText(),
				"<th>Sesiones activas</th><td>" + estado.path("sesionesActivas").asInt() + "</td>");
	}

	@Test
	void horariosWebFiltraConGetYPreparaElDeleteDeLosSeisHorariosDeMaria() throws Exception {
		HttpResponse<String> pagina = pedir("GET", "/web/horarios?terapistaId=1", null);
		assertThat(pagina.statusCode()).isEqualTo(200);
		assertThat(pagina.body()).contains("<form method=\"get\"", "name=\"terapistaId\" value=\"1\"",
				"Quitar filtro", "Hora de inicio", "Hora de fin", "confirm(", "location.href", "María Gutiérrez León");
		assertThat(Pattern.compile("api\\('DELETE', '/api/horarios/(\\d+)'")
				.matcher(pagina.body()).results().map(resultado -> resultado.group(1)).toList())
				.containsExactly("1", "2", "3", "4", "5", "6");
	}

	@ParameterizedTest
	@ValueSource(strings = {"abc", "999999999999999999999999", "\"><script>alert(1)</script>"})
	void horariosWebMuestraElErrorDeFiltroSinEjecutarHtml(String filtro) throws Exception {
		String query = URLEncoder.encode(filtro, StandardCharsets.UTF_8);
		HttpResponse<String> pagina = pedir("GET", "/web/horarios?terapistaId=" + query, null);
		assertThat(pagina.statusCode()).isEqualTo(200);
		assertThat(pagina.body()).contains("Revisa el filtro", "class=\"error\"")
				.doesNotContain("<script>alert(1)</script>");
	}

	@Test
	void horariosWebInformaCuandoElFiltroNoTieneResultados() throws Exception {
		HttpResponse<String> pagina = pedir("GET", "/web/horarios?terapistaId=99999", null);
		assertThat(pagina.statusCode()).isEqualTo(200);
		assertThat(pagina.body()).contains("No se encontraron horarios para este terapista.")
				.doesNotContain("class=\"peligro\"");
	}

	@Test
	void listaThymeleafFiltraYBorraconPostYMensajeFlash() throws Exception {
		HttpResponse<String> lista = pedir("GET", "/horarios?terapistaId=1", null);
		assertThat(lista.statusCode()).isEqualTo(200);
		assertThat(lista.headers().firstValue("Content-Type").orElse(""))
				.contains("text/html").containsIgnoringCase("UTF-8");
		assertThat(lista.body()).contains("href=\"/horarios/reporte\"", "Reporte", "María Gutiérrez León")
				.doesNotContain(" th:");
		assertThat(Pattern.compile("action=\"/horarios/(\\d+)/borrar\"")
				.matcher(lista.body()).results().map(resultado -> resultado.group(1)).toList())
				.containsExactly("1", "2", "3", "4", "5", "6");

		HttpResponse<String> creado = pedir("POST", "/api/horarios", NUEVO);
		assertThat(creado.statusCode()).isEqualTo(201);
		long id = json(creado).path("id").asLong();

		HttpResponse<String> borrado = pedir("POST", "/horarios/" + id + "/borrar", null);
		assertThat(borrado.statusCode()).isEqualTo(302);
		assertThat(borrado.headers().firstValue("Location").orElse("")).endsWith("/horarios");

		HttpResponse<String> despues = pedir("GET", "/horarios", null);
		assertThat(despues.statusCode()).isEqualTo(200);
		assertThat(despues.body()).contains("Borrado");
	}

	@ParameterizedTest
	@ValueSource(strings = {"abc", "999999999999999999999999", "\"><script>alert(1)</script>"})
	void listaThymeleafMuestraErrorDeFiltroSinEjecutarHtml(String filtro) throws Exception {
		String query = URLEncoder.encode(filtro, StandardCharsets.UTF_8);
		HttpResponse<String> pagina = pedir("GET", "/horarios?terapistaId=" + query, null);
		assertThat(pagina.statusCode()).isEqualTo(200);
		assertThat(pagina.body()).contains("Revisa el filtro", "class=\"error\"")
				.doesNotContain("<script>alert(1)</script>", " th:");
	}

	@Test
	void reporteThymeleafMuestraBarrasDecimalesYSqlEscapado() throws Exception {
		HttpResponse<String> pagina = pedir("GET", "/horarios/reporte", null);
		assertThat(pagina.statusCode()).isEqualTo(200);
		assertThat(pagina.headers().firstValue("Content-Type").orElse(""))
				.contains("text/html").containsIgnoringCase("UTF-8");
		assertThat(pagina.body()).contains("Días de atención por terapista", "class=\"barra\"", "style=\"width:100%\"",
				"SELECT CONCAT(t.nombres, &#39; &#39;, t.apellidos), COUNT(*)",
				"FROM horarios h JOIN terapistas t ON t.id = h.terapista_id",
				"GROUP BY t.id, t.nombres, t.apellidos", "ORDER BY 2 DESC", "href=\"/horarios\"")
				.doesNotContain(" th:");

		Map<String, Long> esperado = new LinkedHashMap<>();
		for (JsonNode fila : json(pedir("GET", "/api/horarios/dias", null))) {
			esperado.put(fila.path("nombre").asText(), fila.path("cantidad").asLong());
		}
		Map<String, Long> encontrado = new LinkedHashMap<>();
		Pattern.compile("<th scope=\"row\" class=\"principal\">([^<]*)</th>\\s*<td>(\\d+)</td>")
				.matcher(pagina.body()).results()
				.forEach(m -> encontrado.put(m.group(1), Long.valueOf(m.group(2))));
		assertThat(encontrado).isEqualTo(esperado);
		assertThat(Pattern.compile("\\d+[.,]\\d{2}%").matcher(pagina.body()).find()).isTrue();
	}

	@Test
	void paginasThymeleafDeHorariosExigenSesion() throws Exception {
		HttpClient sinSesion = nuevoCliente();
		assertThat(pedir(sinSesion, "GET", "/horarios", null).statusCode()).isEqualTo(302);
		assertThat(pedir(sinSesion, "GET", "/horarios", null).headers().firstValue("Location").orElse(""))
				.endsWith("/web/login");
		assertThat(pedir(sinSesion, "GET", "/horarios/reporte", null).statusCode()).isEqualTo(302);
		assertThat(pedir(sinSesion, "GET", "/horarios/reporte", null).headers().firstValue("Location").orElse(""))
				.endsWith("/web/login");
	}

	private boolean hayLogin() {
		return contexto.getServletRegistrations().values().stream()
				.anyMatch(registro -> registro.getMappings().contains("/api/auth/*"));
	}

	private HttpResponse<String> abrirSesion(HttpClient http) throws Exception {
		return hayLogin() ? pedir(http, "POST", "/api/auth/login", ADMIN)
				: pedir(http, "POST", "/pruebas/sesion", null);
	}

	private void cerrarSesion(HttpClient http) throws Exception {
		if (hayLogin()) {
			pedir(http, "POST", "/api/auth/logout", null);
		} else {
			pedir(http, "DELETE", "/pruebas/sesion", null);
		}
	}

	private void assertSesiones(int cantidad) throws Exception {
		assertThat(json(pedir("GET", "/api/estado", null)).path("sesionesActivas").asInt()).isEqualTo(cantidad);
	}

	private void assertError(HttpResponse<String> respuesta, int estado, String mensaje) throws Exception {
		assertThat(respuesta.statusCode()).isEqualTo(estado);
		assertThat(json(respuesta).path("status").asInt()).isEqualTo(estado);
		assertThat(json(respuesta).path("message").asText()).isEqualTo(mensaje);
	}

	private JsonNode json(HttpResponse<String> respuesta) throws IOException {
		return mapper.readTree(respuesta.body());
	}

	private HttpClient nuevoCliente() {
		return HttpClient.newBuilder().cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL)).build();
	}

	private HttpResponse<String> pedir(String metodo, String ruta, String cuerpo) throws Exception {
		return pedir(cliente, metodo, ruta, cuerpo);
	}

	private HttpResponse<String> pedir(HttpClient http, String metodo, String ruta, String cuerpo) throws Exception {
		HttpRequest peticion = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + ruta))
				.header("Content-Type", "application/json; charset=UTF-8")
				.method(metodo, cuerpo == null ? HttpRequest.BodyPublishers.noBody()
						: HttpRequest.BodyPublishers.ofString(cuerpo)).build();
		return http.send(peticion, HttpResponse.BodyHandlers.ofString());
	}

	/** Simula las operaciones de sesión del login/logout, solo dentro de las pruebas. */
	@TestConfiguration(proxyBeanMethods = false)
	static class SesionesDePrueba {

		@Bean
		ServletRegistrationBean<HttpServlet> sesionDePrueba() {
			return new ServletRegistrationBean<>(new HttpServlet() {
				@Override
				protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
					req.getSession(true);
					resp.setStatus(204);
				}

				@Override
				protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
					if (req.getSession(false) != null) {
						req.getSession(false).invalidate();
					}
					resp.setStatus(204);
				}
			}, "/pruebas/sesion");
		}
	}
}
