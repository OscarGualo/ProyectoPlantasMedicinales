package ec.epn.huertos.luna;

import ec.epn.huertos.actividades.Etapa;
import ec.epn.huertos.luna.CondicionLunar.Resultado;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Contexto del patrón Estrategia para la condición lunar (diseño detallado, Parte IV, Figura 5). Recibe un
 * hecho, elige la regla de su etapa, pide a {@link CalculadoraFase} la fase del instante en la zona del huerto
 * y devuelve la evaluación. Si la etapa no tiene regla, el resultado es {@code NO_APLICA} sin consultar la
 * fase (RV2-11.2); si la regla aplica y no hay fase, la regla responde {@code PENDIENTE}.
 */
@Component
public class EvaluadorLunar {

    private final CalculadoraFase calculadora;

    private final Map<Etapa, ReglaLunarPorEtapa> reglas;

    private final Clock reloj;

    public EvaluadorLunar(CalculadoraFase calculadora, List<ReglaLunarPorEtapa> estrategias, Clock reloj) {
        this.calculadora = calculadora;
        this.reloj = reloj;
        this.reglas = new EnumMap<>(Etapa.class);
        for (ReglaLunarPorEtapa regla : estrategias) {
            if (reglas.putIfAbsent(regla.etapa(), regla) != null) {
                throw new IllegalStateException("Hay más de una regla lunar para la etapa " + regla.etapa());
            }
        }
    }

    public EvaluacionLunar evaluar(ContextoEvaluacion c) {
        Optional<ReglaLunarPorEtapa> regla = reglaPara(c.etapa());
        if (regla.isEmpty()) {
            return new EvaluacionLunar(c.actividadVersionId(), null, null, Resultado.NO_APLICA, null, reloj.instant());
        }
        Optional<FaseLunar> fase = calculadora.faseEn(c.instanteHecho(), c.zonaHoraria());
        CondicionLunar condicion = regla.get().evaluar(fase, c);
        // reglaLunarVersionId queda nulo hasta que exista regla_lunar_version: ver EvaluacionLunar.
        return new EvaluacionLunar(c.actividadVersionId(), null, condicion.fase(), condicion.resultado(),
                condicion.codigo(), reloj.instant());
    }

    /**
     * Describe de nuevo una evaluación guardada con la misma regla y la fase que se guardó, sin volver a calcular la
     * fase. Vacío si la etapa no tiene regla (NO_APLICA).
     */
    public Optional<CondicionLunar> describir(Etapa etapa, FaseLunar fase, String parteCosechada, Instant instante,
                                             ZoneId zona) {
        return reglaPara(etapa).map(r -> r.evaluar(Optional.ofNullable(fase),
                new ContextoEvaluacion(null, etapa, instante, zona, parteCosechada)));
    }

    /** Regla de la etapa, si la tiene. */
    public Optional<ReglaLunarPorEtapa> regla(Etapa etapa) {
        return reglaPara(etapa);
    }

    private Optional<ReglaLunarPorEtapa> reglaPara(Etapa etapa) {
        return Optional.ofNullable(reglas.get(etapa));
    }
}
