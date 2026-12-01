package pe.edu.senati.citas_admin_web.dao;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_admin_web.modelo.Recepcionista;

/** DAO: todo el SQL de la tabla recepcionistas está aquí y en ningún otro lugar. */
@Repository
public class RecepcionistaDao {

	private final JdbcTemplate jdbc;

	public RecepcionistaDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	/** Cómo se convierte una fila del resultado en un objeto Recepcionista. */
	private static final RowMapper<Recepcionista> FILA = (rs, numFila) -> {
		Recepcionista x = new Recepcionista();
		x.setId(rs.getLong("id"));
		x.setUsuarioId(rs.getObject("usuario_id", Long.class));
		x.setNombres(rs.getObject("nombres", String.class));
		x.setApellidos(rs.getObject("apellidos", String.class));
		x.setDni(rs.getObject("dni", String.class));
		x.setTelefono(rs.getObject("telefono", String.class));
		x.setTurno(rs.getObject("turno", String.class));
		return x;
	};

	/** Todos, o solo los de ?turno=... */
	public List<Recepcionista> listar(String turno) {
		if (turno == null) {
			return jdbc.query("SELECT * FROM recepcionistas ORDER BY apellidos, nombres", FILA);
		}
		return jdbc.query("SELECT * FROM recepcionistas WHERE turno = ? ORDER BY apellidos, nombres", FILA, turno);
	}

	public Optional<Recepcionista> buscar(Long id) {
		return jdbc.query("SELECT * FROM recepcionistas WHERE id = ?", FILA, id).stream().findFirst();
	}

	/** UPDATE: devuelve false si no existía ese id. */
	public boolean actualizar(Long id, Recepcionista x) {
		return jdbc.update("UPDATE recepcionistas SET telefono = ?, turno = ? WHERE id = ?",
				x.getTelefono(), x.getTurno(), id) == 1;
	}
}
