package pe.edu.senati.citas_admin_web.dao;

/** Regla de negocio que debe conservar su mensaje al salir del DAO. */
public class HorarioRechazadaException extends RuntimeException {

	private final int estado;

	public HorarioRechazadaException(int estado, String mensaje) {
		super(mensaje);
		this.estado = estado;
	}

	public int getEstado() {
		return estado;
	}
}
