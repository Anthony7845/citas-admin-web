package pe.edu.senati.citas_admin_web.listener;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;

/** Cuenta las sesiones HTTP abiertas, incluyendo su cierre por logout o expiración. */
@WebListener
public class SesionListener implements HttpSessionListener {

	@Override
	public void sessionCreated(HttpSessionEvent evento) {
		contador(evento).incrementAndGet();
	}

	@Override
	public void sessionDestroyed(HttpSessionEvent evento) {
		contador(evento).decrementAndGet();
	}

	private AtomicInteger contador(HttpSessionEvent evento) {
		return (AtomicInteger) evento.getSession().getServletContext().getAttribute("sesionesActivas");
	}
}
