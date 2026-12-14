package ec.epn.huertos.huertos;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface HuertoRepositorio extends JpaRepository<Huerto, Long> {

    /** Huerto publicado o vacío; la consulta pública no distingue inexistente de no publicado (MSG-14). */
    @Query("SELECT h FROM Huerto h WHERE h.id = :id AND h.publicado = true")
    Optional<Huerto> publicado(Long id);

    /**
     * Bloquea la fila del huerto: crear revisión, enviar, decidir, publicar y revocar se serializan sobre ella
     * (diseño detallado §5.2).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM Huerto h WHERE h.id = :id")
    Optional<Huerto> paraActualizar(Long id);

    List<Huerto> findByComunidadIdOrderById(Long comunidadId);

    @Query("SELECT h FROM Huerto h WHERE h.id IN :ids OR h.comunidadId IN :comunidades ORDER BY h.id")
    List<Huerto> deIdsOComunidades(Collection<Long> ids, Collection<Long> comunidades);
}
