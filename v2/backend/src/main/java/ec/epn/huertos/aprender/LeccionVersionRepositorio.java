package ec.epn.huertos.aprender;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface LeccionVersionRepositorio extends JpaRepository<LeccionVersion, Long> {

    /** Versión vigente (la de mayor número) de cada lección pedida. */
    @Query("""
            SELECT v FROM LeccionVersion v WHERE v.leccionId IN :lecciones
               AND v.numero = (SELECT max(o.numero) FROM LeccionVersion o WHERE o.leccionId = v.leccionId)""")
    List<LeccionVersion> vigentes(Collection<Long> lecciones);
}
