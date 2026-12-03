package pe.edu.senati.citas_admin_web.web;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_admin_web.comun.Html;
import pe.edu.senati.citas_admin_web.dao.RecepcionistaDao;
import pe.edu.senati.citas_admin_web.dto.CuentaDTO;
import pe.edu.senati.citas_admin_web.modelo.Recepcionista;

/**
 * Páginas de recepcionistas escritas con out.println (sin Thymeleaf):
 * GET /web/recepcionistas              lista
 * GET /web/recepcionistas/editar?id=5  formulario (al guardar: PUT /api/recepcionistas/5 con fetch)
 * GET /web/recepcionistas/cuenta?id=1  reto 3: cuenta vinculada a la recepcionista
 */
@WebServlet("/web/recepcionistas/*")
public class RecepcionistaWebServlet extends HttpServlet {

	private final RecepcionistaDao dao;

	public RecepcionistaWebServlet(RecepcionistaDao dao) {
		this.dao = dao;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		try {
			if ("/editar".equals(req.getPathInfo())) {
				editar(req, resp);
			} else if ("/cuenta".equals(req.getPathInfo())) {
				cuenta(req, resp);
			} else {
				lista(req, resp);
			}
		} catch (NumberFormatException e) {
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			Html.enviar(req, resp, "Recepcionistas", Html.error("El identificador de la recepcionista debe ser un número."));
		}
	}

	private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String filtro = Html.param(req, "turno");
		StringBuilder html = new StringBuilder();
		html.append("""
				<form method="get" action="/web/recepcionistas" class="filtros">
				<div class="campo"><label for="turno">Turno</label>
				<select id="turno" name="turno">
				<option value="">Todos</option>
				""");
		html.append(opcionesTurno(filtro));
		html.append("""
				</select></div>
				<button type="submit">Filtrar</button>
				<a class="boton secundario" href="/web/recepcionistas">Quitar filtro</a>
				</form>
				""");
		List<Recepcionista> recepcionistas = dao.listar(filtro);
		if (recepcionistas.isEmpty()) {
			html.append("<p class=\"tabla vacio\">No se encontraron recepcionistas.</p>");
		} else {
			html.append("""
					<div class="tabla" role="region" aria-label="Listado de recepcionistas" tabindex="0">
					<table class="tabla-listado"><thead><tr>
					<th scope="col">Id</th><th scope="col">Recepcionista</th><th scope="col">DNI</th>
					<th scope="col">Teléfono</th><th scope="col">Turno</th><th scope="col">Acciones</th>
					</tr></thead><tbody>
					""");
			for (Recepcionista recepcionista : recepcionistas) {
				Long id = recepcionista.getId();
				String nombre = Html.esc(nombreCompleto(recepcionista));
				String telefono = recepcionista.getTelefono();
				String turno = "MANANA".equals(recepcionista.getTurno()) ? "Mañana" : "Tarde";
				html.append("""
						<tr><td>%d</td><th scope="row" class="principal">%s</th><td>%s</td><td>%s</td>
						<td><span class="estado">%s</span></td>
						<td><div class="acciones">
						<a class="boton secundario" href="/web/recepcionistas/editar?id=%d" aria-label="Editar a %s">Editar</a>
						<a class="boton secundario" href="/web/recepcionistas/cuenta?id=%d"
						aria-label="Ver cuenta de %s">Ver cuenta</a>
						</div></td></tr>
						""".formatted(id, nombre, Html.esc(recepcionista.getDni()),
						telefono == null || telefono.isBlank() ? "Sin teléfono" : Html.esc(telefono),
						turno, id, nombre, id, nombre));
			}
			html.append("</tbody></table></div>");
		}
		Html.enviar(req, resp, "Recepcionistas", html.toString());
	}

	/** Reto 3: el DAO carga la relación LAZY dentro de la transacción y entrega el DTO. */
	private void cuenta(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		Long id = Html.id(req);
		CuentaDTO cuenta = id == null ? null : dao.cuenta(id).orElse(null);
		if (cuenta == null) {
			resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
			Html.enviar(req, resp, "Cuenta no encontrada",
					Html.error("No existe ese registro o no tiene cuenta") + volverAlListado());
			return;
		}
		String html = """
				<div class="tabla">
				<table><tbody>
				<tr><th scope="row">Id de la cuenta</th><td>%d</td></tr>
				<tr><th scope="row">Correo</th><td>%s</td></tr>
				<tr><th scope="row">Activo</th><td>%s</td></tr>
				</tbody></table>
				</div>
				<p class="acciones-finales">La consola muestra el SELECT que ejecuta Hibernate al cargar la cuenta.</p>
				""".formatted(cuenta.id(), Html.esc(cuenta.email()), Html.esc(cuenta.activo()));
		Html.enviar(req, resp, "Cuenta de recepcionista " + id, html + volverAlListado());
	}

	private String volverAlListado() {
		return "<a class=\"boton secundario\" href=\"/web/recepcionistas\">Volver</a>";
	}

	/** Formulario con los datos actuales. Al guardar, el JavaScript envía PUT /api/recepcionistas/{id} con fetch. */
	private void editar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		Long id = Html.id(req);
		Recepcionista recepcionista = id == null ? null : dao.buscar(id).orElse(null);
		if (recepcionista == null) {
			resp.setStatus(404);
			Html.enviar(req, resp, "No encontrado", Html.error("No existe ese registro"));
			return;
		}
		String html = """
				<form class="formulario" method="post" onsubmit="event.preventDefault();
					api('PUT', '/api/recepcionistas/%d', datosDe(this), '/web/recepcionistas?ok', event.submitter)">
				<div><label for="telefono">Teléfono</label>
				<input type="tel" id="telefono" name="telefono" maxlength="15" value="%s"></div>
				<div><label for="turno">Turno</label>
				<select id="turno" name="turno" required>%s</select></div>
				<div class="acciones">
				<button type="submit">Guardar</button>
				<a class="boton secundario" href="/web/recepcionistas">Cancelar</a>
				</div></form>
				""".formatted(id, Html.esc(recepcionista.getTelefono()), opcionesTurno(recepcionista.getTurno()));
		Html.enviar(req, resp, "Editar a " + nombreCompleto(recepcionista), html);
	}

	private String opcionesTurno(String turno) {
		return """
				<option value="MANANA"%s>Mañana</option>
				<option value="TARDE"%s>Tarde</option>
				""".formatted("MANANA".equals(turno) ? " selected" : "", "TARDE".equals(turno) ? " selected" : "");
	}

	private String nombreCompleto(Recepcionista recepcionista) {
		return recepcionista.getNombres() + " " + recepcionista.getApellidos();
	}
}
