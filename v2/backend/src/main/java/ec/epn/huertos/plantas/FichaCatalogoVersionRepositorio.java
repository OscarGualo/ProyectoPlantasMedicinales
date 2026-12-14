package ec.epn.huertos.plantas;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface FichaCatalogoVersionRepositorio extends JpaRepository<FichaCatalogoVersion, Long> {

    Optional<FichaCatalogoVersion> findFirstByCatalogoCodigoOrderByNumeroDesc(String codigo);

    List<FichaCatalogoVersion> findByCatalogoCodigoOrderByNumeroDesc(String codigo);

    List<FichaCatalogoVersion> findByIdIn(Collection<Long> ids);

    /** Versión vigente de cada ficha del catálogo. */
    @Query("""
            SELECT v FROM FichaCatalogoVersion v
             WHERE v.numero = (SELECT max(o.numero) FROM FichaCatalogoVersion o WHERE o.catalogoCodigo = v.catalogoCodigo)
             ORDER BY v.nombreComun""")
    List<FichaCatalogoVersion> vigentes();
}
