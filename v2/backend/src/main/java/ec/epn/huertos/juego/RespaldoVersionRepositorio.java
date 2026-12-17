package ec.epn.huertos.juego;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RespaldoVersionRepositorio extends JpaRepository<RespaldoVersion, Long> {

    List<RespaldoVersion> findByHitoIdInOrderByRespaldoIdAscNumeroAsc(Collection<Long> hitos);

    Optional<RespaldoVersion> findFirstByRespaldoIdOrderByNumeroDesc(Long respaldoId);

    /** Respaldos cuya versión vigente usa alguna de las revisiones de actividad dadas. */
    @Query("""
            SELECT DISTINCT v.respaldoId FROM RespaldoVersion v, ReferenciaEvidencia r
             WHERE r.respaldoVersionId = v.id AND r.actividadVersionId IN :versiones
               AND v.numero = (SELECT max(x.numero) FROM RespaldoVersion x WHERE x.respaldoId = v.respaldoId)""")
    List<Long> respaldosQueUsan(Collection<Long> versiones);

    /** Misiones que pueden incorporar un nuevo hecho del mismo cultivo. */
    @Query(value = """
            SELECT DISTINCT v.respaldo_id FROM respaldo_version v
              JOIN hito_huerto h ON h.id = v.hito_id
              JOIN mision_campana m ON m.id = h.mision_campana_id
              JOIN actividad_version av ON av.id = v.hecho_completitud_id
              JOIN actividad a ON a.id = av.actividad_id
             WHERE h.huerto_id = :huertoId AND a.cultivo_id = :cultivoId
               AND m.codigo IN ('COSECHAR', 'CUIDAR')
               AND v.numero = (SELECT max(x.numero) FROM respaldo_version x WHERE x.respaldo_id = v.respaldo_id)
            """, nativeQuery = true)
    List<Long> respaldosDelCiclo(Long huertoId, Long cultivoId);
}
