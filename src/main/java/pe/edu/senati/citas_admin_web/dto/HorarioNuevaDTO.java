package pe.edu.senati.citas_admin_web.dto;

import java.time.LocalTime;

/** Datos recibidos al crear un horario: la referencia al terapista llega como id. */
public record HorarioNuevaDTO(Long terapistaId, Integer diaSemana, LocalTime horaInicio, LocalTime horaFin) {
}
