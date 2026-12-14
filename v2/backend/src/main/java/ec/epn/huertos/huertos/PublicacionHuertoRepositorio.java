package ec.epn.huertos.huertos;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PublicacionHuertoRepositorio extends JpaRepository<PublicacionHuerto, Long> {

    /** Publicación abierta del huerto (a lo sumo una por la UQ parcial). */
    Optional<PublicacionHuerto> findByHuertoIdAndRetiradaEnIsNull(Long huertoId);
}
