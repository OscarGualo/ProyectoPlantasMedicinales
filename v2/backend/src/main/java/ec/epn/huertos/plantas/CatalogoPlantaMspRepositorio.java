package ec.epn.huertos.plantas;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CatalogoPlantaMspRepositorio extends JpaRepository<CatalogoPlantaMsp, String> {

    /** Bloquea la raíz: las versiones de una misma ficha se numeran en serie. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CatalogoPlantaMsp c WHERE c.codigo = :codigo")
    Optional<CatalogoPlantaMsp> paraActualizar(String codigo);
}
