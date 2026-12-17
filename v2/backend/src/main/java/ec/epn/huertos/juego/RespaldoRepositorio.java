package ec.epn.huertos.juego;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface RespaldoRepositorio extends JpaRepository<Respaldo, Long> {

    List<Respaldo> findByHitoIdInOrderByIdAsc(Collection<Long> hitos);
}
