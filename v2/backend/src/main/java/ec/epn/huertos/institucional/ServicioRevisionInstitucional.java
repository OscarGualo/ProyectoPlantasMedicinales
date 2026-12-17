package ec.epn.huertos.institucional;

import ec.epn.huertos.acceso.Asignacion;
import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.ConsultaAmbitoHuerto.UbicacionHuerto;
import ec.epn.huertos.acceso.Permiso;
import ec.epn.huertos.acceso.ServicioAsignaciones;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.institucional.ConsultaHitos.HitoRevisable;
import ec.epn.huertos.institucional.ConsultaHitos.RespaldoRevisable;
import ec.epn.huertos.institucional.ConsultaRevisionHuerto.CampoFicha;
import ec.epn.huertos.institucional.ConsultaRevisionHuerto.FichaRevision;
import ec.epn.huertos.institucional.ConsultaRevisionHuerto.RevisionVigente;
import ec.epn.huertos.institucional.ConsultaRevisionHuerto.ZonaFicha;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Revisión institucional (M4): ficha del huerto (HU-026, HU-047 a HU-051; RF-036, RF-090 a RF-095, RF-135, RF-146)
 * y respaldos de los hitos del juego (HU-052 a HU-054; RF-094, RF-150; RV2-17.3). Solo registra expedientes y
 * decisiones: no modifica la publicación ni el puntaje. M3 aplica la validación al publicar y escucha
 * {@link ValidacionHuertoRevocada}; M10 escucha {@link DecisionHitoRegistrada} y recalcula (diseño detallado,
 * Figuras 13 y 31).
 */
@Service
@RequiredArgsConstructor
public class ServicioRevisionInstitucional {

    private static final String CAMPO_MOTIVO = "motivo";

    static final String PENDIENTE = "PENDIENTE";

    private final ExpedienteHuertoRepositorio expedientes;
    private final ExpedienteHuertoFotoRepositorio fotos;
    private final DecisionMspRepositorio decisiones;
    private final AccesoExpedienteRepositorio accesos;
    private final ConsultaRevisionHuerto revisiones;
    private final ExpedienteHitoRepositorio expedientesHito;
    private final RespaldoEvaluadoRepositorio evaluados;
    private final DecisionHitoRepositorio decisionesHito;
    private final DecisionRespaldoRepositorio alcances;
    private final ConsultaHitos hitos;
    private final AutorizacionAmbito autorizacion;
    private final ServicioAsignaciones cuentas;
    private final ApplicationEventPublisher eventos;
    private final Clock reloj;

    public record FotoRespaldo(Long fotoId, String finalidad) {
    }

    /** Envío ya autorizado y validado por M3, que bloqueó el huerto antes de llamar. */
    public record EnvioRecibido(Long huertoId, Long revisionId, UUID claveOperacion, List<FotoRespaldo> fotos,
                                Long subsanaExpedienteId, Long enviadoPor, Long asignacionId) {
    }

    public record SolicitudDecision(String resultado, String motivo, Integer revisionEsperada) {
    }

    public record SolicitudRevocacionHuerto(Long validacionEsperada, String motivo) {
    }

    public record DecisionVista(Long id, Long expedienteId, ResultadoDecision resultado, String actor, String motivo,
                                Instant decididaEn, Long decisionPreviaId) {
    }

    /** Fila de la bandeja: {@code estado} es PENDIENTE, VALIDADA, OBSERVADA o REVOCADA. */
    public record ExpedienteResumen(Long id, Long huertoId, String huerto, String provincia, String parroquia,
                                    int revision, int numeroEnvio, Instant enviadoEn, String enviadoPor,
                                    String estado, boolean revisionVigente, Long subsanaExpedienteId) {
    }

    public record FotoVista(Long fotoId, String finalidad, String url) {
    }

    public record Diferencia(String etiqueta, String anterior, String actual) {
    }

    public record EnvioHistorial(Long expedienteId, int revision, int numeroEnvio, Instant enviadoEn,
                                 Long subsanaExpedienteId, String estado, List<DecisionVista> decisiones) {
    }

