package ec.epn.huertos.luna;

import ec.epn.huertos.actividades.Etapa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Evalúa y conserva la condición lunar de cada versión de actividad con la versión de la regla aplicada (RV2-11,
 * RV2-12.4; notas para developers, punto 3). La vista vuelve a describir la evaluación guardada con su misma fase.
 */
@Service
@RequiredArgsConstructor
public class ServicioEvaluacionLunar {

    private final EvaluadorLunar evaluador;
    private final ReglaLunarVersionRepositorio reglas;
    private final EvaluacionLunarRepositorio evaluaciones;

    /** Condición presentada con su origen: regla, versión y criterio con la cita de la fuente. */
    public record Condicion(CondicionLunar condicion, String reglaCodigo, Integer reglaVersion, String criterio,
                            Long fuenteId) {
    }

    /** Evalúa la versión y guarda el resultado en la misma transacción que la registra. */
    @Transactional
    public EvaluacionLunar evaluarYGuardar(ContextoEvaluacion c) {
        EvaluacionLunar e = evaluador.evaluar(c);
        Long regla = evaluador.regla(c.etapa())
                .flatMap(r -> reglas.findByCodigoAndVersion(r.codigo(), r.version()))
                .map(ReglaLunarVersion::getId).orElse(null);
        if (e.getResultado() != CondicionLunar.Resultado.NO_APLICA && regla == null) {
            throw new IllegalStateException("Falta la versión de la regla lunar de " + c.etapa());
        }
        return evaluaciones.save(e.conRegla(regla));
    }

    @Transactional(readOnly = true)
    public Map<Long, EvaluacionLunar> guardadas(Collection<Long> versiones) {
        return versiones.isEmpty() ? Map.of() : evaluaciones.findByActividadVersionIdIn(versiones).stream()
                .collect(Collectors.toMap(EvaluacionLunar::getActividadVersionId, Function.identity()));
    }

    /**
     * Condición de una versión: la guardada, descrita de nuevo con su fase; si no existe (versión migrada de V1),
     * la calculada en este momento. Vacío en una etapa sin regla.
     */
    @Transactional(readOnly = true)
    public Optional<Condicion> condicion(EvaluacionLunar guardada, Etapa etapa, Instant instante, ZoneId zona,
                                         String parte) {
        Optional<ReglaLunarPorEtapa> regla = evaluador.regla(etapa);
        if (regla.isEmpty()) {
            return Optional.empty();
        }
        FaseLunar fase = guardada != null ? guardada.getFase()
                : evaluador.evaluar(new ContextoEvaluacion(null, etapa, instante, zona, parte)).getFase();
        CondicionLunar c = evaluador.describir(etapa, fase, parte, instante, zona).orElseThrow();
        Optional<ReglaLunarVersion> version = reglas.findByCodigoAndVersion(regla.get().codigo(), regla.get().version());
        return Optional.of(new Condicion(c, regla.get().codigo(), regla.get().version(),
                version.map(ReglaLunarVersion::getCriterio).orElse(c.regla()),
                version.map(ReglaLunarVersion::getFuenteId).orElse(null)));
    }
}
