package ec.epn.huertos.bodega;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EspacioBodegaRepositorio extends JpaRepository<EspacioBodega, Long> {

    List<EspacioBodega> findByHuertoIdOrderByCodigoAsc(Long huertoId);

    Optional<EspacioBodega> findByIdAndHuertoId(Long id, Long huertoId);

    boolean existsByHuertoIdAndCodigoIgnoreCase(Long huertoId, String codigo);
}
