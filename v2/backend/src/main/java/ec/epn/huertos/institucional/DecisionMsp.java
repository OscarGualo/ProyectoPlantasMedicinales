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

import java.time.Instant;

/**
 * Acto del MSP sobre un expediente: la primera decisión valida u observa; una revocación refiere la validación
 * vigente del mismo expediente. Guarda actor, asignación con la que actuó, motivo e instante (RC-I2-16).
 */
@Entity
@Table(name = "decision_msp")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DecisionMsp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "expediente_huerto_id", nullable = false)
    private Long expedienteHuertoId;

    @Column(name = "decision_previa_id")
    private Long decisionPreviaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResultadoDecision resultado;

    @Column(name = "actor_id", nullable = false)
    private Long actorId;

    @Column(name = "asignacion_id", nullable = false)
    private Long asignacionId;

    private String motivo;

    @Column(name = "decidida_en", nullable = false)
    private Instant decididaEn;

    DecisionMsp(Long expedienteHuertoId, Long decisionPreviaId, ResultadoDecision resultado, Long actorId,
                Long asignacionId, String motivo, Instant decididaEn) {
        this.expedienteHuertoId = expedienteHuertoId;
        this.decisionPreviaId = decisionPreviaId;
        this.resultado = resultado;
        this.actorId = actorId;
        this.asignacionId = asignacionId;
        this.motivo = motivo;
        this.decididaEn = decididaEn;
    }
}
