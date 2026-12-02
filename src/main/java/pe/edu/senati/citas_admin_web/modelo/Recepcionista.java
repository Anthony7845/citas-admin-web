package pe.edu.senati.citas_admin_web.modelo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.DynamicUpdate;

/** Una fila de la tabla recepcionistas. */
@Entity
@Table(name = "recepcionistas")
@DynamicUpdate
public class Recepcionista {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "usuario_id", nullable = false, unique = true)
	@JsonIgnore
	private Usuario usuario;
	@Column(nullable = false, length = 60)
	private String nombres;
	@Column(nullable = false, length = 60)
	private String apellidos;
	@Column(nullable = false, unique = true, length = 8)
	private String dni;
	@Column(length = 15)
	private String telefono;
	@Column(nullable = false, length = 10)
	private String turno;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Usuario getUsuario() { return usuario; }
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	public Long getUsuarioId() { return usuario == null ? null : usuario.getId(); }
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
