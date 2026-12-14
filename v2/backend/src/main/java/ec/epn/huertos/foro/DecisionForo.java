package ec.epn.huertos.foro;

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
 * Aprobación, rechazo o retiro de una versión exacta, con actor, asignación vigente, regla e instante
 * (diccionario, §3.2.7; RC-I2-16). Rechazo y retiro exigen motivo.
 */
@Entity
@Immutable
@Table(name = "decision_foro")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DecisionForo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "aporte_version_id", nullable = false)
    private Long aporteVersionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private TipoDecisionForo tipo;

    @Column(name = "actor_id", nullable = false)
    private Long actorId;

    @Column(name = "asignacion_id", nullable = false)
    private Long asignacionId;

    @Column(name = "regla_aplicada", nullable = false, length = 80)
    private String reglaAplicada;

    private String motivo;

    @Column(name = "decidida_en", nullable = false)
    private Instant decididaEn;

    DecisionForo(Long aporteVersionId, TipoDecisionForo tipo, Long actorId, Long asignacionId, String reglaAplicada,
                 String motivo, Instant decididaEn) {
        this.aporteVersionId = aporteVersionId;
        this.tipo = tipo;
        this.actorId = actorId;
        this.asignacionId = asignacionId;
        this.reglaAplicada = reglaAplicada;
        this.motivo = motivo;
        this.decididaEn = decididaEn;
    }
}
