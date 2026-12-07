package pe.edu.senati.citas_admin_web.web;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.senati.citas_admin_web.dao.HibernateDao;

/** Reto 4: presenta las estadísticas de Hibernate con Thymeleaf. */
@Controller
@RequestMapping("/hibernate")
public class HibernatePaginaController {

    public record Fila(String texto, long valor, String significado) {
    }

    private final HibernateDao dao;

    public HibernatePaginaController(HibernateDao dao) {
        this.dao = dao;
    }

    @GetMapping
    public String ver(Model model) {
        Map<String, Long> datos = dao.resumen();
        model.addAttribute("filas", List.of(
                new Fila("Consultas SQL", datos.get("consultasSql"), "Sentencias preparadas para la base de datos"),
                new Fila("Entidades cargadas", datos.get("entidadesCargadas"), "Entidades que Hibernate cargó"),
                new Fila("Guardados en la caché", datos.get("cache2Guardados"), "Entradas guardadas en la caché de segundo nivel"),
                new Fila("Aciertos de caché", datos.get("cache2Aciertos"), "Entradas encontradas en la caché de segundo nivel"),
                new Fila("Fallos de caché", datos.get("cache2Fallos"), "Entradas que se buscaron y no estaban en la caché")));
        model.addAttribute("primer", dao.primerNivel(1L).orElse(null));
        return "hibernate";
    }

    @PostMapping("/reiniciar")
    public String reiniciar(RedirectAttributes redirect) {
        dao.reiniciar();
        redirect.addFlashAttribute("mensaje", "Contadores en cero");
        return "redirect:/hibernate";
    }
}
