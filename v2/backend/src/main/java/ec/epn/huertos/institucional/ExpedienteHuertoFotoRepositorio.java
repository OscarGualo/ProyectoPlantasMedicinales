package ec.epn.huertos.institucional;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpedienteHuertoFotoRepositorio
        extends JpaRepository<ExpedienteHuertoFoto, ExpedienteHuertoFoto.Clave> {

    List<ExpedienteHuertoFoto> findByExpedienteHuertoIdOrderByFotoId(Long expedienteHuertoId);
}
