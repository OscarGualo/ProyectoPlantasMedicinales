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
}