    /**
     * Expediente para el representante: revisión enviada, respaldos, decisiones, historial del huerto y diferencias
     * con la última revisión validada anterior. {@code decidible} indica que la revisión sigue vigente y sin
     * decisión; {@code validacionVigenteId} habilita la revocación.
     */
    public record ExpedienteVista(ExpedienteResumen resumen, FichaRevision ficha, List<FotoVista> fotos,
                                  List<DecisionVista> decisiones, List<EnvioHistorial> historial,
                                  Integer revisionValidadaAnterior, List<Diferencia> diferencias,
                                  int revisionVigente, Long validacionVigenteId, boolean decidible) {
    }

    /** Lo que M3 necesita para derivar {@code EstadoFicha} y mostrar MSG-33 al líder. */
    public record SituacionFicha(Long expedienteId, String estadoExpediente, Long validacionVigenteId,
                                 Long expedienteObservadoId, String observacion) {
    }

    public record ValidacionVigente(Long decisionId, Long expedienteId) {
    }

    /**
     * Expediente de hito para el representante: {@code estado} es PENDIENTE o el tipo de la última decisión;
     * {@code decisionVigenteId} es lo que se devuelve como {@code decisionPreviaId} al decidir de nuevo;
     * {@code vigente} indica que todos sus respaldos siguen siendo la versión vigente.
     */
    public record ExpedienteHitoVista(Long id, int numero, Long hitoId, Long huertoId, String huerto, String mision,
                                      int puntos, String regla, String enviadoPor, Instant enviadoEn,
                                      boolean vigente, String estado, String motivo, String decididaPor,
                                      Instant decididaEn, Long decisionVigenteId,
                                      List<RespaldoRevisable> respaldos) {
    }

    /** Versión de respaldo sometida al MSP con las decisiones que la alcanzan, en orden cronológico. */
    public record VerificacionRespaldo(Long hitoId, Long expedienteId, Long respaldoVersionId,
                                       List<DecisionHito> decisiones) {
    }

    // ---------------------------------------------------------------- envío (lo invoca M3)

    /**
     * Registra el expediente de la revisión vigente (HU-047, HU-050). Un reenvío idéntico con la misma clave
     * devuelve el expediente original; con otros datos, MSG-24. Si la revisión ya tiene un expediente sin decisión
     * o validado, MSG-34. Un envío posterior a una observación la subsana y la referencia.
     */
    @Transactional
    public ExpedienteHuerto recibir(EnvioRecibido e) {
        Optional<ExpedienteHuerto> previo = expedientes.findByClaveOperacion(e.claveOperacion());
        if (previo.isPresent()) {
            ExpedienteHuerto p = previo.get();
            if (p.getHuertoId().equals(e.huertoId()) && p.getRevisionHuertoId().equals(e.revisionId())
                    && mismasFotos(p.getId(), e.fotos())) {
                return p;
            }
            throw ErrorNegocio.de(Mensaje.MSG_24);
        }
        List<ExpedienteHuerto> deRevision = expedientes.findByRevisionHuertoIdOrderByNumeroEnvioDesc(e.revisionId());
        Map<Long, List<DecisionMsp>> porExpediente = decisionesDe(deRevision);
        for (ExpedienteHuerto x : deRevision) {
            String estado = estado(porExpediente.get(x.getId()));
            if (PENDIENTE.equals(estado) || ResultadoDecision.VALIDADA.name().equals(estado)) {
                throw ErrorNegocio.de(Mensaje.MSG_34);
            }
        }
        Long observado = observadoPendiente(e.huertoId()).map(ExpedienteHuerto::getId).orElse(null);
        if (e.subsanaExpedienteId() != null && !e.subsanaExpedienteId().equals(observado)) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        ExpedienteHuerto nuevo = expedientes.save(new ExpedienteHuerto(e.huertoId(), e.revisionId(),
                deRevision.size() + 1, observado, e.claveOperacion(), e.enviadoPor(), e.asignacionId(),
                reloj.instant()));
        for (FotoRespaldo f : e.fotos()) {
            fotos.save(new ExpedienteHuertoFoto(nuevo.getId(), f.fotoId(), f.finalidad()));
        }
        return nuevo;
    }

