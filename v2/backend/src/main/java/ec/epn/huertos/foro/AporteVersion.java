package ec.epn.huertos.foro;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/** Texto enviado a revisión, con su autoría y la versión de las reglas del foro aceptada (diccionario, §3.2.7). */
@Entity
@Immutable
@Table(name = "aporte_version")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AporteVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "aporte_id", nullable = false)
    private Long aporteId;

    @Column(nullable = false)
    private Integer numero;

    private String titulo;

    @Column(nullable = false)
    private String contenido;

    @Column(name = "documento_reglas_id", nullable = false)
    private Long documentoReglasId;

    @Column(name = "enviada_por", nullable = false)
    private Long enviadaPor;

    @Column(name = "enviada_en", nullable = false)
    private Instant enviadaEn;

    AporteVersion(Long aporteId, int numero, String titulo, String contenido, Long documentoReglasId,
                  Long enviadaPor, Instant enviadaEn) {
        this.aporteId = aporteId;
        this.numero = numero;
        this.titulo = titulo;
        this.contenido = contenido;
        this.documentoReglasId = documentoReglasId;
        this.enviadaPor = enviadaPor;
        this.enviadaEn = enviadaEn;
    }
}
