package pe.edu.senati.citas_admin_web.dao;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_admin_web.modelo.Horario;

/** El mismo contrato de la clase 1, ahora con EntityManager y JPQL en lugar de SQL. */
@Repository
public class HorarioDao {

	@PersistenceContext
	private EntityManager em;

	/** Todos, o solo los de ?terapistaId=... */
	public List<Horario> listar(Long terapistaId) {
		if (terapistaId == null) {
			return em.createQuery(
					"SELECT h FROM Horario h ORDER BY h.terapistaId, h.diaSemana, h.horaInicio",
					Horario.class).getResultList();
		}
		return em.createQuery(
				"SELECT h FROM Horario h WHERE h.terapistaId = :terapistaId ORDER BY h.terapistaId, h.diaSemana, h.horaInicio",
				Horario.class)
				.setParameter("terapistaId", terapistaId)
				.getResultList();
	}

	public Optional<Horario> buscar(Long id) {
		return Optional.ofNullable(em.find(Horario.class, id));
	}

	/** Devuelve el horario con el id generado por la base de datos. */
	@Transactional
	public Horario crear(Horario horario) {
		horario.setId(null);
		try {
			em.persist(horario);
			em.flush(); // Ejecuta el INSERT y detecta restricciones dentro del DAO.
		} catch (ConstraintViolationException e) {
			// Conserva el error de duplicado que el servlet distinguía con JDBC.
			// H2 usa SQLState 23505; MySQL usa 23000 y el código 1062.
			if ("23505".equals(e.getSQLState())
					|| ("23000".equals(e.getSQLState()) && e.getErrorCode() == 1062)) {
				throw new DuplicateKeyException("El horario ya existe", e);
			}
			throw e;
		}
		return horario;
	}

	@Transactional
	public boolean borrar(Long id) {
		Horario actual = em.find(Horario.class, id);
		if (actual == null) {
			return false;
		}
		em.remove(actual);
		em.flush();
		return true;
	}
}
