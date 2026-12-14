package ec.epn.huertos.bodega;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RecursoBodegaRepositorio extends JpaRepository<RecursoBodega, Long> {

    List<RecursoBodega> findByHuertoIdOrderByCategoriaAscNombreAscIdAsc(Long huertoId);

    /** Bloquea el recurso para confirmar saldo y movimiento en la misma transacción. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RecursoBodega r WHERE r.id = :id")
    Optional<RecursoBodega> bloquear(Long id);
}
