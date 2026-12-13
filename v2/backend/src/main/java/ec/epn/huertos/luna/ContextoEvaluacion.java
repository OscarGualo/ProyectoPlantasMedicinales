package ec.epn.huertos.luna;

import ec.epn.huertos.actividades.Etapa;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Objects;

/**
 * Datos de un hecho que necesita la evaluación lunar (diseño detallado, Parte IV, Figura 5).
 *
 * @param actividadVersionId versión del hecho que se evalúa
 * @param etapa              etapa del hecho; decide qué regla se aplica
 * @param instanteHecho      fecha y hora en que ocurrió el hecho
 * @param zonaHoraria        zona horaria del huerto, para calcular la fase local
 * @param parteCosechada     hojas, flores, frutos, semillas o raíces; solo en cosecha
 */
public record ContextoEvaluacion(Long actividadVersionId, Etapa etapa, Instant instanteHecho, ZoneId zonaHoraria,
                                 String parteCosechada) {

    public ContextoEvaluacion {
        Objects.requireNonNull(etapa, "etapa");
        Objects.requireNonNull(instanteHecho, "instanteHecho");
        Objects.requireNonNull(zonaHoraria, "zonaHoraria");
    }
}
