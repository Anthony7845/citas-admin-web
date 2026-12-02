package pe.edu.senati.citas_admin_web.dao;

import jakarta.persistence.CacheRetrieveMode;
import jakarta.persistence.CacheStoreMode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_admin_web.modelo.Parametro;

@Repository
public class HibernateDao {

	@PersistenceContext
	private EntityManager em;

	public Map<String, Long> resumen() {
		Statistics estadisticas = estadisticas();
		Map<String, Long> datos = new LinkedHashMap<>();
		datos.put("consultasSql", estadisticas.getPrepareStatementCount());
		datos.put("entidadesCargadas", estadisticas.getEntityLoadCount());
		datos.put("cache2Aciertos", estadisticas.getSecondLevelCacheHitCount());
		datos.put("cache2Fallos", estadisticas.getSecondLevelCacheMissCount());
		datos.put("cache2Guardados", estadisticas.getSecondLevelCachePutCount());
		return datos;
	}

	public void reiniciar() {
		estadisticas().clear();
	}

	@Transactional(readOnly = true)
	public Optional<Map<String, Object>> primerNivel(Long id) {
		Statistics estadisticas = estadisticas();
		long antes = estadisticas.getPrepareStatementCount();
		// Aisla la primera consulta de la cache compartida, incluso si ya contiene el parametro.
		Parametro primero = em.find(Parametro.class, id, Map.of(
				"jakarta.persistence.cache.retrieveMode", CacheRetrieveMode.BYPASS,
				"jakarta.persistence.cache.storeMode", CacheStoreMode.BYPASS));
		if (primero == null) {
			return Optional.empty();
		}
		Parametro segundo = em.find(Parametro.class, id);
		return Optional.of(Map.of(
				"mismoObjeto", primero == segundo,
				"consultasSql", estadisticas.getPrepareStatementCount() - antes));
	}

	private Statistics estadisticas() {
		return em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
	}
}
