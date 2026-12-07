package pe.edu.senati.citas_admin_web.web;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.senati.citas_admin_web.dao.HorarioDao;
import pe.edu.senati.citas_admin_web.dto.ReporteDTO;

/**
 * Reto 4: páginas de horarios con Thymeleaf.
 * Reemplaza el HTML armado con out.println en HorarioWebServlet por plantillas en templates/horarios/.
 */
@Controller
@RequestMapping("/horarios")
public class HorarioPaginaController {

    /** La misma consulta nativa de HorarioDao.reporte(), visible para compararla con la consola. */
    private static final String SQL_REPORTE = """
            SELECT CONCAT(t.nombres, ' ', t.apellidos), COUNT(*)
            FROM horarios h JOIN terapistas t ON t.id = h.terapista_id
            GROUP BY t.id, t.nombres, t.apellidos
            ORDER BY 2 DESC""";

    private final HorarioDao dao;

    public HorarioPaginaController(HorarioDao dao) {
        this.dao = dao;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) String terapistaId, Model model) {
        String filtro = terapistaId == null || terapistaId.isBlank() ? null : terapistaId.trim();
        model.addAttribute("terapistaId", filtro);
        if (filtro == null) {
            model.addAttribute("horarios", dao.listar(null));
            return "horarios/lista";
        }
        try {
            Long id = Long.valueOf(filtro);
            model.addAttribute("horarios", dao.listar(id));
        } catch (NumberFormatException e) {
            model.addAttribute("horarios", List.of());
            model.addAttribute("error", "Revisa el filtro: el número no tiene un formato válido");
        }
        return "horarios/lista";
    }

    @PostMapping("/{id}/borrar")
    public String borrar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            if (dao.borrar(id)) {
                redirect.addFlashAttribute("mensaje", "Borrado");
            } else {
                redirect.addFlashAttribute("error", "No existe el horario " + id);
            }
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error", "No se puede borrar: otros registros lo usan");
        }
        return "redirect:/horarios";
    }

    /**
     * Reto 4 · GET /horarios/reporte: el reporte con SQL nativo, en una tabla con barras.
     * El controlador calcula el máximo y el total; la plantilla dibuja cada barra con th:style.
     */
    @GetMapping("/reporte")
    public String reporte(Model model) {
        List<ReporteDTO> filas = dao.reporte();
        long maximo = filas.stream().mapToLong(ReporteDTO::cantidad).max().orElse(1);
        long total = filas.stream().mapToLong(ReporteDTO::cantidad).sum();
        model.addAttribute("filas", filas);
        model.addAttribute("maximo", Math.max(maximo, 1));
        model.addAttribute("total", total);
        model.addAttribute("sql", SQL_REPORTE);
        return "horarios/reporte";
    }
}
