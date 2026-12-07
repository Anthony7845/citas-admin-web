package pe.edu.senati.citas_admin_web.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Optional;
import org.springframework.web.bind.annotation.PathVariable;
import pe.edu.senati.citas_admin_web.modelo.Usuario;
import pe.edu.senati.citas_admin_web.dto.AuditoriaDTO;
import pe.edu.senati.citas_admin_web.dao.UsuarioDao;
import pe.edu.senati.citas_admin_web.dto.ResumenDTO;

@Controller
@RequestMapping("/usuarios")
public class UsuarioPaginaController {

    private final UsuarioDao dao;

    public UsuarioPaginaController(UsuarioDao dao) {
        this.dao = dao;
    }

    // Mostrar listado de usuarios
    @GetMapping
    public String lista(
            @RequestParam(required = false) String email,
            Model model) {

        model.addAttribute("usuarios", dao.listar(email));
        model.addAttribute("email", email);

        return "usuarios/lista";
    }

    // Reto 4: resumen de usuarios con Thymeleaf
    @GetMapping("/resumen")
    public String resumen(Model model) {

        List<ResumenDTO> filas = dao.resumen();

        model.addAttribute("filas", filas);

        model.addAttribute(
            "total",
            filas.stream()
                .mapToLong(ResumenDTO::cantidad)
                .sum()
        );

        return "usuarios/resumen";
    }
    // Mostrar detalle de un usuario y sus auditorías
@GetMapping("/{id}")
public String detalle(@PathVariable Long id, Model model) {

    Optional<Usuario> resultado = dao.buscar(id);

    if (resultado.isEmpty()) {
        return "redirect:/usuarios";
    }

    Usuario usuario = resultado.get();

    List<AuditoriaDTO> auditorias = dao.auditoria(id);

    model.addAttribute("usuario", usuario);
    model.addAttribute("auditorias", auditorias);

    return "usuarios/detalle";
}
}
