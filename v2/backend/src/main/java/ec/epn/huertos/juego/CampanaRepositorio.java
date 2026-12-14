package ec.epn.huertos.juego;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CampanaRepositorio extends JpaRepository<Campana, Long> {

    /** Campaña cuyo período incluye el instante; si hay varias, la que empezó último. */
    @Query("SELECT c FROM Campana c WHERE c.inicio <= :t AND c.fin > :t ORDER BY c.inicio DESC, c.id DESC")
    List<Campana> vigentesEn(Instant t);

    @Query("SELECT c FROM Campana c ORDER BY c.inicio DESC, c.id DESC")
    List<Campana> todas();
}
