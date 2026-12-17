package ec.epn.huertos.juego;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AjustePuntajeRepositorio extends JpaRepository<AjustePuntaje, Long> {

    List<AjustePuntaje> findByHitoIdInOrderByRegistradoEnDescIdDesc(Collection<Long> hitos);

    List<AjustePuntaje> findByUsuarioIdAndHitoIdInOrderByRegistradoEnDescIdDesc(Long usuario, Collection<Long> hitos);
}
