package ec.epn.huertos.acceso;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AceptacionRepositorio extends JpaRepository<Aceptacion, Long> {

    boolean existsByUsuarioIdAndDocumentoVersionId(Long usuarioId, Long documentoVersionId);

    List<Aceptacion> findByUsuarioIdOrderByAceptadaEn(Long usuarioId);
}
