package ec.epn.huertos.bodega;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MovimientoBodegaRepositorio extends JpaRepository<MovimientoBodega, Long> {

    Optional<MovimientoBodega> findByClaveEnvio(UUID clave);

    List<MovimientoBodega> findByRecursoIdOrderByConfirmadoEnDescIdDesc(Long recursoId);

    /** Entradas menos salidas confirmadas del recurso. */
    @Query("""
            SELECT COALESCE(SUM(CASE WHEN m.tipo = ec.epn.huertos.bodega.TipoMovimiento.ENTRADA
                                     THEN m.cantidad ELSE -m.cantidad END), 0)
            FROM MovimientoBodega m WHERE m.recursoId = :recursoId""")
    BigDecimal existencias(Long recursoId);

    /** {recurso, existencias} de varios recursos. */
    @Query("""
            SELECT m.recursoId, SUM(CASE WHEN m.tipo = ec.epn.huertos.bodega.TipoMovimiento.ENTRADA
                                         THEN m.cantidad ELSE -m.cantidad END)
            FROM MovimientoBodega m WHERE m.recursoId IN :recursos GROUP BY m.recursoId""")
    List<Object[]> existenciasDe(Collection<Long> recursos);
}
