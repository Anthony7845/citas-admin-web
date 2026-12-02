package pe.edu.senati.citas_admin_web.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.senati.citas_admin_web.modelo.Usuario;
import pe.edu.senati.citas_admin_web.modelo.UsuarioLogin;

@Repository
public class UsuarioDao {

    @PersistenceContext
    private EntityManager em;

    // Listar usuarios y mostrar el nombre de su rol
    public List<Usuario> listar(String email) {

        String jpql = """
            SELECT u, r.nombre
            FROM Usuario u, Rol r
            WHERE r.id = u.rolId
            """;

        if (email != null && !email.isBlank()) {
            jpql += " AND u.email LIKE :email";
        }

        jpql += " ORDER BY u.email";

        var consulta = em.createQuery(jpql, Object[].class);

        if (email != null && !email.isBlank()) {
            consulta.setParameter("email", email + "%");
        }

        List<Usuario> usuarios = new ArrayList<>();

        for (Object[] fila : consulta.getResultList()) {

            Usuario usuario = (Usuario) fila[0];
            String nombreRol = (String) fila[1];

            usuario.setRolNombre(nombreRol);

            usuarios.add(usuario);
        }

        return usuarios;
    }

    // Buscar usuario por ID
    public Optional<Usuario> buscar(Long id) {

        return Optional.ofNullable(
            em.find(Usuario.class, id)
        );
    }

    // Registrar usuario
    @Transactional
    public Usuario crear(Usuario x) {

        x.setId(null);
        x.setActivo(true);

        em.persist(x);
        em.flush();

        return x;
    }

    // Buscar usuario por correo para iniciar sesión
    
public Optional<UsuarioLogin> buscarPorEmail(String email) {

    List<UsuarioLogin> resultados = em.createQuery("""
        SELECT new pe.edu.senati.citas_admin_web.modelo.UsuarioLogin(
            u.id,
            u.email,
            u.password,
            u.activo,
            r.nombre
        )
        FROM Usuario u, Rol r
        WHERE r.id = u.rolId
        AND u.email = :email
        """, UsuarioLogin.class)

        .setParameter("email", email)
        .getResultList();

    return resultados.stream().findFirst();
}


    // Listar roles para el selector del formulario
    public List<Map<String, Object>> listarRoles() {

        List<Object[]> resultados = em.createQuery(
            "SELECT r.id, r.nombre FROM Rol r ORDER BY r.nombre",
            Object[].class
        ).getResultList();

        List<Map<String, Object>> roles = new ArrayList<>();

        for (Object[] fila : resultados) {

            Map<String, Object> rol = new HashMap<>();

            rol.put("id", fila[0]);
            rol.put("nombre", fila[1]);

            roles.add(rol);
        }

        return roles;
    }
}
