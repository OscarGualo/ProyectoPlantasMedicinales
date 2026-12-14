package ec.epn.huertos.institucional;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExpedienteHuertoRepositorio extends JpaRepository<ExpedienteHuerto, Long> {

    Optional<ExpedienteHuerto> findByClaveOperacion(UUID claveOperacion);

    List<ExpedienteHuerto> findByRevisionHuertoIdOrderByNumeroEnvioDesc(Long revisionHuertoId);

    List<ExpedienteHuerto> findByHuertoIdOrderByEnviadoEnDescIdDesc(Long huertoId);

    List<ExpedienteHuerto> findByHuertoIdInOrderByEnviadoEnDescIdDesc(Collection<Long> huertoIds);

    boolean existsBySubsanaExpedienteId(Long subsanaExpedienteId);
}
