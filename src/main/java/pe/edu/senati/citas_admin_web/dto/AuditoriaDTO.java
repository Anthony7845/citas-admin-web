package pe.edu.senati.citas_admin_web.dto;

import java.time.LocalDateTime;

public record AuditoriaDTO(
        Long id,
        String accion,
        String tabla,
        Long registroId,
        LocalDateTime fecha
) {
}
