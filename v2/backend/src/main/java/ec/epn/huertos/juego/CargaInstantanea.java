package ec.epn.huertos.juego;

import ec.epn.huertos.huertos.ServicioVisibilidadPublica;
import ec.epn.huertos.institucional.DecisionHito;
import ec.epn.huertos.institucional.ServicioDecisionesHito;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Lee en pocas consultas el estado de los hitos de una campaña (o de un huerto en ella). */
@Component
@RequiredArgsConstructor
class CargaInstantanea {

    private final MisionCampanaRepositorio misiones;
    private final HitoHuertoRepositorio hitos;
    private final RespaldoRepositorio respaldos;
    private final RespaldoVersionRepositorio versiones;
    private final ConfirmacionRespaldoRepositorio confirmaciones;
    private final RespaldoEvaluadoRepositorio evaluados;
    private final ServicioDecisionesHito decisiones;
    private final ServicioVisibilidadPublica visibilidad;

    @Transactional(readOnly = true)
    Instantanea deCampana(Long campanaId) {
        List<MisionCampana> ms = misiones.findByCampanaIdOrderByIdAsc(campanaId);
        return de(ms, hitos.findByMisionCampanaIdIn(ms.stream().map(MisionCampana::getId).toList()));
    }

    @Transactional(readOnly = true)
    Instantanea deHuerto(Long campanaId, Long huertoId) {
        List<MisionCampana> ms = misiones.findByCampanaIdOrderByIdAsc(campanaId);
        return de(ms, hitos.findByHuertoIdAndMisionCampanaIdIn(huertoId,
                ms.stream().map(MisionCampana::getId).toList()));
    }

    private Instantanea de(List<MisionCampana> ms, List<HitoHuerto> hs) {
        List<Long> hitoIds = hs.stream().map(HitoHuerto::getId).toList();
        Map<Long, List<Respaldo>> porHito = hitoIds.isEmpty() ? Map.of()
                : respaldos.findByHitoIdInOrderByIdAsc(hitoIds).stream()
                .collect(Collectors.groupingBy(Respaldo::getHitoId));
        List<RespaldoVersion> vs = hitoIds.isEmpty() ? List.of()
                : versiones.findByHitoIdInOrderByRespaldoIdAscNumeroAsc(hitoIds);
        Map<Long, List<RespaldoVersion>> porRespaldo = vs.stream()
                .collect(Collectors.groupingBy(RespaldoVersion::getRespaldoId, HashMap::new, Collectors.toList()));
        Map<Long, ConfirmacionRespaldo> conf = vs.isEmpty() ? Map.of()
                : confirmaciones.findByRespaldoVersionIdIn(vs.stream().map(RespaldoVersion::getId).toList()).stream()
                .collect(Collectors.toMap(ConfirmacionRespaldo::getRespaldoVersionId, Function.identity()));
        List<RespaldoEvaluado> evs = hitoIds.isEmpty() ? List.of() : evaluados.findByHitoIdIn(hitoIds);
        Map<Long, List<RespaldoEvaluado>> evPorVersion = evs.stream()
                .collect(Collectors.groupingBy(RespaldoEvaluado::getRespaldoVersionId));
        List<DecisionHito> ds = decisiones.decisionesDe(
                evs.stream().map(RespaldoEvaluado::getExpedienteHitoId).collect(Collectors.toSet()));
        Map<Long, List<Long>> alcances = decisiones.alcances(ds.stream().map(DecisionHito::getId).toList());
        Map<Long, List<DecisionHito>> porEvaluado = new HashMap<>();
        for (DecisionHito d : ds) {
            for (Long e : alcances.getOrDefault(d.getId(), List.of())) {
                porEvaluado.computeIfAbsent(e, k -> new ArrayList<>()).add(d);
            }
        }
        Set<Long> publicos = new HashSet<>();
        for (Long huerto : hs.stream().map(HitoHuerto::getHuertoId).collect(Collectors.toSet())) {
            if (visibilidad.esPublico(huerto)) {
                publicos.add(huerto);
            }
        }
        return new Instantanea(hs.stream().collect(Collectors.toMap(HitoHuerto::getId, Function.identity())),
                ms.stream().collect(Collectors.toMap(MisionCampana::getId, Function.identity())), porHito,
                porRespaldo, conf, evPorVersion, porEvaluado, publicos);
    }

    /** Huertos públicos de la lista (para el ranking, incluidos los que aún no tienen hitos). */
    Set<Long> publicos(Collection<Long> huertos) {
        return huertos.stream().filter(visibilidad::esPublico).collect(Collectors.toSet());
    }
}
