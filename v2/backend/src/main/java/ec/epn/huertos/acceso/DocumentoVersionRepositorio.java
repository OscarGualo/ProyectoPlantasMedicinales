package ec.epn.huertos.acceso;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentoVersionRepositorio extends JpaRepository<DocumentoVersion, Long> {

    List<DocumentoVersion> findByTipoOrderByVigenteDesdeDesc(TipoDocumento tipo);
}
