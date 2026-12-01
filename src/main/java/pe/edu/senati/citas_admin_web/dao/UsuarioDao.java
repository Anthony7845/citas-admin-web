package pe.edu.senati.citas_admin_web.dao;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import pe.edu.senati.citas_admin_web.modelo.Usuario;
import pe.edu.senati.citas_admin_web.modelo.UsuarioLogin;

@Repository
public class UsuarioDao {

    private final JdbcTemplate jdbc;

    public UsuarioDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Convierte una fila de MySQL en un objeto Usuario
    private static final RowMapper<Usuario> FILA = (rs, numFila) -> {
        Usuario x = new Usuario();

        x.setId(rs.getLong("id"));
        x.setEmail(rs.getObject("email", String.class));
        x.setPassword(rs.getObject("password", String.class));
        x.setRolId(rs.getObject("rol_id", Long.class));
        x.setActivo(rs.getObject("activo", Boolean.class));

        return x;
    };

    // Listar todos los usuarios o filtrar por correo
    public List<Usuario> listar(String email) {

        if (email == null || email.isBlank()) {
            return jdbc.query(
                "SELECT * FROM usuarios ORDER BY email",
                FILA
            );
        }

        return jdbc.query(
            "SELECT * FROM usuarios WHERE email LIKE ? ORDER BY email",
            FILA,
            email + "%"
        );
    }

    // Buscar usuario por ID
    public Optional<Usuario> buscar(Long id) {

        return jdbc.query(
            "SELECT * FROM usuarios WHERE id = ?",
            FILA,
            id
        ).stream().findFirst();
    }

    // Registrar usuario
    public Usuario crear(Usuario x) {

        KeyHolder clave = new GeneratedKeyHolder();

        jdbc.update(con -> {

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO usuarios (email, password, rol_id, activo) VALUES (?, ?, ?, TRUE)",
                new String[] {"id"}
            );

            Object[] valores = {
                x.getEmail(),
                x.getPassword(),
                x.getRolId()
            };

            for (int i = 0; i < valores.length; i++) {
                ps.setObject(i + 1, valores[i]);
            }

            return ps;

        }, clave);

        x.setId(clave.getKey().longValue());
        x.setActivo(true);

        return x;
    }

    // Buscar usuario por correo para iniciar sesión
    public Optional<UsuarioLogin> buscarPorEmail(String email) {

        return jdbc.query("""
            SELECT u.id, u.email, u.password, u.activo,
                   r.nombre AS rol
            FROM usuarios u
            JOIN roles r ON r.id = u.rol_id
            WHERE u.email = ?
            """,

            (rs, n) -> new UsuarioLogin(
                rs.getLong("id"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getBoolean("activo"),
                rs.getString("rol")
            ),

            email
        ).stream().findFirst();
    }
}
