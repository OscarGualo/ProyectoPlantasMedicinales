package ec.epn.huertos.juego;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProgresoMisionRepositorio extends JpaRepository<ProgresoMision, Long> {

    Optional<ProgresoMision> findByUsuarioIdAndMisionCampanaIdAndHuertoId(Long usuario, Long mision, Long huerto);

    List<ProgresoMision> findByUsuarioIdAndMisionCampanaIdIn(Long usuario, Collection<Long> misiones);
}
