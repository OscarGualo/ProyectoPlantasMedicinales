package ec.epn.huertos.institucional;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface DecisionRespaldoRepositorio extends JpaRepository<DecisionRespaldo, DecisionRespaldo.Clave> {

    List<DecisionRespaldo> findByDecisionHitoIdIn(Collection<Long> decisiones);
}
