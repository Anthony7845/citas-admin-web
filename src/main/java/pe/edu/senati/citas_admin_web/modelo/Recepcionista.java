package pe.edu.senati.citas_admin_web.modelo;

/** Una fila de la tabla recepcionistas. */
public class Recepcionista {

	private Long id;
	private Long usuarioId;
	private String nombres;
	private String apellidos;
	private String dni;
	private String telefono;
	private String turno;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Long getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
	public String getNombres() { return nombres; }
	public void setNombres(String nombres) { this.nombres = nombres; }
	public String getApellidos() { return apellidos; }
	public void setApellidos(String apellidos) { this.apellidos = apellidos; }
	public String getDni() { return dni; }
	public void setDni(String dni) { this.dni = dni; }
	public String getTelefono() { return telefono; }
	public void setTelefono(String telefono) { this.telefono = telefono; }
	public String getTurno() { return turno; }
	public void setTurno(String turno) { this.turno = turno; }
}
