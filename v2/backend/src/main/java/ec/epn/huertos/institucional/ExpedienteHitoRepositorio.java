package ec.epn.huertos.institucional;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ExpedienteHitoRepositorio extends JpaRepository<ExpedienteHito, Long> {

    List<ExpedienteHito> findByHitoIdInOrderByNumeroAsc(Collection<Long> hitos);

    Optional<ExpedienteHito> findFirstByHitoIdOrderByNumeroDesc(Long hitoId);
}
