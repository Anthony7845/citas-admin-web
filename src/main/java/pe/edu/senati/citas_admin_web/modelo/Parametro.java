package pe.edu.senati.citas_admin_web.modelo;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/** Una fila de la tabla parametros. */
@Entity
@Table(name = "parametros")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Parametro {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, length = 40, unique = true)
	private String clave;
	@Column(nullable = false, length = 100)
	private String valor;
	@Column(length = 255)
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
