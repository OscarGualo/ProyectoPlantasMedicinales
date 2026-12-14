package ec.epn.huertos.aprender;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeccionRepositorio extends JpaRepository<Leccion, Long> {

    List<Leccion> findByDisponibleTrueOrderById();
}
