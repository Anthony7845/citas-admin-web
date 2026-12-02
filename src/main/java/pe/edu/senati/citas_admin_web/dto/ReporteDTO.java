package pe.edu.senati.citas_admin_web.dto;

import java.math.BigDecimal;

/** Una fila de reporte; total puede ser null en reportes sin importes. */
public record ReporteDTO(String nombre, Long cantidad, BigDecimal total) {
}
