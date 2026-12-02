package pe.edu.senati.citas_admin_web.dao;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_admin_web.modelo.Parametro;

@Repository
public class ParametroDao {

	@PersistenceContext
	private EntityManager em;

	public List<Parametro> listar(String clave) {
		if (clave == null || clave.isBlank()) {
			return em.createQuery("SELECT p FROM Parametro p ORDER BY p.clave", Parametro.class)
					.getResultList();
		}
		return em.createQuery("SELECT p FROM Parametro p WHERE p.clave LIKE :clave ORDER BY p.clave", Parametro.class)
				.setParameter("clave", clave + "%")
				.getResultList();
	}

	public Optional<Parametro> buscar(Long id) {
		return Optional.ofNullable(em.find(Parametro.class, id));
	}

	@Transactional
	public Parametro crear(Parametro parametro) {
		parametro.setId(null);
		em.persist(parametro);
		em.flush();
		return parametro;
	}

	@Transactional
	public boolean actualizar(Long id, Parametro parametro) {
		Parametro actual = em.find(Parametro.class, id);
		if (actual == null) {
			return false;
		}
		actual.setClave(parametro.getClave());
		actual.setValor(parametro.getValor());
		actual.setDescripcion(parametro.getDescripcion());
		em.flush();
		return true;
	}

	@Transactional
	public boolean borrar(Long id) {
		Parametro actual = em.find(Parametro.class, id);
		if (actual == null) {
			return false;
		}
		em.remove(actual);
		em.flush();
		return true;
	}
}
