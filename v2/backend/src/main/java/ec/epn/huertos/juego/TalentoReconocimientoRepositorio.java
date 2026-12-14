package ec.epn.huertos.juego;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TalentoReconocimientoRepositorio extends JpaRepository<TalentoReconocimiento, Long> {

    List<TalentoReconocimiento> findByUsuarioIdAndCampanaIdOrderByReconocidoEnAsc(Long usuario, Long campana);

    List<TalentoReconocimiento> findByDecisionContribucionIdIn(Collection<Long> decisiones);

    List<TalentoReconocimiento> findByUsuarioIdOrderByReconocidoEnAsc(Long usuario);

    List<TalentoReconocimiento> findByCampanaIdAndUsuarioIdIn(Long campana, Collection<Long> usuarios);
}
