package ec.epn.huertos.acceso;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** Constancia de que una cuenta aceptó una versión de documento (tabla {@code aceptacion}; RF-088). */
@Entity
@Table(name = "aceptacion")
@Getter
@NoArgsConstructor
public class Aceptacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "documento_version_id", nullable = false)
    private Long documentoVersionId;

    @Column(name = "aceptada_en", nullable = false)
    private Instant aceptadaEn;

    public Aceptacion(Long usuarioId, Long documentoVersionId, Instant aceptadaEn) {
        this.usuarioId = usuarioId;
        this.documentoVersionId = documentoVersionId;
        this.aceptadaEn = aceptadaEn;
    }
}
