package pe.edu.senati.citas_admin_web.modelo;

/** Una fila de la tabla parametros. */
public class Parametro {

	private Long id;
	private String clave;
	private String valor;
	private String descripcion;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getClave() { return clave; }
	public void setClave(String clave) { this.clave = clave; }
	public String getValor() { return valor; }
	public void setValor(String valor) { this.valor = valor; }
	public String getDescripcion() { return descripcion; }
	public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
