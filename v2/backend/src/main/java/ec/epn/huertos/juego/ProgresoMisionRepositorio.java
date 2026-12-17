package ec.epn.huertos.juego;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProgresoMisionRepositorio extends JpaRepository<ProgresoMision, Long> {

    Optional<ProgresoMision> findByUsuarioIdAndMisionCampanaIdAndHuertoId(Long usuario, Long mision, Long huerto);

    List<ProgresoMision> findByUsuarioIdAndMisionCampanaIdIn(Long usuario, Collection<Long> misiones);
}
