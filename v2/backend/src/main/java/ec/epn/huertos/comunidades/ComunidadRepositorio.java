package ec.epn.huertos.comunidades;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComunidadRepositorio extends JpaRepository<Comunidad, Long> {

    List<Comunidad> findAllByOrderByNombreAsc();
}
