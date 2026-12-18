package ec.epn.huertos.juego;

import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.LiderSesion;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.comun.SolicitudInvalida;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Acreditación individual (RV2-18): la contribución confirmada por el líder da los puntos personales de la misión
 * una vez por persona y campaña; una corrección que deja sin sustento el respaldo la retira y revisa los talentos y
 * el nivel. Cada variación personal queda en ajuste_puntaje con su motivo.
 */
@Service
@RequiredArgsConstructor
public class ServicioProgreso {

    private final ProgresoMisionRepositorio progresos;
    private final ContribucionRepositorio contribuciones;
    private final DecisionContribucionRepositorio decisiones;
    private final TalentoReconocimientoRepositorio talentos;
    private final AjustePuntajeRepositorio ajustes;
    private final MisionCampanaRepositorio misiones;
    private final HitoHuertoRepositorio hitos;
    private final CargaInstantanea carga;
    private final Campanas campanas;
    private final AutorizacionAmbito acceso;
    private final Clock reloj;

    /** Última decisión de cada contribución dada. */
    Map<Long, DecisionContribucion> ultimas(Collection<Long> contribucionIds) {
        return contribucionIds.isEmpty() ? Map.of()
                : decisiones.findByContribucionIdInOrderByDecididaEnAscIdAsc(contribucionIds).stream()
                .collect(Collectors.toMap(DecisionContribucion::getContribucionId, Function.identity(), (a, b) -> b));
    }

    /** Contribución acreditada por misión de la campaña (la confirmación vigente más antigua de cada misión). */
    Map<Long, DecisionContribucion> acreditadas(Long usuarioId, Long campanaId) {
        List<Long> mids = misiones.findByCampanaIdOrderByIdAsc(campanaId).stream().map(MisionCampana::getId).toList();
        Map<Long, Long> misionDeProgreso = progresos.findByUsuarioIdAndMisionCampanaIdIn(usuarioId, mids).stream()
                .collect(Collectors.toMap(ProgresoMision::getId, ProgresoMision::getMisionCampanaId));
        List<Contribucion> cs = misionDeProgreso.isEmpty() ? List.of()
                : contribuciones.findByProgresoMisionIdIn(misionDeProgreso.keySet());
        Map<Long, DecisionContribucion> ult = ultimas(cs.stream().map(Contribucion::getId).toList());
        Map<Long, DecisionContribucion> porMision = new HashMap<>();
        for (Contribucion c : cs) {
            DecisionContribucion d = ult.get(c.getId());
            if (d != null && d.getEstadoResultante() == EstadoContribucion.CONFIRMADA) {
                porMision.merge(misionDeProgreso.get(c.getProgresoMisionId()), d,
                        (a, b) -> a.getDecididaEn().isAfter(b.getDecididaEn()) ? b : a);
            }
        }
        return porMision;
    }

    int puntosPersonales(Long usuarioId, Long campanaId) {
        Map<Long, MisionCampana> ms = misiones.findByCampanaIdOrderByIdAsc(campanaId).stream()
                .collect(Collectors.toMap(MisionCampana::getId, Function.identity()));
        return acreditadas(usuarioId, campanaId).keySet().stream().mapToInt(m -> ms.get(m).getPuntosPersonales())
                .sum();
    }

    List<TalentoReconocimiento> talentosDe(Long usuarioId, Long campanaId) {
        return talentos.findByUsuarioIdAndCampanaIdOrderByReconocidoEnAsc(usuarioId, campanaId);
    }

    /** RV2-18.2: nivel de la persona en la campaña vigente. */
    @Transactional(readOnly = true)
    public Nivel nivel(Long usuarioId) {
        Long campanaId = campanas.vigente().getId();
        return Nivel.de(acreditadas(usuarioId, campanaId).size(),
                talentosDe(usuarioId, campanaId).stream().anyMatch(TalentoReconocimiento::vigente));
    }

    // ================================================================ decisiones del líder

