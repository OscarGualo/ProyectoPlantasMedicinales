package ec.epn.huertos.institucional;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface DecisionMspRepositorio extends JpaRepository<DecisionMsp, Long> {

    List<DecisionMsp> findByExpedienteHuertoIdOrderByDecididaEnAscIdAsc(Long expedienteHuertoId);

    List<DecisionMsp> findByExpedienteHuertoIdInOrderByDecididaEnAscIdAsc(Collection<Long> expedienteIds);
}