    /** Estado de la revisión vigente y observación por subsanar, para la gestión del líder. */
    @Transactional(readOnly = true)
    public SituacionFicha situacion(Long huertoId, Long revisionVigenteId) {
        List<ExpedienteHuerto> delHuerto = expedientes.findByHuertoIdOrderByEnviadoEnDescIdDesc(huertoId);
        Map<Long, List<DecisionMsp>> porExpediente = decisionesDe(delHuerto);
        ExpedienteHuerto ultimo = delHuerto.stream()
                .filter(x -> x.getRevisionHuertoId().equals(revisionVigenteId)).findFirst().orElse(null);
        Long validacion = validacionDe(revisionVigenteId).map(ValidacionVigente::decisionId).orElse(null);
        ExpedienteHuerto observado = delHuerto.isEmpty() ? null : delHuerto.getFirst();
        String motivo = null;
        if (observado != null && ResultadoDecision.OBSERVADA.name().equals(estado(porExpediente.get(observado.getId())))) {
            motivo = porExpediente.get(observado.getId()).getFirst().getMotivo();
        } else {
            observado = null;
        }
        return new SituacionFicha(ultimo == null ? null : ultimo.getId(),
                ultimo == null ? null : estado(porExpediente.get(ultimo.getId())), validacion,
                observado == null ? null : observado.getId(), motivo);
    }

    /** Validación favorable y sin revocar de la revisión, si existe (habilita publicar: RV2-03.1). */
    @Transactional(readOnly = true)
    public Optional<ValidacionVigente> validacionVigente(Long revisionId) {
        return validacionDe(revisionId);
    }

    private Optional<ValidacionVigente> validacionDe(Long revisionId) {
        List<ExpedienteHuerto> deRevision = expedientes.findByRevisionHuertoIdOrderByNumeroEnvioDesc(revisionId);
        Map<Long, List<DecisionMsp>> porExpediente = decisionesDe(deRevision);
        for (ExpedienteHuerto x : deRevision) {
            List<DecisionMsp> ds = porExpediente.get(x.getId());
            if (ResultadoDecision.VALIDADA.name().equals(estado(ds))) {
                return Optional.of(new ValidacionVigente(ds.getFirst().getId(), x.getId()));
            }
        }
        return Optional.empty();
    }

    /** Envíos y decisiones del huerto para su líder (HU-050: la observación anterior sigue accesible). */
    @Transactional(readOnly = true)
    public List<EnvioHistorial> historial(Long huertoId) {
        return historialDe(expedientes.findByHuertoIdOrderByEnviadoEnDescIdDesc(huertoId), false);
    }

    // ---------------------------------------------------------------- representante del MSP

    /** Bandeja del representante: expedientes de los huertos de su territorio, primero los pendientes. */
    @Transactional(readOnly = true)
    public List<ExpedienteResumen> bandeja() {
        List<UbicacionHuerto> huertos = autorizacion.huertosEnTerritorio(Permiso.REVISION_MSP);
        if (huertos.isEmpty()) {
            return List.of();
        }
        Map<Long, UbicacionHuerto> porId = huertos.stream()
                .collect(Collectors.toMap(UbicacionHuerto::huertoId, Function.identity()));
        List<ExpedienteHuerto> lista = expedientes.findByHuertoIdInOrderByEnviadoEnDescIdDesc(porId.keySet());
        Map<Long, List<DecisionMsp>> porExpediente = decisionesDe(lista);
        Map<Long, Integer> numeros = revisiones.numeros(lista.stream().map(ExpedienteHuerto::getRevisionHuertoId)
                .collect(Collectors.toSet()));
        Map<Long, RevisionVigente> vigentes = revisiones.vigentes(porId.keySet());
        return lista.stream()
                .map(x -> resumen(x, porId.get(x.getHuertoId()), numeros, vigentes, porExpediente))
                .sorted(Comparator.comparing((ExpedienteResumen r) -> !(PENDIENTE.equals(r.estado())
                        && r.revisionVigente())))
                .toList();
    }

    /**
     * HU-026: expediente de un huerto del territorio del representante; el acceso queda registrado. Fuera de
     * ámbito o inexistente, MSG-47.
     */
    @Transactional
    public ExpedienteVista consultar(Long expedienteId) {
        ExpedienteHuerto e = cargar(expedienteId);
        Asignacion a = autorizacion.exigirTerritorialHuerto(Permiso.REVISION_MSP, e.getHuertoId());
        accesos.save(new AccesoExpediente(e.getId(), a.getUsuarioId(), a.getId(), reloj.instant()));
        return vista(e);
    }

