package ec.epn.huertos.aprender;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface LeccionVersionFuenteRepositorio extends JpaRepository<LeccionVersionFuente, LeccionVersionFuente.Clave> {

    List<LeccionVersionFuente> findByLeccionVersionIdIn(Collection<Long> versiones);
}
