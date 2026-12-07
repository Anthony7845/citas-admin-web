package pe.edu.senati.citas_admin_web.web;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_admin_web.dao.RecepcionistaDao;

@Controller
@RequestMapping("/recepcionistas")
public class RecepcionistaPaginaController {

    private final RecepcionistaDao dao;

    public RecepcionistaPaginaController(RecepcionistaDao dao) {
        this.dao = dao;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) String turno, Model model) {
        String filtro = turno == null || turno.isBlank() ? null : turno.trim();
        model.addAttribute("recepcionistas", dao.listar(filtro));
        model.addAttribute("turno", filtro);
        return "recepcionistas/lista";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("x", dao.buscar(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe esa recepcionista")));
        model.addAttribute("cuenta", dao.cuenta(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la cuenta de esa recepcionista")));
        return "recepcionistas/detalle";
    }
}
