package ec.epn.huertos.foro;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

interface AporteRepositorio extends JpaRepository<Aporte, Long> {

    /** Bloquea la identidad del aporte antes de decidir, editar o retirar (diseño, Parte III §5.2). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Aporte a WHERE a.id = :id")
    Optional<Aporte> bloquear(Long id);

    /** Temas visibles, el más reciente primero (consulta pública paginada, RF-076). */
    @Query("""
            SELECT a FROM Aporte a WHERE a.temaId IS NULL AND a.versionPublicadaId IS NOT NULL
               AND a.retiradoEn IS NULL ORDER BY a.creadoEn DESC, a.id DESC""")
    List<Aporte> temasVisibles(Pageable pagina);

    /** Respuestas visibles de los temas pedidos, en orden de llegada al hilo. */
    @Query("""
            SELECT a FROM Aporte a WHERE a.temaId IN :temas AND a.versionPublicadaId IS NOT NULL
               AND a.retiradoEn IS NULL ORDER BY a.creadoEn, a.id""")
    List<Aporte> respuestasVisibles(Collection<Long> temas);

    List<Aporte> findByAutorIdOrderByCreadoEnDesc(Long autorId);

    List<Aporte> findByComunidadIdIn(Collection<Long> comunidades);
}
