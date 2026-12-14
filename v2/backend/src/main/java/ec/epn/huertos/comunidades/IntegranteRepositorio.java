package ec.epn.huertos.comunidades;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface IntegranteRepositorio extends JpaRepository<Integrante, Long> {

    List<Integrante> findByComunidadIdOrderByNombreAscIdAsc(Long comunidadId);

    List<Integrante> findByUsuarioIdOrderById(Long usuarioId);

    /** Ficha con su cuenta sin baja en la comunidad (a lo sumo una, por la UQ parcial). */
    Optional<Integrante> findByUsuarioIdAndComunidadIdAndFinVigenciaIsNull(Long usuarioId, Long comunidadId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Integrante i WHERE i.id = :id")
    Optional<Integrante> paraActualizar(Long id);
}
