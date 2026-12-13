package ec.epn.huertos.luna;

import ec.epn.huertos.actividades.Etapa;

import java.util.Optional;

/**
 * Estrategia de evaluación lunar de una etapa del ciclo (patrón Estrategia; diseño detallado, Parte IV,
 * Figura 5). Cada etapa con criterio lunar tiene su implementación; {@code EvaluadorLunar} elige la que
 * corresponde. Una etapa nueva con regla se agrega como otra implementación, sin cambiar el evaluador.
 */
public interface ReglaLunarPorEtapa {

    /** Etapa a la que se aplica la regla. */
    Etapa etapa();

    /** Código estable de la regla, el mismo que se guarda con su versión. */
    String codigo();

    /** Edición de la regla; cambia cuando el piloto ajusta el criterio (RV2-12.4). */
    int version();

    /**
     * Compara la fase del hecho con las fases admitidas.
     *
     * @param fase fase vigente en el instante del hecho, o vacío si no hay información
     * @param c    datos del hecho
     * @return conforme, no conforme o pendiente, con su mensaje y la regla aplicada
     */
    CondicionLunar evaluar(Optional<FaseLunar> fase, ContextoEvaluacion c);
}
