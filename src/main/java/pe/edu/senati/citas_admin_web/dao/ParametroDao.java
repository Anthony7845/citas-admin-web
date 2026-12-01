package pe.edu.senati.citas_admin_web.dao;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_admin_web.modelo.Parametro;

/** DAO: todo el SQL de la tabla parametros está aquí y en ningún otro lugar. */
@Repository
public class ParametroDao {

	private final JdbcTemplate jdbc;

	public ParametroDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	/** Cómo se convierte una fila del resultado en un objeto Parametro. */
	private static final RowMapper<Parametro> FILA = (rs, numFila) -> {
		Parametro x = new Parametro();
		x.setId(rs.getLong("id"));
		x.setClave(rs.getObject("clave", String.class));
		x.setValor(rs.getObject("valor", String.class));
		x.setDescripcion(rs.getObject("descripcion", String.class));
		return x;
	};

	/** Todos, o los que empiezan con el texto: ?clave=... */
	public List<Parametro> listar(String clave) {
		if (clave == null || clave.isBlank()) {
			return jdbc.query("SELECT * FROM parametros ORDER BY clave", FILA);
		}
		return jdbc.query("SELECT * FROM parametros WHERE clave LIKE ? ORDER BY clave", FILA, clave + "%");
	}

	public Optional<Parametro> buscar(Long id) {
		return jdbc.query("SELECT * FROM parametros WHERE id = ?", FILA, id).stream().findFirst();
	}

	/** INSERT con PreparedStatement y devuelve el registro con el id que generó la base. */
	public Parametro crear(Parametro x) {
		KeyHolder clave = new GeneratedKeyHolder();
		jdbc.update(con -> {
			PreparedStatement ps = con.prepareStatement(
					"INSERT INTO parametros (clave, valor, descripcion) VALUES (?, ?, ?)", new String[] {"id"});
			Object[] valores = {x.getClave(), x.getValor(), x.getDescripcion()};
			for (int i = 0; i < valores.length; i++) {
				ps.setObject(i + 1, valores[i]); // el ? número i + 1
			}
			return ps;
		}, clave);
		x.setId(clave.getKey().longValue());
		return x;
	}

	/** UPDATE: devuelve false si no existía ese id. */
	public boolean actualizar(Long id, Parametro x) {
		return jdbc.update("UPDATE parametros SET clave = ?, valor = ?, descripcion = ? WHERE id = ?",
				x.getClave(), x.getValor(), x.getDescripcion(), id) == 1;
	}

	public boolean borrar(Long id) {
		return jdbc.update("DELETE FROM parametros WHERE id = ?", id) == 1;
	}
}
