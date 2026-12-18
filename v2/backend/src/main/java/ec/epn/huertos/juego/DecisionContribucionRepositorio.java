package ec.epn.huertos.juego;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface DecisionContribucionRepositorio extends JpaRepository<DecisionContribucion, Long> {

    List<DecisionContribucion> findByContribucionIdInOrderByDecididaEnAscIdAsc(Collection<Long> contribuciones);
}
