package ec.epn.huertos.foro;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

interface DecisionForoRepositorio extends JpaRepository<DecisionForo, Long> {

    List<DecisionForo> findByAporteVersionIdInOrderByDecididaEnAscIdAsc(Collection<Long> versiones);
}
