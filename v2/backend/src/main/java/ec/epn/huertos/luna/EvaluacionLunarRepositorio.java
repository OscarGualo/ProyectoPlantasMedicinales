package ec.epn.huertos.luna;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface EvaluacionLunarRepositorio extends JpaRepository<EvaluacionLunar, Long> {

    List<EvaluacionLunar> findByActividadVersionIdIn(Collection<Long> versiones);
}
