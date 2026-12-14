package ec.epn.huertos.actividades;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface FotoPublicacionRepositorio extends JpaRepository<FotoPublicacion, Long> {

    Optional<FotoPublicacion> findByActividadVersionIdAndRetiradaEnIsNull(Long versionId);

    List<FotoPublicacion> findByActividadVersionIdInAndRetiradaEnIsNull(Collection<Long> versiones);
}
