package pe.edu.senati.citas_admin_web.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/** Entidad de apoyo para consultar terapistas y mapear sus relaciones. */
@Entity
@Table(name = "terapistas")
@Immutable
public class Terapista {

	@Id
	private Long id;
	private String nombres;
	private String apellidos;
	private Boolean activo;

	public Long getId() { return id; }
	public String getNombres() { return nombres; }
	public String getApellidos() { return apellidos; }
	public Boolean getActivo() { return activo; }
}
