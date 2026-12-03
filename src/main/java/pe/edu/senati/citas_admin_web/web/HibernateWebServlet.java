package pe.edu.senati.citas_admin_web.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import pe.edu.senati.citas_admin_web.comun.Html;
import pe.edu.senati.citas_admin_web.dao.HibernateDao;

@WebServlet("/web/hibernate")
public class HibernateWebServlet extends HttpServlet {

	private static final String[][] CONTADORES = {
		{"consultasSql", "Consultas SQL", "Sentencias que Hibernate preparó para la base de datos."},
		{"entidadesCargadas", "Entidades cargadas", "Objetos que Hibernate cargó desde la base de datos."},
		{"cache2Guardados", "Guardados en la caché", "Entidades guardadas en la caché compartida."},
		{"cache2Aciertos", "Aciertos de caché", "Lecturas resueltas con la caché compartida."},
		{"cache2Fallos", "Fallos de caché", "Búsquedas sin resultado en la caché compartida."}
	};

	private final HibernateDao dao;

	public HibernateWebServlet(HibernateDao dao) {
		this.dao = dao;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		Map<String, Object> primerNivel = dao.primerNivel(1L).orElse(null);
		Map<String, Long> datos = dao.resumen();
		StringBuilder html = new StringBuilder("""
				<h2>Estadísticas de Hibernate</h2>
				<div class="tabla"><table>
				<thead><tr><th scope="col">Contador</th><th scope="col">Valor</th><th scope="col">Qué significa</th></tr></thead>
				<tbody>
				""");
		for (String[] contador : CONTADORES) {
			html.append("<tr><th scope=\"row\">").append(contador[1]).append("</th><td>")
					.append(Html.esc(datos.get(contador[0]))).append("</td><td>")
					.append(contador[2]).append("</td></tr>");
		}
		html.append("""
				</tbody></table></div>
				<form method="post" action="/web/hibernate" class="acciones">
					<button type="submit">Reiniciar contadores</button>
				</form>
				<h2>Caché de segundo nivel</h2>
				<ol>
					<li>Reinicia los contadores.</li>
					<li>Abre el <a href="/web/parametros?id=1" target="_blank" rel="noopener">parámetro 1</a> y recarga esa pestaña.</li>
					<li>Vuelve aquí y recarga para ver los aciertos de caché. La primera visita genera un
						<code>SELECT</code> si el parámetro aún no está en caché.</li>
				</ol>
				<h2>Caché de primer nivel</h2>
				""");
		if (primerNivel == null) {
			html.append("<p>El parámetro 1 no existe. La demostración requiere ese registro.</p>");
		} else {
			html.append("""
					<p>La demostración carga el parámetro 1 dos veces con <code>em.find</code> dentro de una
						transacción. La primera lectura va a la base y la segunda reutiliza el mismo objeto.</p>
					<div class="tabla"><table><tbody>
					<tr><th scope="row">¿Es el mismo objeto?</th><td>%s</td></tr>
					<tr><th scope="row">Consultas SQL de la demostración</th><td>%s</td></tr>
					</tbody></table></div>
					""".formatted(Html.esc(primerNivel.get("mismoObjeto")), Html.esc(primerNivel.get("consultasSql"))));
		}
		Html.enviar(req, resp, "Hibernate por dentro", html.toString());
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		dao.reiniciar();
		resp.sendRedirect("/web/hibernate?ok");
	}
}
