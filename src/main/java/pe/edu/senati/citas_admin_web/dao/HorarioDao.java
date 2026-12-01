package pe.edu.senati.citas_admin_web.dao;

import java.sql.PreparedStatement;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_admin_web.modelo.Horario;

/** DAO: todo el SQL de la tabla horarios está aquí. */
@Repository
public class HorarioDao {

	private final JdbcTemplate jdbc;

	public HorarioDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	private static final RowMapper<Horario> FILA = (rs, numFila) -> {
		Horario horario = new Horario();
		horario.setId(rs.getLong("id"));
		horario.setTerapistaId(rs.getObject("terapista_id", Long.class));
		horario.setDiaSemana(rs.getObject("dia_semana", Integer.class));
		horario.setHoraInicio(rs.getObject("hora_inicio", LocalTime.class));
		horario.setHoraFin(rs.getObject("hora_fin", LocalTime.class));
		return horario;
	};

	/** Todos, o solo los de ?terapistaId=... */
	public List<Horario> listar(Long terapistaId) {
		if (terapistaId == null) {
			return jdbc.query("SELECT * FROM horarios ORDER BY terapista_id, dia_semana, hora_inicio", FILA);
		}
		return jdbc.query("SELECT * FROM horarios WHERE terapista_id = ? ORDER BY terapista_id, dia_semana, hora_inicio",
				FILA, terapistaId);
	}

	public Optional<Horario> buscar(Long id) {
		return jdbc.query("SELECT * FROM horarios WHERE id = ?", FILA, id).stream().findFirst();
	}

	/** Devuelve el horario con el id generado por la base de datos. */
	public Horario crear(Horario horario) {
		KeyHolder clave = new GeneratedKeyHolder();
		jdbc.update(con -> {
			PreparedStatement ps = con.prepareStatement(
					"INSERT INTO horarios (terapista_id, dia_semana, hora_inicio, hora_fin) VALUES (?, ?, ?, ?)",
					new String[] {"id"});
			ps.setObject(1, horario.getTerapistaId());
			ps.setObject(2, horario.getDiaSemana());
			ps.setObject(3, horario.getHoraInicio());
			ps.setObject(4, horario.getHoraFin());
			return ps;
		}, clave);
		horario.setId(clave.getKey().longValue());
		return horario;
	}

	public boolean borrar(Long id) {
		return jdbc.update("DELETE FROM horarios WHERE id = ?", id) == 1;
	}
}
