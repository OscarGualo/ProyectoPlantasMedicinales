package ec.epn.huertos.juego;

import ec.epn.huertos.huertos.ServicioVisibilidadPublica;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional.VerificacionRespaldo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Lee en pocas consultas el estado de los hitos de una campaña (o de un huerto en ella). La verificación vigente se
 * pide a M4 y la condición de huerto público a M3 (diseño detallado, Figura 3).
 */
@Component
@RequiredArgsConstructor
class CargaInstantanea {

    private final MisionCampanaRepositorio misiones;
    private final HitoHuertoRepositorio hitos;
    private final RespaldoRepositorio respaldos;
    private final RespaldoVersionRepositorio versiones;
    private final ConfirmacionRespaldoRepositorio confirmaciones;
    private final ServicioRevisionInstitucional institucional;
    private final ServicioVisibilidadPublica visibilidad;

    @Transactional(readOnly = true)
    Instantanea deCampana(Long campanaId) {
        List<MisionCampana> ms = misiones.findByCampanaIdOrderByIdAsc(campanaId);
        return de(ms, hitos.findByMisionCampanaIdIn(ms.stream().map(MisionCampana::getId).toList()), null);
    }

    @Transactional(readOnly = true)
    Instantanea deHuerto(Long campanaId, Long huertoId) {
        return delHuerto(campanaId, huertoId, null);
    }

    /** Estado del huerto sin contar una decisión del MSP: el «antes» de recalcular tras esa decisión. */
    @Transactional(readOnly = true)
    Instantanea deHuerto(Long campanaId, Long huertoId, Long sinDecisionId) {
        return delHuerto(campanaId, huertoId, sinDecisionId);
    }

    private Instantanea delHuerto(Long campanaId, Long huertoId, Long sinDecisionId) {
        List<MisionCampana> ms = misiones.findByCampanaIdOrderByIdAsc(campanaId);
        return de(ms, hitos.findByHuertoIdAndMisionCampanaIdIn(huertoId,
                ms.stream().map(MisionCampana::getId).toList()), sinDecisionId);
    }

    private Instantanea de(List<MisionCampana> ms, List<HitoHuerto> hs, Long sinDecisionId) {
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
        Map<Long, List<VerificacionRespaldo>> verificaciones = institucional.verificacionesHito(hitoIds).stream()
                .map(x -> sinDecisionId == null ? x : new VerificacionRespaldo(x.hitoId(), x.expedienteId(),
                        x.respaldoVersionId(), x.decisiones().stream()
                        .filter(d -> !d.getId().equals(sinDecisionId)).toList()))
                .collect(Collectors.groupingBy(VerificacionRespaldo::respaldoVersionId));
        Set<Long> publicos = new HashSet<>();
        for (Long huerto : hs.stream().map(HitoHuerto::getHuertoId).collect(Collectors.toSet())) {
            if (visibilidad.esPublico(huerto)) {
                publicos.add(huerto);
            }
        }
        return new Instantanea(hs.stream().collect(Collectors.toMap(HitoHuerto::getId, Function.identity())),
                ms.stream().collect(Collectors.toMap(MisionCampana::getId, Function.identity())), porHito,
                porRespaldo, conf, verificaciones, publicos);
    }
}