    /** Huerto del hito al que se dirige una contribución. */
    @Transactional(readOnly = true)
    public Long huertoDeContribucion(Long contribucionId) {
        return contribuciones.findById(contribucionId).flatMap(c -> hitos.findById(c.getHitoId()))
                .map(HitoHuerto::getHuertoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
    }

    record Contexto(Contribucion contribucion, ProgresoMision progreso, HitoHuerto hito, MisionCampana mision) {
    }

    private Contexto contexto(Long contribucionId) {
        Contribucion c = contribuciones.findById(contribucionId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        ProgresoMision p = progresos.findById(c.getProgresoMisionId()).orElseThrow();
        HitoHuerto h = hitos.bloquear(c.getHitoId()).orElseThrow();
        acceso.exigirLiderazgoHuerto(h.getHuertoId(), Mensaje.MSG_47);
        return new Contexto(c, p, h, misiones.findById(h.getMisionCampanaId()).orElseThrow());
    }

    /**
     * HU-086: el líder confirma el aporte de un integrante que completó la actividad educativa. Exige un respaldo
     * vigente que sostenga el hito; una confirmación repetida no acredita otra vez (CA-02).
     */
    @Transactional
    public DecisionContribucion acreditar(Long contribucionId) {
        Contexto x = contexto(contribucionId);
        LiderSesion lider = acceso.actor();
        DecisionContribucion previa = ultimas(List.of(contribucionId)).get(contribucionId);
        if (previa != null && previa.getEstadoResultante() == EstadoContribucion.CONFIRMADA) {
            return previa;
        }
        if (x.progreso().getActividadEducativaCompletadaEn() == null) {
            throw new SolicitudInvalida("La persona aún no completa la actividad educativa de la misión.");
        }
        Instantanea snap = carga.deHuerto(x.mision().getCampanaId(), x.hito().getHuertoId());
        Instantanea.EstadoRespaldo sosten = snap.estado(x.hito().getId()).respaldos().stream()
                .filter(Instantanea.EstadoRespaldo::sostiene).findFirst()
                .orElseThrow(() -> new SolicitudInvalida(
                        "El hito aún no tiene un respaldo confirmado que sostenga la contribución."));
        Long usuario = x.progreso().getUsuarioId();
        int antes = puntosPersonales(usuario, x.mision().getCampanaId());
        Instant ahora = reloj.instant();
        DecisionContribucion d = decisiones.saveAndFlush(new DecisionContribucion(contribucionId,
                sosten.vigente().getId(), EstadoContribucion.CONFIRMADA, lider.id(), null, ahora));
        ajustePersonal(x.hito().getId(), usuario, antes, puntosPersonales(usuario, x.mision().getCampanaId()),
                sosten.vigente().getId(),
                new OrigenAjuste("Contribución confirmada por el líder", lider.id(), UUID.randomUUID(), ahora));
        return d;
    }

    /** El líder rechaza la solicitud con motivo (MSG-04 si falta). */
    @Transactional
    public DecisionContribucion rechazar(Long contribucionId, String motivo) {
        // Solo valida existencia y liderazgo del huerto (MSG-47) y bloquea el hito; el contexto no se usa después.
        contexto(contribucionId);
        LiderSesion lider = acceso.actor();
        if (motivo == null || motivo.isBlank()) {
            throw ErrorNegocio.campoObligatorio("Motivo", "motivo");
        }
        DecisionContribucion previa = ultimas(List.of(contribucionId)).get(contribucionId);
        if (previa != null && previa.getEstadoResultante() == EstadoContribucion.CONFIRMADA) {
            throw new SolicitudInvalida("La contribución ya está confirmada.");
        }
        return decisiones.saveAndFlush(new DecisionContribucion(contribucionId, null, EstadoContribucion.RECHAZADA,
                lider.id(), motivo.trim(), reloj.instant()));
    }

    /**
     * HU-069: el líder reconoce el talento de la misión a partir de una contribución acreditada; queda el criterio,
     * la evidencia (la decisión y su respaldo), el evaluador y la fecha. Un talento vigente por tipo y campaña.
     */
    @Transactional
    public TalentoReconocimiento reconocerTalento(Long contribucionId) {
        Contexto x = contexto(contribucionId);
        DecisionContribucion d = ultimas(List.of(contribucionId)).get(contribucionId);
        if (d == null || d.getEstadoResultante() != EstadoContribucion.CONFIRMADA) {
            throw new SolicitudInvalida("Confirma primero la contribución que sustenta el talento.");
        }
        String codigo = campanas.criterios(x.mision()).talento().codigo();
        Long usuario = x.progreso().getUsuarioId();
        Optional<TalentoReconocimiento> vigente = talentosDe(usuario, x.mision().getCampanaId()).stream()
                .filter(t -> t.vigente() && t.getCodigoTalento().equals(codigo)).findFirst();
        return vigente.orElseGet(() -> talentos.saveAndFlush(new TalentoReconocimiento(usuario,
                x.mision().getCampanaId(), codigo, d.getId(), reloj.instant())));
    }

    // ================================================================ rectificación

    /**
     * RV2-18.1: tras recalcular los hitos, retira la acreditación cuyo respaldo ya no es la versión vigente completa y
     * confirmada, registra el ajuste personal y reevalúa los talentos de la persona (RV2-18.2).
     */
    void revisarContribuciones(Instantanea snap, Collection<Long> hitoIds, Long actorId, String motivo,
                               UUID operacion) {
        List<Contribucion> cs = contribuciones.findByHitoIdIn(hitoIds);
        Map<Long, DecisionContribucion> ult = ultimas(cs.stream().map(Contribucion::getId).toList());
        Set<Long> sostienen = hitoIds.stream().flatMap(h -> snap.estado(h).respaldos().stream())
                .filter(Instantanea.EstadoRespaldo::sostiene).map(e -> e.vigente().getId()).collect(Collectors.toSet());
        Instant ahora = reloj.instant();
        for (Contribucion c : cs.stream().sorted(Comparator.comparing(Contribucion::getId)).toList()) {
            DecisionContribucion d = ult.get(c.getId());
            if (d == null || d.getEstadoResultante() != EstadoContribucion.CONFIRMADA
                    || sostienen.contains(d.getRespaldoVersionId())) {
                continue;
            }
            ProgresoMision p = progresos.findById(c.getProgresoMisionId()).orElseThrow();
            MisionCampana m = misiones.findById(p.getMisionCampanaId()).orElseThrow();
            int antes = puntosPersonales(p.getUsuarioId(), m.getCampanaId());
            DecisionContribucion retiro = decisiones.saveAndFlush(new DecisionContribucion(c.getId(), null,
                    EstadoContribucion.RETIRADA, actorId, "Evidencia corregida: " + motivo, ahora));
            reevaluarTalentosDe(p.getUsuarioId());
            ajustePersonal(c.getHitoId(), p.getUsuarioId(), antes, puntosPersonales(p.getUsuarioId(),
                    m.getCampanaId()), d.getRespaldoVersionId(),
                    new OrigenAjuste(retiro.getMotivo(), actorId, operacion, ahora));
        }
    }

    /**
     * HU-069 CA-02 y RV2-18.2: un talento sigue vigente mientras la contribución que lo sustenta conserve esa
     * confirmación como su última decisión; si no, se retira y el nivel que dependía de él se recalcula al leerlo.
     */
    @Transactional
    public void reevaluarTalento(Long usuarioId) {
        reevaluarTalentosDe(usuarioId);
    }

    private void reevaluarTalentosDe(Long usuarioId) {
        List<TalentoReconocimiento> vigentes = talentos.findByUsuarioIdOrderByReconocidoEnAsc(usuarioId).stream()
                .filter(TalentoReconocimiento::vigente).toList();
        if (vigentes.isEmpty()) {
            return;
        }
        Map<Long, DecisionContribucion> sustentos = decisiones.findAllById(vigentes.stream()
                        .map(TalentoReconocimiento::getDecisionContribucionId).toList()).stream()
                .collect(Collectors.toMap(DecisionContribucion::getId, Function.identity()));
        Map<Long, DecisionContribucion> ult = ultimas(sustentos.values().stream()
                .map(DecisionContribucion::getContribucionId).collect(Collectors.toSet()));
        Instant ahora = reloj.instant();
        for (TalentoReconocimiento t : vigentes) {
            DecisionContribucion sustento = sustentos.get(t.getDecisionContribucionId());
            DecisionContribucion ultima = ult.get(sustento.getContribucionId());
            if (ultima == null || !ultima.getId().equals(sustento.getId())) {
                t.retirar(ahora);
            }
        }
        talentos.flush();
    }

    /** Motivo, autor, operación y momento que se registran con un ajuste de puntaje (RV2-03.2). */
    private record OrigenAjuste(String motivo, Long actorId, UUID operacion, Instant t) {
    }

    private void ajustePersonal(Long hitoId, Long usuarioId, int antes, int despues, Long respaldoVersionId,
                                OrigenAjuste causa) {
        if (antes != despues) {
            ajustes.saveAndFlush(new AjustePuntaje(hitoId, usuarioId, AmbitoPuntaje.PERSONAL, antes, despues,
                    respaldoVersionId, null, null, causa.motivo(), causa.actorId(), causa.operacion(), causa.t()));
        }
    }
}
