package ec.epn.huertos.juego;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ContribucionRepositorio extends JpaRepository<Contribucion, Long> {

    Optional<Contribucion> findByProgresoMisionIdAndHitoId(Long progreso, Long hito);

    List<Contribucion> findByProgresoMisionIdIn(Collection<Long> progresos);

    List<Contribucion> findByHitoIdIn(Collection<Long> hitos);
}
