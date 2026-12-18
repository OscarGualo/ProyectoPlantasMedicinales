package ec.epn.huertos.institucional;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface RespaldoEvaluadoRepositorio extends JpaRepository<RespaldoEvaluado, Long> {

    List<RespaldoEvaluado> findByHitoIdIn(Collection<Long> hitos);

    List<RespaldoEvaluado> findByExpedienteHitoId(Long expedienteId);
}
