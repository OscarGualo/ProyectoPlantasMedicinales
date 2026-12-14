package ec.epn.huertos.agenda;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface LaborPlanificadaRepositorio extends JpaRepository<LaborPlanificada, Long> {

    List<LaborPlanificada> findByHuertoIdAndFechaPrevistaGreaterThanEqualOrderByFechaPrevistaAscIdAsc(Long huertoId,
                                                                                                      LocalDate desde);

    List<LaborPlanificada> findByHuertoIdInAndFechaPrevistaGreaterThanEqualOrderByFechaPrevistaAscIdAsc(
            Collection<Long> huertoIds, LocalDate desde);
}