    /** HU-048 y HU-049: valida u observa la revisión vigente; una revisión superada o ya decidida es MSG-34. */
    @Transactional
    public DecisionVista decidir(Long expedienteId, SolicitudDecision s) {
        ExpedienteHuerto e = cargar(expedienteId);
        Asignacion a = autorizacion.exigirTerritorialHuerto(Permiso.REVISION_MSP, e.getHuertoId());
        ResultadoDecision resultado = resultadoDe(s == null ? null : s.resultado());
        String motivo = limpio(s.motivo());
        if (resultado == ResultadoDecision.OBSERVADA && motivo == null) {
            throw ErrorNegocio.campoObligatorio("Motivo de la observación", CAMPO_MOTIVO);
        }
        if (s.revisionEsperada() == null) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        RevisionVigente v = revisiones.bloquearVigente(e.getHuertoId())
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        if (!v.revisionId().equals(e.getRevisionHuertoId()) || v.numero() != s.revisionEsperada()
                || !decisiones.findByExpedienteHuertoIdOrderByDecididaEnAscIdAsc(e.getId()).isEmpty()) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        DecisionMsp d = decisiones.save(new DecisionMsp(e.getId(), null, resultado, a.getUsuarioId(), a.getId(),
                motivo, reloj.instant()));
        return vistaDecision(d, true);
    }

