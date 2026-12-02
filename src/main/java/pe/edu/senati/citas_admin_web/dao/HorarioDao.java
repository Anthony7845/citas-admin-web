package pe.edu.senati.citas_admin_web.dao;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_admin_web.dto.HorarioDTO;
import pe.edu.senati.citas_admin_web.dto.HorarioNuevaDTO;
import pe.edu.senati.citas_admin_web.dto.ReporteDTO;
import pe.edu.senati.citas_admin_web.modelo.Horario;
import pe.edu.senati.citas_admin_web.modelo.Terapista;

/** Hibernate: relaciones LAZY convertidas a DTO dentro de cada transacción. */
@Repository
public class HorarioDao {

	@PersistenceContext
	private EntityManager em;

	/** JOIN FETCH trae todos los terapistas en la misma consulta y evita el N+1. */
	@Transactional(readOnly = true)
	public List<HorarioDTO> listar(Long terapistaId) {
		return em.createQuery("""
				SELECT h FROM Horario h JOIN FETCH h.terapista
				WHERE :terapistaId IS NULL OR h.terapista.id = :terapistaId
				ORDER BY h.terapista.id, h.diaSemana, h.horaInicio
				""", Horario.class)
				.setParameter("terapistaId", terapistaId)
				.getResultStream()
				.map(HorarioDTO::de)
				.toList();
	}

	@Transactional(readOnly = true)
	public Optional<HorarioDTO> buscar(Long id) {
		return Optional.ofNullable(em.find(Horario.class, id)).map(HorarioDTO::de);
	}

	/** Devuelve el horario con el id generado por la base de datos. */
	@Transactional
	public HorarioDTO crear(HorarioNuevaDTO datos) {
		Terapista terapista = datos.terapistaId() == null ? null : em.find(Terapista.class, datos.terapistaId());
		if (terapista == null) {
			throw new HorarioRechazadaException(400, "No existe: revisa terapista");
		}
		Horario horario = new Horario();
		horario.setTerapista(terapista);
		horario.setDiaSemana(datos.diaSemana());
		horario.setHoraInicio(datos.horaInicio());
		horario.setHoraFin(datos.horaFin());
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
		return HorarioDTO.de(horario);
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

	/** SQL nativo: cantidad de horarios (días de atención) de cada terapista. */
	@Transactional(readOnly = true)
	@SuppressWarnings("unchecked")
	public List<ReporteDTO> reporte() {
		List<Object[]> filas = em.createNativeQuery("""
				SELECT CONCAT(t.nombres, ' ', t.apellidos), COUNT(*)
				FROM horarios h JOIN terapistas t ON t.id = h.terapista_id
				GROUP BY t.id, t.nombres, t.apellidos
				ORDER BY 2 DESC
				""").getResultList();
		return filas.stream()
				.map(fila -> new ReporteDTO((String) fila[0], ((Number) fila[1]).longValue(), null))
				.toList();
	}
}
