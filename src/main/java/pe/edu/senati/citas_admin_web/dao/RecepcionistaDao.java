package pe.edu.senati.citas_admin_web.dao;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_admin_web.dto.CuentaDTO;
import pe.edu.senati.citas_admin_web.modelo.Recepcionista;
import pe.edu.senati.citas_admin_web.modelo.Usuario;

@Repository
public class RecepcionistaDao {

	@PersistenceContext
	private EntityManager em;

	public List<Recepcionista> listar(String turno) {
		if (turno == null) {
			return em.createQuery("SELECT r FROM Recepcionista r ORDER BY r.apellidos, r.nombres", Recepcionista.class)
					.getResultList();
		}
		return em.createQuery(
				"SELECT r FROM Recepcionista r WHERE r.turno = :turno ORDER BY r.apellidos, r.nombres",
				Recepcionista.class)
				.setParameter("turno", turno)
				.getResultList();
	}

	public Optional<Recepcionista> buscar(Long id) {
		return Optional.ofNullable(em.find(Recepcionista.class, id));
	}

	@Transactional(readOnly = true)
	public Optional<CuentaDTO> cuenta(Long id) {
		return buscar(id).map(recepcionista -> {
			Usuario usuario = recepcionista.getUsuario();
			return new CuentaDTO(usuario.getId(), usuario.getEmail(), usuario.getActivo());
		});
	}

	@Transactional
	public boolean actualizar(Long id, Recepcionista recepcionista) {
		Recepcionista actual = em.find(Recepcionista.class, id);
		if (actual == null) {
			return false;
		}
		actual.setTelefono(recepcionista.getTelefono());
		actual.setTurno(recepcionista.getTurno());
		em.flush();
		return true;
	}
}