    /**
     * HU-051: revoca la validación vigente de la revisión vigente del huerto. La publicación se cierra en la misma
     * transacción por medio de {@link ValidacionHuertoRevocada}. Sin validación vigente o con otra validación
     * distinta de la esperada, MSG-34.
     */
    @Transactional
    public DecisionVista revocar(Long huertoId, SolicitudRevocacionHuerto s) {
        Asignacion a = autorizacion.exigirTerritorialHuerto(Permiso.REVISION_MSP, huertoId);
        String motivo = limpio(s == null ? null : s.motivo());
        if (motivo == null) {
            throw ErrorNegocio.campoObligatorio("Motivo de la revocación", CAMPO_MOTIVO);
        }
        RevisionVigente v = revisiones.bloquearVigente(huertoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        ValidacionVigente val = validacionDe(v.revisionId()).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_34));
        if (!val.decisionId().equals(s.validacionEsperada())) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        DecisionMsp d = decisiones.save(new DecisionMsp(val.expedienteId(), val.decisionId(),
                ResultadoDecision.REVOCADA, a.getUsuarioId(), a.getId(), motivo, reloj.instant()));
        eventos.publishEvent(new ValidacionHuertoRevocada(huertoId, d.getId()));
        return vistaDecision(d, true);
    }

    /** Accesos registrados a un expediente (auditoría; RC-I2-16). */
    @Transactional(readOnly = true)
    public List<AccesoExpediente> accesosA(Long expedienteId) {
        return accesos.findByExpedienteHuertoIdOrderByAccedidoEn(expedienteId);
    }

    // ---------------------------------------------------------------- hitos del juego (RV2-17.3)

    /**
     * Abre el expediente del hito con las versiones exactas de respaldo que el líder confirmó. Lo invoca M10 en la
     * misma transacción de la confirmación (ServicioPuntaje usa ServicioRevisionInstitucional, Figura 3).
     */
    @Transactional
    public ExpedienteHito recibirHito(Long hitoId, Collection<Long> respaldoVersionIds, Long enviadoPor) {
        int numero = expedientesHito.findFirstByHitoIdOrderByNumeroDesc(hitoId).map(ExpedienteHito::getNumero)
                .orElse(0);
        ExpedienteHito e = expedientesHito.saveAndFlush(new ExpedienteHito(hitoId, numero + 1, enviadoPor,
                reloj.instant()));
        for (Long v : respaldoVersionIds) {
            evaluados.save(new RespaldoEvaluado(e.getId(), v, hitoId));
        }
        evaluados.flush();
        return e;
    }

    /** Verificación de los respaldos sometidos de los hitos dados (M10 la usa para el tablero y el ranking). */
    @Transactional(readOnly = true)
    public List<VerificacionRespaldo> verificacionesHito(Collection<Long> hitoIds) {
        if (hitoIds.isEmpty()) {
            return List.of();
        }
        List<RespaldoEvaluado> evs = evaluados.findByHitoIdIn(hitoIds);
        Map<Long, List<DecisionHito>> porEvaluado = decisionesPorEvaluado(evs.stream()
                .map(RespaldoEvaluado::getExpedienteHitoId).collect(Collectors.toSet()));
        return evs.stream().map(x -> new VerificacionRespaldo(x.getHitoId(), x.getExpedienteHitoId(),
                x.getRespaldoVersionId(), porEvaluado.getOrDefault(x.getId(), List.of()))).toList();
    }

    /** HU-052 a HU-054: expedientes de hito vigentes de los huertos del territorio, primero los pendientes. */
    @Transactional(readOnly = true)
    public List<ExpedienteHitoVista> bandejaHitos() {
        List<Long> huertos = autorizacion.huertosEnTerritorio(Permiso.REVISION_MSP).stream()
                .map(UbicacionHuerto::huertoId).toList();
        Map<Long, HitoRevisable> porHito = huertos.isEmpty() ? Map.of() : hitos.hitosDe(huertos).stream()
                .collect(Collectors.toMap(HitoRevisable::hitoId, Function.identity()));
        if (porHito.isEmpty()) {
            return List.of();
        }
        Map<Long, Set<Long>> vigentes = new java.util.HashMap<>();
        return expedientesHito.findByHitoIdInOrderByNumeroAsc(porHito.keySet()).stream()
                .map(e -> vistaHito(e, porHito.get(e.getHitoId()),
                        vigentes.computeIfAbsent(e.getHitoId(), hitos::versionesVigentes)))
                .filter(ExpedienteHitoVista::vigente)
                .sorted(Comparator.comparing((ExpedienteHitoVista x) -> !PENDIENTE.equals(x.estado()))
                        .thenComparing(ExpedienteHitoVista::enviadoEn))
                .toList();
    }

    /** Expediente de hito de un huerto del territorio del representante; fuera de ámbito, MSG-47. */
    @Transactional(readOnly = true)
    public ExpedienteHitoVista expedienteHito(Long expedienteHitoId) {
        ExpedienteHito e = cargarHito(expedienteHitoId);
        HitoRevisable h = hitos.hito(e.getHitoId()).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        autorizacion.exigirTerritorialHuerto(Permiso.REVISION_MSP, h.huertoId());
        return vistaHito(e, h, hitos.versionesVigentes(e.getHitoId()));
    }

    /**
     * HU-052 a HU-054 (Figura 31): bloquea el hito y comprueba que los respaldos del expediente sigan vigentes y que
     * la última decisión sea la que vio el representante; si no, MSG-34. Observar y revocar exigen motivo; solo se
     * revoca una verificación. Repetir la decisión vigente no crea otra. Publica {@link DecisionHitoRegistrada}.
     */
    @Transactional
    public DecisionHito decidirHito(SolicitudDecisionHito s) {
        ExpedienteHito e = cargarHito(s == null ? null : s.expedienteHitoId());
        HitoRevisable h = hitos.bloquear(e.getHitoId()).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        Asignacion a = autorizacion.exigirTerritorialHuerto(Permiso.REVISION_MSP, h.huertoId());
        if (s.tipo() == null) {
            throw ErrorNegocio.campoObligatorio("Decisión", "tipo");
        }
        String motivo = limpio(s.motivo());
        if (s.tipo() != TipoDecisionHito.VERIFICADA && motivo == null) {
            throw ErrorNegocio.campoObligatorio("Motivo", CAMPO_MOTIVO);
        }
        List<RespaldoEvaluado> evs = evaluados.findByExpedienteHitoId(e.getId());
        Set<Long> vigentes = hitos.versionesVigentes(e.getHitoId());
        List<DecisionHito> previas = decisionesHito.findByExpedienteHitoIdInOrderByDecididaEnAscIdAsc(
                List.of(e.getId()));
        DecisionHito ultima = previas.isEmpty() ? null : previas.getLast();
        if (evs.stream().anyMatch(x -> !vigentes.contains(x.getRespaldoVersionId()))
                || !Objects.equals(s.decisionPreviaId(), ultima == null ? null : ultima.getId())) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        if (ultima != null && ultima.getTipo() == s.tipo()) {
            return ultima;
        }
        if (s.tipo() == TipoDecisionHito.REVOCADA && (ultima == null
                || ultima.getTipo() != TipoDecisionHito.VERIFICADA)) {
            throw new ec.epn.huertos.comun.SolicitudInvalida("Solo se revoca una verificación vigente.");
        }
        DecisionHito d = decisionesHito.saveAndFlush(new DecisionHito(e.getId(), ultima == null ? null
                : ultima.getId(), s.tipo(), a.getUsuarioId(), a.getId(), motivo, reloj.instant()));
        for (RespaldoEvaluado x : evs) {
            alcances.save(new DecisionRespaldo(d.getId(), x.getId(), e.getId()));
        }
        alcances.flush();
        eventos.publishEvent(new DecisionHitoRegistrada(e.getHitoId(), e.getId(), d.getTipo().name(),
                d.getDecididaEn()));
        return d;
    }

    private ExpedienteHitoVista vistaHito(ExpedienteHito e, HitoRevisable h, Set<Long> vigentes) {
        List<RespaldoEvaluado> evs = evaluados.findByExpedienteHitoId(e.getId());
        List<DecisionHito> ds = decisionesHito.findByExpedienteHitoIdInOrderByDecididaEnAscIdAsc(List.of(e.getId()));
        DecisionHito ultima = ds.isEmpty() ? null : ds.getLast();
        Map<Long, RespaldoRevisable> contenido = hitos.respaldos(evs.stream()
                .map(RespaldoEvaluado::getRespaldoVersionId).toList());
        return new ExpedienteHitoVista(e.getId(), e.getNumero(), h.hitoId(), h.huertoId(), h.huerto(), h.mision(),
                h.puntos(), h.regla(), cuentas.nombreDeCuenta(e.getEnviadoPor()), e.getEnviadoEn(),
                evs.stream().allMatch(x -> vigentes.contains(x.getRespaldoVersionId())),
                ultima == null ? PENDIENTE : ultima.getTipo().name(), ultima == null ? null : ultima.getMotivo(),
                ultima == null ? null : cuentas.nombreDeCuenta(ultima.getActorId()),
                ultima == null ? null : ultima.getDecididaEn(), ultima == null ? null : ultima.getId(),
                evs.stream().map(x -> contenido.get(x.getRespaldoVersionId())).toList());
    }

    /** {respaldo evaluado, decisiones que lo alcanzan} de los expedientes dados. */
    private Map<Long, List<DecisionHito>> decisionesPorEvaluado(Collection<Long> expedienteIds) {
        if (expedienteIds.isEmpty()) {
            return Map.of();
        }
        List<DecisionHito> ds = decisionesHito.findByExpedienteHitoIdInOrderByDecididaEnAscIdAsc(expedienteIds);
        Map<Long, DecisionHito> porId = ds.stream().collect(Collectors.toMap(DecisionHito::getId,
                Function.identity()));
        Map<Long, List<DecisionHito>> mapa = new java.util.HashMap<>();
        if (!ds.isEmpty()) {
            alcances.findByDecisionHitoIdIn(porId.keySet()).stream()
                    .sorted(Comparator.comparing((DecisionRespaldo x) -> porId.get(x.getDecisionHitoId())
                            .getDecididaEn()).thenComparing(DecisionRespaldo::getDecisionHitoId))
                    .forEach(x -> mapa.computeIfAbsent(x.getRespaldoEvaluadoId(), k -> new ArrayList<>())
                            .add(porId.get(x.getDecisionHitoId())));
        }
        return mapa;
    }

    private ExpedienteHito cargarHito(Long expedienteHitoId) {
        return (expedienteHitoId == null ? Optional.<ExpedienteHito>empty()
                : expedientesHito.findById(expedienteHitoId)).orElseThrow(() -> {
            autorizacion.actor();
            return ErrorNegocio.de(Mensaje.MSG_47);
        });
    }

    // ---------------------------------------------------------------- apoyo

    private ExpedienteVista vista(ExpedienteHuerto e) {
        List<ExpedienteHuerto> delHuerto = expedientes.findByHuertoIdOrderByEnviadoEnDescIdDesc(e.getHuertoId());
        Map<Long, List<DecisionMsp>> porExpediente = decisionesDe(delHuerto);
        Map<Long, Integer> numeros = revisiones.numeros(delHuerto.stream()
                .map(ExpedienteHuerto::getRevisionHuertoId).collect(Collectors.toSet()));
        RevisionVigente vigente = revisiones.vigentes(List.of(e.getHuertoId())).get(e.getHuertoId());
        FichaRevision ficha = revisiones.ficha(e.getRevisionHuertoId()).orElseThrow();
        UbicacionHuerto u = new UbicacionHuerto(e.getHuertoId(), ficha.nombre(), null,
                valor(ficha, "provincia"), valor(ficha, "parroquia"));
        ExpedienteResumen resumen = resumen(e, u, numeros, Map.of(e.getHuertoId(), vigente), porExpediente);

        // Última revisión validada anterior a la enviada, para mostrar qué cambió.
        int numero = numeros.get(e.getRevisionHuertoId());
        Optional<ExpedienteHuerto> anterior = delHuerto.stream()
                .filter(x -> numeros.get(x.getRevisionHuertoId()) < numero)
                .filter(x -> {
                    List<DecisionMsp> ds = porExpediente.get(x.getId());
                    return !ds.isEmpty() && ds.getFirst().getResultado() == ResultadoDecision.VALIDADA;
                })
                .findFirst();
        Integer numeroAnterior = anterior.map(x -> numeros.get(x.getRevisionHuertoId())).orElse(null);
        List<Diferencia> diferencias = anterior
                .flatMap(x -> revisiones.ficha(x.getRevisionHuertoId()))
                .map(previa -> diferencias(previa, ficha))
                .orElse(List.of());

        boolean decidible = PENDIENTE.equals(resumen.estado()) && resumen.revisionVigente();
        Long validacion = validacionDe(vigente.revisionId()).map(ValidacionVigente::decisionId).orElse(null);
        return new ExpedienteVista(resumen, ficha,
                fotos.findByExpedienteHuertoIdOrderByFotoId(e.getId()).stream()
                        .map(f -> new FotoVista(f.getFotoId(), f.getFinalidad(), "/api/fotos/" + f.getFotoId()))
                        .toList(),
                porExpediente.get(e.getId()).stream().map(d -> vistaDecision(d, true)).toList(),
                historialDe(delHuerto, true), numeroAnterior, diferencias, vigente.numero(), validacion, decidible);
    }

    private List<EnvioHistorial> historialDe(List<ExpedienteHuerto> lista, boolean conActor) {
        Map<Long, List<DecisionMsp>> porExpediente = decisionesDe(lista);
        Map<Long, Integer> numeros = revisiones.numeros(lista.stream().map(ExpedienteHuerto::getRevisionHuertoId)
                .collect(Collectors.toSet()));
        return lista.stream().map(x -> new EnvioHistorial(x.getId(), numeros.get(x.getRevisionHuertoId()),
                        x.getNumeroEnvio(), x.getEnviadoEn(), x.getSubsanaExpedienteId(),
                        estado(porExpediente.get(x.getId())),
                        porExpediente.get(x.getId()).stream().map(d -> vistaDecision(d, conActor)).toList()))
                .toList();
    }

    private ExpedienteResumen resumen(ExpedienteHuerto x, UbicacionHuerto u, Map<Long, Integer> numeros,
                                      Map<Long, RevisionVigente> vigentes, Map<Long, List<DecisionMsp>> decs) {
        RevisionVigente v = vigentes.get(x.getHuertoId());
        return new ExpedienteResumen(x.getId(), x.getHuertoId(), u == null ? null : u.nombre(),
                u == null ? null : u.provincia(), u == null ? null : u.parroquia(),
                numeros.get(x.getRevisionHuertoId()), x.getNumeroEnvio(), x.getEnviadoEn(),
                cuentas.nombreDeCuenta(x.getEnviadoPor()), estado(decs.get(x.getId())),
                v != null && v.revisionId().equals(x.getRevisionHuertoId()), x.getSubsanaExpedienteId());
    }

    private static List<Diferencia> diferencias(FichaRevision previa, FichaRevision actual) {
        Map<String, CampoFicha> antes = new LinkedHashMap<>();
        previa.campos().forEach(c -> antes.put(c.clave(), c));
        List<Diferencia> lista = new ArrayList<>();
        for (CampoFicha c : actual.campos()) {
            CampoFicha p = antes.get(c.clave());
            String anterior = p == null ? null : p.valor();
            if (!Objects.equals(anterior, c.valor())) {
                lista.add(new Diferencia(c.etiqueta(), anterior, c.valor()));
            }
        }
        String zonasAntes = resumenZonas(previa.zonas());
        String zonasAhora = resumenZonas(actual.zonas());
        if (!zonasAntes.equals(zonasAhora)) {
            lista.add(new Diferencia("Distribución", zonasAntes, zonasAhora));
        }
        return lista;
    }

    private static String resumenZonas(List<ZonaFicha> zonas) {
        return zonas.stream().map(z -> z.codigo() + " (" + z.tipo().toLowerCase() + ") " + z.geometria())
                .collect(Collectors.joining("; "));
    }

    private static String valor(FichaRevision f, String clave) {
        return f.campos().stream().filter(c -> c.clave().equals(clave)).map(CampoFicha::valor)
                .findFirst().orElse(null);
    }

    private Optional<ExpedienteHuerto> observadoPendiente(Long huertoId) {
        List<ExpedienteHuerto> delHuerto = expedientes.findByHuertoIdOrderByEnviadoEnDescIdDesc(huertoId);
        if (delHuerto.isEmpty()) {
            return Optional.empty();
        }
        ExpedienteHuerto ultimo = delHuerto.getFirst();
        List<DecisionMsp> ds = decisiones.findByExpedienteHuertoIdOrderByDecididaEnAscIdAsc(ultimo.getId());
        return ResultadoDecision.OBSERVADA.name().equals(estado(ds)) ? Optional.of(ultimo) : Optional.empty();
    }

    private boolean mismasFotos(Long expedienteId, List<FotoRespaldo> pedidas) {
        Set<FotoRespaldo> guardadas = fotos.findByExpedienteHuertoIdOrderByFotoId(expedienteId).stream()
                .map(f -> new FotoRespaldo(f.getFotoId(), f.getFinalidad())).collect(Collectors.toSet());
        return guardadas.equals(new HashSet<>(pedidas));
    }

    private Map<Long, List<DecisionMsp>> decisionesDe(List<ExpedienteHuerto> lista) {
        Map<Long, List<DecisionMsp>> mapa = new LinkedHashMap<>();
        lista.forEach(x -> mapa.put(x.getId(), new ArrayList<>()));
        if (!lista.isEmpty()) {
            decisiones.findByExpedienteHuertoIdInOrderByDecididaEnAscIdAsc(mapa.keySet())
                    .forEach(d -> mapa.get(d.getExpedienteHuertoId()).add(d));
        }
        return mapa;
    }

    /** PENDIENTE sin decisión; REVOCADA si la validación fue revocada; si no, el resultado del primer acto. */
    static String estado(List<DecisionMsp> ds) {
        if (ds == null || ds.isEmpty()) {
            return PENDIENTE;
        }
        boolean revocada = ds.stream().anyMatch(d -> d.getResultado() == ResultadoDecision.REVOCADA);
        return revocada ? ResultadoDecision.REVOCADA.name() : ds.getFirst().getResultado().name();
    }

    private DecisionVista vistaDecision(DecisionMsp d, boolean conActor) {
        return new DecisionVista(d.getId(), d.getExpedienteHuertoId(), d.getResultado(),
                conActor ? cuentas.nombreDeCuenta(d.getActorId()) : null, d.getMotivo(), d.getDecididaEn(),
                d.getDecisionPreviaId());
    }

    private ExpedienteHuerto cargar(Long expedienteId) {
        return expedientes.findById(expedienteId).orElseThrow(() -> {
            autorizacion.actor();
            return ErrorNegocio.de(Mensaje.MSG_47);
        });
    }

    private static ResultadoDecision resultadoDe(String valor) {
        if (ResultadoDecision.VALIDADA.name().equals(valor)) {
            return ResultadoDecision.VALIDADA;
        }
        if (ResultadoDecision.OBSERVADA.name().equals(valor)) {
            return ResultadoDecision.OBSERVADA;
        }
        throw ErrorNegocio.campoObligatorio("Resultado (validar u observar)", "resultado");
    }

    private static String limpio(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
