package pe.edu.senati.citas_admin_web.dto;

import java.time.LocalTime;
import pe.edu.senati.citas_admin_web.modelo.Horario;

/** Respuesta de horarios con el nombre del terapista, sin exponer entidades LAZY. */
public record HorarioDTO(Long id, Integer diaSemana, LocalTime horaInicio, LocalTime horaFin, String terapista) {

	public static HorarioDTO de(Horario horario) {
		return new HorarioDTO(horario.getId(), horario.getDiaSemana(), horario.getHoraInicio(), horario.getHoraFin(),
				horario.getTerapista().getNombres() + " " + horario.getTerapista().getApellidos());
	}
}
