package pe.edu.senati.citas_admin_web.modelo;

import java.time.LocalTime;

/** Una fila de la tabla horarios. */
public class Horario {

	private Long id;
	private Long terapistaId;
	private Integer diaSemana;
	private LocalTime horaInicio;
	private LocalTime horaFin;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Long getTerapistaId() { return terapistaId; }
	public void setTerapistaId(Long terapistaId) { this.terapistaId = terapistaId; }
	public Integer getDiaSemana() { return diaSemana; }
	public void setDiaSemana(Integer diaSemana) { this.diaSemana = diaSemana; }
	public LocalTime getHoraInicio() { return horaInicio; }
	public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
	public LocalTime getHoraFin() { return horaFin; }
	public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
}
