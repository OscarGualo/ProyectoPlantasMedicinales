package ec.epn.huertos.actividades;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface VinculoActividadRepositorio extends JpaRepository<VinculoActividad, VinculoActividad.Clave> {

    List<VinculoActividad> findByVersionOrigenIdIn(Collection<Long> versiones);
}
