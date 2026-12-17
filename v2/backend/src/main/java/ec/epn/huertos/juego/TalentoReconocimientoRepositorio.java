package ec.epn.huertos.juego;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface TalentoReconocimientoRepositorio extends JpaRepository<TalentoReconocimiento, Long> {

    List<TalentoReconocimiento> findByUsuarioIdAndCampanaIdOrderByReconocidoEnAsc(Long usuario, Long campana);

    List<TalentoReconocimiento> findByDecisionContribucionIdIn(Collection<Long> decisiones);

    List<TalentoReconocimiento> findByUsuarioIdOrderByReconocidoEnAsc(Long usuario);

    List<TalentoReconocimiento> findByCampanaIdAndUsuarioIdIn(Long campana, Collection<Long> usuarios);
}
