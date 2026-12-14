package ec.epn.huertos.plantas;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PlantaRepositorio extends JpaRepository<Planta, Long> {

    List<Planta> findByHuertoIdOrderByNombreComunAscIdAsc(Long huertoId);

    long countByCatalogoCodigo(String catalogoCodigo);

    /** Plantas vinculadas por código del catálogo: {código, cantidad}. */
    @Query("SELECT p.catalogoCodigo, count(p) FROM Planta p WHERE p.catalogoCodigo IS NOT NULL GROUP BY p.catalogoCodigo")
    List<Object[]> contarPorCodigo();
}
