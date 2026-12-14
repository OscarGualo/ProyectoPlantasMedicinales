package ec.epn.huertos.acceso;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AsignacionRepositorio extends JpaRepository<Asignacion, Long> {

    /** Asignaciones sin revocar de una cuenta; la vigencia temporal se resuelve con el reloj del servicio. */
    @Query("SELECT a FROM Asignacion a WHERE a.usuarioId = :usuarioId AND a.revocadaEn IS NULL ORDER BY a.id")
    List<Asignacion> sinRevocarDe(Long usuarioId);

    List<Asignacion> findByUsuarioIdOrderByIdDesc(Long usuarioId);

    @Query("""
            SELECT a FROM Asignacion a
             WHERE a.permiso = ec.epn.huertos.acceso.Permiso.LIDERAZGO
               AND (a.huertoId IN :huertos OR a.comunidadId IN :comunidades)
             ORDER BY a.id DESC""")
    List<Asignacion> liderazgosDe(List<Long> huertos, List<Long> comunidades);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Asignacion a WHERE a.id = :id")
    Optional<Asignacion> paraActualizar(Long id);
}
