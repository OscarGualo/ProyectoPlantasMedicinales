package ec.epn.huertos.comunidades;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SolicitudVinculoRepositorio extends JpaRepository<SolicitudVinculo, Long> {

    List<SolicitudVinculo> findByComunidadIdAndEstadoOrderBySolicitadaEnAsc(Long comunidadId, EstadoSolicitud estado);

    List<SolicitudVinculo> findByUsuarioIdOrderBySolicitadaEnDesc(Long usuarioId);

    Optional<SolicitudVinculo> findByUsuarioIdAndComunidadIdAndEstado(Long usuarioId, Long comunidadId,
                                                                      EstadoSolicitud estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SolicitudVinculo s WHERE s.id = :id")
    Optional<SolicitudVinculo> paraActualizar(Long id);
}
