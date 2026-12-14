package ec.epn.huertos.institucional;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface DecisionHitoRepositorio extends JpaRepository<DecisionHito, Long> {

    List<DecisionHito> findByExpedienteHitoIdInOrderByDecididaEnAscIdAsc(Collection<Long> expedienteIds);
}
