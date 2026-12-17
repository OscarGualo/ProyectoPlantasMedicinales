package ec.epn.huertos.juego;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ReferenciaEvidenciaRepositorio extends JpaRepository<ReferenciaEvidencia, Long> {

    List<ReferenciaEvidencia> findByRespaldoVersionIdInOrderByRespaldoVersionIdAscPosicionAsc(Collection<Long> v);
}
