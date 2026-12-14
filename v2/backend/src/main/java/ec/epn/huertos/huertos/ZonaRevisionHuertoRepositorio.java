package ec.epn.huertos.huertos;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ZonaRevisionHuertoRepositorio extends JpaRepository<ZonaRevisionHuerto, ZonaRevisionHuerto.Clave> {

    List<ZonaRevisionHuerto> findByRevisionHuertoIdOrderByCodigo(Long revisionHuertoId);
}
