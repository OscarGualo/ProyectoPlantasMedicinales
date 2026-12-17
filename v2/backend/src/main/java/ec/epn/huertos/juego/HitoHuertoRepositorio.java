package ec.epn.huertos.juego;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface HitoHuertoRepositorio extends JpaRepository<HitoHuerto, Long> {

    Optional<HitoHuerto> findByHuertoIdAndMisionCampanaId(Long huertoId, Long misionCampanaId);

    List<HitoHuerto> findByMisionCampanaIdIn(Collection<Long> misiones);

    List<HitoHuerto> findByHuertoIdOrderByIdAsc(Long huertoId);

    List<HitoHuerto> findByHuertoIdAndMisionCampanaIdIn(Long huertoId, Collection<Long> misiones);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM HitoHuerto h WHERE h.id = :id")
    Optional<HitoHuerto> bloquear(Long id);
}
