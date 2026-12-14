package ec.epn.huertos.bodega;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface EspacioBodegaCategoriaRepositorio
        extends JpaRepository<EspacioBodegaCategoria, EspacioBodegaCategoria.Clave> {

    List<EspacioBodegaCategoria> findByEspacioIdIn(Collection<Long> espacios);

    boolean existsByEspacioIdAndCategoria(Long espacioId, Categoria categoria);
}
