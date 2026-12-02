package pe.edu.senati.citas_admin_web.modelo;

import java.time.LocalTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Muchos horarios pertenecen a un terapista; la relación se carga cuando se necesita. */
@Entity
@Table(name = "horarios")
public class Horario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "terapista_id", nullable = false)
	private Terapista terapista;
	@Column(nullable = false)
	private Integer diaSemana;
	@Column(nullable = false)
	private LocalTime horaInicio;
	@Column(nullable = false)
	private LocalTime horaFin;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Terapista getTerapista() { return terapista; }
	public void setTerapista(Terapista terapista) { this.terapista = terapista; }
	public Integer getDiaSemana() { return diaSemana; }
	public void setDiaSemana(Integer diaSemana) { this.diaSemana = diaSemana; }
	public LocalTime getHoraInicio() { return horaInicio; }
	public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
	public LocalTime getHoraFin() { return horaFin; }
	public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
}
