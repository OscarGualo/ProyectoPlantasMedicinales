package ec.epn.huertos.institucional;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/**
 * Acto del MSP sobre un expediente de hito (HU-052 a HU-054). El acto inicial es único por expediente; una
 * observación posterior o una revocación refiere la decisión previa del mismo expediente. Solo se inserta.
 */
@Entity
@Immutable
@Table(name = "decision_hito")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DecisionHito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "expediente_hito_id", nullable = false)
    private Long expedienteHitoId;

    @Column(name = "decision_previa_id")
    private Long decisionPreviaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoDecisionHito tipo;

    @Column(name = "actor_id", nullable = false)
    private Long actorId;

    @Column(name = "asignacion_id", nullable = false)
    private Long asignacionId;

    private String motivo;

    @Column(name = "decidida_en", nullable = false)
    private Instant decididaEn;

    DecisionHito(Long expedienteHitoId, Long decisionPreviaId, TipoDecisionHito tipo, Long actorId, Long asignacionId,
                 String motivo, Instant decididaEn) {
        this.expedienteHitoId = expedienteHitoId;
        this.decisionPreviaId = decisionPreviaId;
        this.tipo = tipo;
        this.actorId = actorId;
        this.asignacionId = asignacionId;
        this.motivo = motivo;
        this.decididaEn = decididaEn;
    }
}
