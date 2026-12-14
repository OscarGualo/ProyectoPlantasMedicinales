package ec.epn.huertos.bodega;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoteRepositorio extends JpaRepository<Lote, Long> {

    List<Lote> findByHuertoIdOrderByEmpaquetadoFechaDescIdDesc(Long huertoId);

    Optional<Lote> findByRecursoId(Long recursoId);

    Optional<Lote> findByEmpaquetadoVersionId(Long versionId);

    boolean existsByHuertoIdAndReferenciaIgnoreCase(Long huertoId, String referencia);
}
