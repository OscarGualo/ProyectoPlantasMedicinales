package ec.epn.huertos.juego;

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
import java.util.UUID;

/** Confirmación del líder sobre una versión completa del respaldo (HU-035). */
@Entity
@Immutable
@Table(name = "confirmacion_respaldo")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ConfirmacionRespaldo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "respaldo_version_id", nullable = false)
    private Long respaldoVersionId;

    @Column(name = "confirmada_por", nullable = false)
    private Long confirmadaPor;

    @Column(name = "confirmada_en", nullable = false)
    private Instant confirmadaEn;

    ConfirmacionRespaldo(Long respaldoVersionId, Long confirmadaPor, Instant confirmadaEn) {
        this.respaldoVersionId = respaldoVersionId;
        this.confirmadaPor = confirmadaPor;
        this.confirmadaEn = confirmadaEn;
    }
}
