package ec.epn.huertos.juego;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MisionCampanaRepositorio extends JpaRepository<MisionCampana, Long> {

    List<MisionCampana> findByCampanaIdOrderByIdAsc(Long campanaId);
}
