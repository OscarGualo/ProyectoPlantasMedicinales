package ec.epn.huertos.juego;

import ec.epn.huertos.acceso.ConsultaAmbitoHuerto;
import ec.epn.huertos.acceso.ConsultaAmbitoHuerto.UbicacionHuerto;
import ec.epn.huertos.actividades.ConsultaRespaldos;
import ec.epn.huertos.actividades.ConsultaRespaldos.RevisionHecho;
import ec.epn.huertos.comun.BloqueoHuerto;
import ec.epn.huertos.institucional.ConsultaHitos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementa en M10 la consulta que M4 declara para revisar los hitos (inversión de dependencia: M4 no conoce M10).
 * No usa los servicios de M10 para no formar un ciclo con {@code ServicioRevisionInstitucional}.
 */
@Component
@RequiredArgsConstructor
class ConsultaHitosJuego implements ConsultaHitos {

    private final CampanaRepositorio campanas;
    private final MisionCampanaRepositorio misiones;
    private final HitoHuertoRepositorio hitos;
    private final RespaldoRepositorio respaldos;
    private final RespaldoVersionRepositorio versiones;
    private final ReferenciaEvidenciaRepositorio referencias;
    private final ConsultaRespaldos ciclo;
    private final ConsultaAmbitoHuerto ambito;
    private final Clock reloj;
    private final BloqueoHuerto bloqueo;

    @Override
    @Transactional
    public Optional<HitoRevisable> bloquear(Long hitoId) {
        Optional<HitoHuerto> previo = hitos.findById(hitoId);
        if (previo.isEmpty()) {
            return Optional.empty();
        }
        bloqueo.ciclo(previo.get().getHuertoId());
        return hitos.bloquear(hitoId).map(this::revisable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HitoRevisable> hito(Long hitoId) {
        return hitos.findById(hitoId).map(this::revisable);
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Long> versionesVigentes(Long hitoId) {
        Set<Long> vigentes = new HashSet<>();
        for (Respaldo r : respaldos.findByHitoIdInOrderByIdAsc(List.of(hitoId))) {
            versiones.findFirstByRespaldoIdOrderByNumeroDesc(r.getId()).map(RespaldoVersion::getId)
                    .ifPresent(vigentes::add);
        }
        return vigentes;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HitoRevisable> hitosDe(Collection<Long> huertoIds) {
        Optional<Campana> c = campanas.vigentesEn(reloj.instant()).stream().findFirst()
                .or(() -> campanas.todas().stream().findFirst());
        if (c.isEmpty() || huertoIds.isEmpty()) {
            return List.of();
        }
        Set<Long> huertos = new HashSet<>(huertoIds);
        return hitos.findByMisionCampanaIdIn(misiones.findByCampanaIdOrderByIdAsc(c.get().getId()).stream()
                        .map(MisionCampana::getId).toList()).stream()
                .filter(h -> huertos.contains(h.getHuertoId())).map(this::revisable).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, RespaldoRevisable> respaldos(Collection<Long> respaldoVersionIds) {
        if (respaldoVersionIds.isEmpty()) {
            return Map.of();
        }
        List<RespaldoVersion> vs = versiones.findAllById(respaldoVersionIds);
        Map<Long, List<ReferenciaEvidencia>> refs = referencias
                .findByRespaldoVersionIdInOrderByRespaldoVersionIdAscPosicionAsc(respaldoVersionIds).stream()
                .collect(Collectors.groupingBy(ReferenciaEvidencia::getRespaldoVersionId));
        Map<Long, String> resultados = ciclo.resultadosControl(refs.values().stream().flatMap(List::stream)
                .map(ReferenciaEvidencia::getResultadoItemId).filter(Objects::nonNull).toList());
        Set<Long> idsHechos = vs.stream().map(RespaldoVersion::getHechoCompletitudId).collect(Collectors.toSet());
        refs.values().stream().flatMap(List::stream).map(ReferenciaEvidencia::getActividadVersionId).forEach(idsHechos::add);
        Map<Long, RevisionHecho> hechos = ciclo.revisiones(idsHechos);
        return vs.stream().collect(Collectors.toMap(RespaldoVersion::getId, v -> {
            RevisionHecho h = hechos.get(v.getHechoCompletitudId());
            ZoneId zona = zona(v.getHitoId());
            return new RespaldoRevisable(v.getId(), v.getRespaldoId(), v.getNumero(),
                    v.getCondicionCalculada().name(), h.etapa(), LocalDate.ofInstant(h.fechaHecho(), zona).toString(),
                    h.numero(), refs.getOrDefault(v.getId(), List.of()).stream()
                    .map(x -> {
                        RevisionHecho ref = hechos.get(x.getActividadVersionId());
                        return new ReferenciaRevisable(x.getPosicion(), x.getFinalidad(), x.getActividadVersionId(),
                                x.getFotoId() != null, x.getResultadoItemId() == null ? null
                                : resultados.get(x.getResultadoItemId()),
                                x.getFotoId() == null ? null : "/api/fotos/" + x.getFotoId(),
                                x.getClipId() == null ? null : "/api/clips/" + x.getClipId(), ref.etapa(),
                                ref.fechaHecho().atZone(zona).toLocalDateTime().toString(), ref.numero(),
                                ref.cultivoId(), ref.planta(), ref.zona());
                    }).toList());
        }));
    }

    private ZoneId zona(Long hitoId) {
        return hitos.findById(hitoId).flatMap(h -> ambito.zonaHoraria(h.getHuertoId())).orElse(Campanas.ZONA);
    }

    private HitoRevisable revisable(HitoHuerto h) {
        MisionCampana m = misiones.findById(h.getMisionCampanaId()).orElseThrow();
        Campana c = campanas.findById(m.getCampanaId()).orElseThrow();
        String huerto = ambito.ubicacion(h.getHuertoId()).map(UbicacionHuerto::nombre).orElse(null);
        return new HitoRevisable(h.getId(), h.getHuertoId(), huerto, m.getNombre(), m.getPuntosHuerto(),
                Campanas.regla(c));
    }
}
