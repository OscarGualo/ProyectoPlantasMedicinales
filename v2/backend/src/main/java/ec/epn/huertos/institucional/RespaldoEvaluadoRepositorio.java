package ec.epn.huertos.institucional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RespaldoEvaluadoRepositorio extends JpaRepository<RespaldoEvaluado, Long> {

    List<RespaldoEvaluado> findByHitoIdIn(Collection<Long> hitos);

    List<RespaldoEvaluado> findByExpedienteHitoId(Long expedienteId);
}
