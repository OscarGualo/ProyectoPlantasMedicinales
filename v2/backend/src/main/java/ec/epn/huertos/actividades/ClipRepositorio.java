package ec.epn.huertos.actividades;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface ClipRepositorio extends JpaRepository<Clip, Long> {

    boolean existsByActividadVersionId(Long versionId);

    /** {versión, clip} sin cargar el contenido. */
    @Query("SELECT c.actividadVersionId, c.id FROM Clip c WHERE c.actividadVersionId IN :versiones")
    List<Object[]> idsPorVersion(Collection<Long> versiones);
}
