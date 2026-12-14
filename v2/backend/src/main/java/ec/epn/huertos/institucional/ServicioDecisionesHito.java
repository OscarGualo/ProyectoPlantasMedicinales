package ec.epn.huertos.institucional;

import ec.epn.huertos.acceso.Asignacion;
import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.ConsultaAmbitoHuerto.UbicacionHuerto;
import ec.epn.huertos.acceso.Permiso;
import ec.epn.huertos.comun.ErrorNegocio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Decisiones del MSP sobre los expedientes de hito (HU-052 a HU-054; RV2-17.3). M4 autoriza al representante con
 * REVISION_MSP en el territorio del huerto y conserva el acto; M10 decide qué expediente sigue vigente (MSG-34) y
 * recalcula el puntaje, porque los hitos son suyos.
 */
@Service
@RequiredArgsConstructor
public class ServicioDecisionesHito {

    private static final int MOTIVO_MAXIMO = 2000;

    private final DecisionHitoRepositorio decisiones;
    private final DecisionRespaldoRepositorio alcances;
    private final AutorizacionAmbito autorizacion;
    private final Clock reloj;

    /** Huertos que el representante de la sesión puede revisar (bandeja de hitos). */
    @Transactional(readOnly = true)
    public List<UbicacionHuerto> huertosRevisables() {
        return autorizacion.huertosEnTerritorio(Permiso.REVISION_MSP);
    }

    /** Exige REVISION_MSP vigente sobre el territorio del huerto (MSG-47). */
    @Transactional(readOnly = true)
    public Asignacion exigirRevision(Long huertoId) {
        return autorizacion.exigirTerritorialHuerto(Permiso.REVISION_MSP, huertoId);
    }

    /**
     * Registra el acto con los respaldos evaluados a los que alcanza. Observar y revocar exigen motivo (MSG-04 en
     * {@code motivo}).
     */
    @Transactional
    public DecisionHito registrar(Long huertoId, Long expedienteHitoId, Long decisionPreviaId, TipoDecisionHito tipo,
                                  String motivo, Collection<Long> respaldosEvaluados) {
        Asignacion a = exigirRevision(huertoId);
        String limpio = motivo == null || motivo.isBlank() ? null : motivo.trim();
        if (tipo != TipoDecisionHito.VERIFICADA && limpio == null) {
            throw ErrorNegocio.campoObligatorio("Motivo", "motivo");
        }
        if (limpio != null && limpio.length() > MOTIVO_MAXIMO) {
            limpio = limpio.substring(0, MOTIVO_MAXIMO);
        }
        DecisionHito d = decisiones.saveAndFlush(new DecisionHito(expedienteHitoId, decisionPreviaId, tipo,
                a.getUsuarioId(), a.getId(), limpio, reloj.instant()));
        for (Long r : respaldosEvaluados) {
            alcances.save(new DecisionRespaldo(d.getId(), r, expedienteHitoId));
        }
        alcances.flush();
        return d;
    }

    @Transactional(readOnly = true)
    public List<DecisionHito> decisionesDe(Collection<Long> expedientes) {
        return expedientes.isEmpty() ? List.of()
                : decisiones.findByExpedienteHitoIdInOrderByDecididaEnAscIdAsc(expedientes);
    }

    /** {decisión, respaldos evaluados que alcanza}. */
    @Transactional(readOnly = true)
    public Map<Long, List<Long>> alcances(Collection<Long> decisionIds) {
        return decisionIds.isEmpty() ? Map.of() : alcances.findByDecisionHitoIdIn(decisionIds).stream()
                .collect(Collectors.groupingBy(DecisionRespaldo::getDecisionHitoId,
                        Collectors.mapping(DecisionRespaldo::getRespaldoEvaluadoId, Collectors.toList())));
    }
}
