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

/** Aprobación, rechazo o retiro de una contribución personal (HU-086; RV2-18.1). */
@Entity
@Immutable
@Table(name = "decision_contribucion")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DecisionContribucion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contribucion_id", nullable = false)
    private Long contribucionId;

    @Column(name = "respaldo_version_id")
    private Long respaldoVersionId;

    @Column(name = "estado_resultante", nullable = false)
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private EstadoContribucion estadoResultante;

    @Column(name = "actor_id", nullable = false)
    private Long actorId;

    private String motivo;

    @Column(name = "decidida_en", nullable = false)
    private Instant decididaEn;

    DecisionContribucion(Long contribucionId, Long respaldoVersionId, EstadoContribucion estado, Long actorId,
                         String motivo, Instant decididaEn) {
        this.contribucionId = contribucionId;
        this.respaldoVersionId = respaldoVersionId;
        this.estadoResultante = estado;
        this.actorId = actorId;
        this.motivo = motivo;
        this.decididaEn = decididaEn;
    }
}
