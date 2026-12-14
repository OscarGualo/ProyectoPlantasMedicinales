package ec.epn.huertos.institucional;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.io.Serializable;

/** Respaldo evaluado al que alcanza una decisión de hito (RV2-17.3): delimita qué verificación cambia. */
@Entity
@Immutable
@Table(name = "decision_respaldo")
@IdClass(DecisionRespaldo.Clave.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DecisionRespaldo {

    @Id
    @Column(name = "decision_hito_id")
    private Long decisionHitoId;

    @Id
    @Column(name = "respaldo_evaluado_id")
    private Long respaldoEvaluadoId;

    @Column(name = "expediente_hito_id", nullable = false)
    private Long expedienteHitoId;

    DecisionRespaldo(Long decisionHitoId, Long respaldoEvaluadoId, Long expedienteHitoId) {
        this.decisionHitoId = decisionHitoId;
        this.respaldoEvaluadoId = respaldoEvaluadoId;
        this.expedienteHitoId = expedienteHitoId;
    }

    @lombok.EqualsAndHashCode
    @NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class Clave implements Serializable {
        private Long decisionHitoId;
        private Long respaldoEvaluadoId;
    }
}
