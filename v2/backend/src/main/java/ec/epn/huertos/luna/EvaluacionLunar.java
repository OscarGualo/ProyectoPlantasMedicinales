package ec.epn.huertos.luna;

import ec.epn.huertos.luna.CondicionLunar.Resultado;
import lombok.Getter;

import java.time.Instant;

/**
 * Evaluación lunar de una versión de actividad, con los campos de la tabla {@code evaluacion_lunar}
 * (diseño detallado, Parte IV, Figura 21 de M7; modelo de datos, Parte III, grupo 2.3).
 *
 * <p>Pendiente para el equipo de desarrollo: todavía no es una entidad JPA porque la tabla
 * {@code evaluacion_lunar} y la tabla {@code regla_lunar_version} llegan con la migración del ciclo. Con
 * ellas se agrega {@code @Entity}, {@code @Table(name = "evaluacion_lunar")}, su repositorio y se resuelve
 * {@code reglaLunarVersionId}.
 */
@Getter
public class EvaluacionLunar {

    private final Long actividadVersionId;

    /** Fila de {@code regla_lunar_version} aplicada; {@code null} hasta que exista esa tabla o si no aplica. */
    private final Long reglaLunarVersionId;

    private final FaseLunar fase;

    private final Resultado resultado;

    private final String codigoMensaje;

    private final Instant evaluadaEn;

    public EvaluacionLunar(Long actividadVersionId, Long reglaLunarVersionId, FaseLunar fase, Resultado resultado,
                           String codigoMensaje, Instant evaluadaEn) {
        this.actividadVersionId = actividadVersionId;
        this.reglaLunarVersionId = reglaLunarVersionId;
        this.fase = fase;
        this.resultado = resultado;
        this.codigoMensaje = codigoMensaje;
        this.evaluadaEn = evaluadaEn;
    }
}
