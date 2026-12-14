package ec.epn.huertos.luna;

import ec.epn.huertos.luna.CondicionLunar.Resultado;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Evaluación lunar persistida de una versión exacta de actividad (tabla {@code evaluacion_lunar}; diseño
 * detallado, Parte III §3.2.4). Una corrección crea otra versión y, con ella, otra evaluación.
 */
@Entity
@Table(name = "evaluacion_lunar")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EvaluacionLunar {

    @Id
    @Column(name = "actividad_version_id")
    private Long actividadVersionId;

    /** Fila de {@code regla_lunar_version} aplicada; nula si la etapa no tiene regla (NO_APLICA). */
    @Column(name = "regla_lunar_version_id")
    private Long reglaLunarVersionId;

    @Enumerated(EnumType.STRING)
    private FaseLunar fase;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Resultado resultado;

    @Column(name = "codigo_mensaje")
    private String codigoMensaje;

    @Column(name = "evaluada_en", nullable = false)
    private Instant evaluadaEn;

    public EvaluacionLunar(Long actividadVersionId, Long reglaLunarVersionId, FaseLunar fase, Resultado resultado,
                           String codigoMensaje, Instant evaluadaEn) {
        this.actividadVersionId = actividadVersionId;
        this.reglaLunarVersionId = reglaLunarVersionId;
        this.fase = fase;
        this.resultado = resultado;
        this.codigoMensaje = codigoMensaje;
        this.evaluadaEn = evaluadaEn;
    }

    EvaluacionLunar conRegla(Long reglaLunarVersionId) {
        return new EvaluacionLunar(actividadVersionId, reglaLunarVersionId, fase, resultado, codigoMensaje,
                evaluadaEn);
    }
}
