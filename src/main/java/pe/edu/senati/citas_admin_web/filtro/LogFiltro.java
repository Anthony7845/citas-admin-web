package pe.edu.senati.citas_admin_web.filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Filtro: se ejecuta ANTES y DESPUÉS de cada petición a /api/*. Escribe en la consola cuánto tardó. */
@WebFilter("/api/*")
public class LogFiltro implements Filter {

	private static final Logger log = LoggerFactory.getLogger(LogFiltro.class);

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse resp = (HttpServletResponse) response;
		long inicio = System.currentTimeMillis();

		chain.doFilter(request, response); // deja pasar la petición al siguiente filtro o al servlet

		long ms = System.currentTimeMillis() - inicio;
		log.info("{} {} -> {} ({} ms)", req.getMethod(), req.getRequestURI(), resp.getStatus(), ms);
	}
}
