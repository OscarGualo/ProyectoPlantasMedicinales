package ec.epn.huertos.actividades;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface DetalleEtapaRepositorio extends JpaRepository<DetalleEtapa, Long> {

    List<DetalleEtapa> findByActividadVersionIdIn(Collection<Long> versiones);
}
