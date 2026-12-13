package ec.epn.huertos.acceso;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** Texto versionado que la persona acepta (tabla {@code documento_version}; RV2-02). */
@Entity
@Table(name = "documento_version")
@Getter
@NoArgsConstructor
public class DocumentoVersion {

    @Id
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoDocumento tipo;

    @Column(nullable = false)
    private String version;

    @Column(nullable = false)
    private String contenido;

    @Column(name = "vigente_desde", nullable = false)
    private Instant vigenteDesde;

    @Column(name = "vigente_hasta")
    private Instant vigenteHasta;

    public boolean vigenteEn(Instant t) {
        return !vigenteDesde.isAfter(t) && (vigenteHasta == null || t.isBefore(vigenteHasta));
    }
}
