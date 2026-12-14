package ec.epn.huertos.actividades;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResultadoItemRepositorio extends JpaRepository<ResultadoItem, Long> {

    List<ResultadoItem> findByRevisionChecklistId(Long revisionChecklistId);
}
