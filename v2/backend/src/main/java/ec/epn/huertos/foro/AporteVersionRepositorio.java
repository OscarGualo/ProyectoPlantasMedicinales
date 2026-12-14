package ec.epn.huertos.foro;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

interface AporteVersionRepositorio extends JpaRepository<AporteVersion, Long> {

    Optional<AporteVersion> findFirstByAporteIdOrderByNumeroDesc(Long aporteId);

    List<AporteVersion> findByAporteIdInOrderByAporteIdAscNumeroAsc(Collection<Long> aportes);
}
