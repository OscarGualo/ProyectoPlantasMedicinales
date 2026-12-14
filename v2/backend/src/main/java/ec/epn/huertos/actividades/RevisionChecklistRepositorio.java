package ec.epn.huertos.actividades;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RevisionChecklistRepositorio extends JpaRepository<RevisionChecklist, Long> {

    Optional<RevisionChecklist> findFirstByActividadVersionIdOrderByNumeroDesc(Long versionId);
}
