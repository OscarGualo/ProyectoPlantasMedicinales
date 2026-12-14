package ec.epn.huertos.huertos;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RevisionHuertoRepositorio extends JpaRepository<RevisionHuerto, Long> {

    /** Revisión vigente: la de mayor número del huerto. */
    Optional<RevisionHuerto> findFirstByHuertoIdOrderByNumeroDesc(Long huertoId);

    List<RevisionHuerto> findByIdIn(Collection<Long> ids);
}
