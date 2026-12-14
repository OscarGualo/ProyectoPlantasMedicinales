package ec.epn.huertos.aprender;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FuenteRepositorio extends JpaRepository<Fuente, Long> {

    List<Fuente> findAllByOrderByTituloAsc();
}
