package ec.epn.huertos.juego;

import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.ConsultaAmbitoHuerto;
import ec.epn.huertos.acceso.ConsultaAmbitoHuerto.UbicacionHuerto;
import ec.epn.huertos.acceso.LiderSesion;
import ec.epn.huertos.acceso.ServicioAsignaciones;
import ec.epn.huertos.actividades.ActividadDtos.HechoVista;
import ec.epn.huertos.actividades.HechoActualizado;
import ec.epn.huertos.actividades.HechoRespaldo;
import ec.epn.huertos.actividades.ServicioActividades;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.comun.SolicitudInvalida;
import ec.epn.huertos.huertos.ServicioVisibilidadPublica;
import ec.epn.huertos.institucional.DecisionHito;
import ec.epn.huertos.institucional.ServicioDecisionesHito;
import ec.epn.huertos.institucional.TipoDecisionHito;
import ec.epn.huertos.juego.JuegoDtos.AjustePublico;
import ec.epn.huertos.juego.JuegoDtos.AjusteVista;
import ec.epn.huertos.juego.JuegoDtos.ContribucionVista;
import ec.epn.huertos.juego.JuegoDtos.ExpedienteVista;
import ec.epn.huertos.juego.JuegoDtos.FilaComunidad;
import ec.epn.huertos.juego.JuegoDtos.FilaHuerto;
import ec.epn.huertos.juego.JuegoDtos.HechoCandidato;
import ec.epn.huertos.juego.JuegoDtos.MisionTablero;
import ec.epn.huertos.juego.JuegoDtos.NuevoRespaldo;
import ec.epn.huertos.juego.JuegoDtos.RankingVista;
import ec.epn.huertos.juego.JuegoDtos.ReferenciaVista;
import ec.epn.huertos.juego.JuegoDtos.RespaldoEvaluadoVista;
import ec.epn.huertos.juego.JuegoDtos.RespaldoVista;
import ec.epn.huertos.juego.JuegoDtos.ResultadoConfirmacion;
import ec.epn.huertos.juego.JuegoDtos.SolicitudDecisionHito;
import ec.epn.huertos.juego.JuegoDtos.TableroVista;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Puntaje del huerto (RV2-17): respaldos del hito, confirmación del líder (HU-035, HU-088), decisiones del MSP sobre
 * expedientes de hito (HU-052 a HU-054), rectificación al corregir la evidencia (HU-066), tablero privado
 * (HU-034, HU-087) y ranking público de huertos y comunidades (HU-036, HU-067, HU-068). El puntaje se deriva en
 * cada lectura; cada variación queda explicada en ajuste_puntaje.
 */
@Service
@RequiredArgsConstructor
public class ServicioPuntaje {

    static final String CAUSA_VERIFICADO = "Respaldo verificado";
    static final String CAUSA_CORREGIDA = "Evidencia corregida";
    static final String CAUSA_OBSERVADO = "Respaldo observado por el MSP";
    static final String CAUSA_REVOCADA = "Verificación revocada por el MSP";
    static final String CRITERIO = "Puntos verificados por el MSP, de mayor a menor. La posición es uno más el "
            + "número de puntajes superiores: los empates comparten posición y se listan por nombre.";
    static final String CRITERIO_COMUNIDADES = "Cada comunidad cuenta el puntaje de su mejor huerto elegible.";

    private final CampanaRepositorio campanas;
    private final MisionCampanaRepositorio misiones;
    private final HitoHuertoRepositorio hitos;
    private final RespaldoRepositorio respaldos;
    private final RespaldoVersionRepositorio versiones;
    private final ReferenciaEvidenciaRepositorio referencias;
    private final ConfirmacionRespaldoRepositorio confirmaciones;
    private final ExpedienteHitoRepositorio expedientes;
    private final RespaldoEvaluadoRepositorio evaluados;
    private final ContribucionRepositorio contribuciones;
    private final ProgresoMisionRepositorio progresos;
    private final AjustePuntajeRepositorio ajustes;
    private final CargaInstantanea carga;
    private final Campanas campanasVistas;
    private final ServicioProgreso progreso;
    private final ServicioActividades actividades;
    private final ServicioDecisionesHito decisionesMsp;
    private final ServicioVisibilidadPublica visibilidad;
    private final AutorizacionAmbito acceso;
    private final ServicioAsignaciones cuentas;
    private final ConsultaAmbitoHuerto ambito;
    private final JdbcClient jdbc;
    private final Clock reloj;

    /** Datos de la operación que se guardan en cada ajuste que produce. */
    private record Operacion(UUID id, Long actorId, String causa, String motivoPrivado, Long respaldoVersionId,
                             Long decisionId) {
    }

    // ================================================================ respaldo y confirmación del líder

    /**
     * El líder elige el hecho que completa el hito de una misión. Se crea el hito si falta (uno por huerto, misión y
     * campaña) y un respaldo con su versión 1, evaluada por la regla de la misión. Repetir el mismo hecho devuelve
     * el respaldo existente.
     */
    @Transactional
    public TableroVista registrarRespaldo(Long huertoId, NuevoRespaldo s) {
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_47);
        LiderSesion lider = acceso.actor();
        if (s == null || s.misionId() == null) {
            throw ErrorNegocio.campoObligatorio("Misión", "misionId");
        }
        if (s.actividadId() == null) {
            throw ErrorNegocio.campoObligatorio("Hecho que completa el hito", "actividadId");
        }
        MisionCampana m = misiones.findById(s.misionId()).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_14));
        Campana c = campanas.findById(m.getCampanaId()).orElseThrow();
        HechoRespaldo h = actividades.hechoParaRespaldo(s.actividadId())
                .filter(x -> x.huertoId().equals(huertoId)).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        Criterios cr = progreso.criterios(m);
        if (!cr.etapa().equals(h.etapa())) {
            throw new SolicitudInvalida("La misión se completa con un hecho de la etapa " + cr.etapa());
        }
        HitoHuerto hito = hitoDe(huertoId, m);
        hito = hitos.bloquear(hito.getId()).orElseThrow();
        for (Respaldo r : respaldos.findByHitoIdInOrderByIdAsc(List.of(hito.getId()))) {
            RespaldoVersion v = versiones.findFirstByRespaldoIdOrderByNumeroDesc(r.getId()).orElseThrow();
            if (Objects.equals(actividadDeVersion(v.getHechoCompletitudId()), s.actividadId())) {
                return tablero(huertoId);
            }
        }
        Instantanea antes = carga.deHuerto(c.getId(), huertoId);
        Instant ahora = reloj.instant();
        Respaldo r = respaldos.saveAndFlush(new Respaldo(hito.getId(), lider.id(), ahora));
        RespaldoVersion v = crearVersion(r, 1, c, m, h);
        ajustar(c, huertoId, antes, new Operacion(UUID.randomUUID(), lider.id(), null,
                "Respaldo registrado con el hecho " + s.actividadId(), v.getId(), null));
        return tablero(huertoId);
    }

    private HitoHuerto hitoDe(Long huertoId, MisionCampana m) {
        return hitos.findByHuertoIdAndMisionCampanaId(huertoId, m.getId())
                .orElseGet(() -> hitos.saveAndFlush(new HitoHuerto(huertoId, m.getId(), reloj.instant())));
    }

    private RespaldoVersion crearVersion(Respaldo r, int numero, Campana c, MisionCampana m, HechoRespaldo h) {
        ReglaMision.Evaluacion e = ReglaMision.evaluar(c, m, progreso.criterios(m), h,
                acceso.zonaHorariaHuerto(h.huertoId()));
        RespaldoVersion v = versiones.saveAndFlush(new RespaldoVersion(r, numero, h.versionId(), e.huella(),
                e.condicion(), e.detalle(), reloj.instant()));
        int pos = 1;
        for (ReglaMision.Referencia x : e.referencias()) {
            referencias.save(new ReferenciaEvidencia(v.getId(), pos++, x.actividadVersionId(), x.fotoId(), x.clipId(),
                    x.resultadoItemId(), x.finalidad()));
        }
        referencias.flush();
        return v;
    }

    private Long actividadDeVersion(Long actividadVersionId) {
        return jdbc.sql("SELECT actividad_id FROM actividad_version WHERE id = :id").param("id", actividadVersionId)
                .query(Long.class).single();
    }

    /**
     * HU-035 y HU-088: el líder confirma la versión vigente completa del respaldo. El tablero suma la recompensa como
     * reportada (MSG-39) y el respaldo pasa a un expediente para el MSP. Con controles pendientes, MSG-38. Repetir la
     * confirmación conserva una sola recompensa (CA-02).
     */
    @Transactional
    public ResultadoConfirmacion confirmar(Long hitoId, Long respaldoId) {
        HitoHuerto hito = hitos.bloquear(hitoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        acceso.exigirLiderazgoHuerto(hito.getHuertoId(), Mensaje.MSG_47);
        LiderSesion lider = acceso.actor();
        Respaldo r = respaldos.findById(respaldoId).filter(x -> x.getHitoId().equals(hitoId))
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        RespaldoVersion v = versiones.findFirstByRespaldoIdOrderByNumeroDesc(r.getId()).orElseThrow();
        if (confirmaciones.findByRespaldoVersionId(v.getId()).isPresent()) {
            return new ResultadoConfirmacion(false, Mensaje.MSG_39.texto(), tablero(hito.getHuertoId()));
        }
        if (v.getCondicionCalculada() == CondicionRespaldo.PENDIENTE) {
            throw ErrorNegocio.de(Mensaje.MSG_38);
        }
        if (v.getCondicionCalculada() == CondicionRespaldo.INCUMPLIDA) {
            throw new SolicitudInvalida("El respaldo no cumple la regla de la misión: " + v.getDetalleCondicion());
        }
        MisionCampana m = misiones.findById(hito.getMisionCampanaId()).orElseThrow();
        Campana c = campanas.findById(m.getCampanaId()).orElseThrow();
        Instantanea antes = carga.deHuerto(c.getId(), hito.getHuertoId());
        Instant ahora = reloj.instant();
        confirmaciones.saveAndFlush(new ConfirmacionRespaldo(v.getId(), lider.id(), ahora));
        int numero = expedientes.findFirstByHitoIdOrderByNumeroDesc(hitoId).map(ExpedienteHito::getNumero).orElse(0);
        ExpedienteHito e = expedientes.saveAndFlush(new ExpedienteHito(hitoId, numero + 1, lider.id(), ahora));
        evaluados.saveAndFlush(new RespaldoEvaluado(e.getId(), v.getId(), hitoId));
        ajustar(c, hito.getHuertoId(), antes, new Operacion(UUID.randomUUID(), lider.id(), null,
                "Respaldo confirmado por el líder (versión " + v.getNumero() + ")", v.getId(), null));
        return new ResultadoConfirmacion(true, Mensaje.MSG_39.texto(), tablero(hito.getHuertoId()));
    }

    // ================================================================ rectificación por corrección (HU-066)

    /**
     * RV2-17.4: una corrección o una revisión del checklist que cambia lo que usa la regla crea otra versión del
     * respaldo, sin confirmación: la verificación anterior queda histórica. Si la huella no cambia (por ejemplo, una
     * nota de seguimiento), el respaldo y su decisión siguen vigentes.
     */
    @EventListener
    public void alActualizarHecho(HechoActualizado ev) {
        List<Long> versionesHecho = jdbc.sql("SELECT id FROM actividad_version WHERE actividad_id = :a")
                .param("a", ev.actividadId()).query(Long.class).list();
        List<Long> respaldoIds = versiones.respaldosQueUsan(versionesHecho);
        if (respaldoIds.isEmpty()) {
            return;
        }
        Map<Long, List<Respaldo>> porHito = respaldos.findAllById(respaldoIds).stream()
                .collect(Collectors.groupingBy(Respaldo::getHitoId, TreeMap::new, Collectors.toList()));
        for (Map.Entry<Long, List<Respaldo>> e : porHito.entrySet()) {
            HitoHuerto hito = hitos.bloquear(e.getKey()).orElseThrow();
            MisionCampana m = misiones.findById(hito.getMisionCampanaId()).orElseThrow();
            Campana c = campanas.findById(m.getCampanaId()).orElseThrow();
            Instantanea antes = carga.deHuerto(c.getId(), hito.getHuertoId());
            Long ultima = null;
            for (Respaldo r : e.getValue()) {
                RespaldoVersion v = versiones.findFirstByRespaldoIdOrderByNumeroDesc(r.getId()).orElseThrow();
                HechoRespaldo h = actividades.hechoParaRespaldo(actividadDeVersion(v.getHechoCompletitudId()))
                        .orElseThrow();
                ReglaMision.Evaluacion nueva = ReglaMision.evaluar(c, m, progreso.criterios(m), h,
                        acceso.zonaHorariaHuerto(hito.getHuertoId()));
                if (!nueva.huella().equals(v.getHuellaDeterminante())) {
                    ultima = crearVersion(r, v.getNumero() + 1, c, m, h).getId();
                }
            }
            if (ultima == null) {
                continue;
            }
            Operacion op = new Operacion(UUID.randomUUID(), ev.actorId(), CAUSA_CORREGIDA, ev.motivo(), ultima, null);
            Instantanea despues = ajustar(c, hito.getHuertoId(), antes, op);
            progreso.revisarContribuciones(despues, List.of(hito.getId()), ev.actorId(), ev.motivo(), op.id());
        }
    }

    // ================================================================ decisión del MSP (HU-052 a HU-054)

    /**
     * El MSP verifica, observa o revoca el expediente que abrió. Si un respaldo del expediente ya no es la versión
     * vigente, MSG-34 sin decisión nueva. Observar y revocar exigen motivo; solo se revoca una verificación. Repetir
     * la última decisión no crea otra.
     */
    @Transactional
    public ExpedienteVista decidir(Long expedienteId, SolicitudDecisionHito s) {
        ExpedienteHito e = expedientes.findById(expedienteId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        HitoHuerto hito = hitos.bloquear(e.getHitoId()).orElseThrow();
        decisionesMsp.exigirRevision(hito.getHuertoId());
        TipoDecisionHito tipo;
        try {
            tipo = TipoDecisionHito.valueOf(s == null || s.tipo() == null ? "" : s.tipo());
        } catch (IllegalArgumentException ex) {
            throw ErrorNegocio.campoObligatorio("Decisión", "tipo");
        }
        MisionCampana m = misiones.findById(hito.getMisionCampanaId()).orElseThrow();
        Campana c = campanas.findById(m.getCampanaId()).orElseThrow();
        Instantanea antes = carga.deHuerto(c.getId(), hito.getHuertoId());
        List<RespaldoEvaluado> evs = evaluados.findByExpedienteHitoId(e.getId());
        if (evs.stream().anyMatch(x -> !antes.esVigente(x.getRespaldoVersionId()))) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        List<DecisionHito> previas = decisionesMsp.decisionesDe(List.of(e.getId()));
        DecisionHito ultima = previas.isEmpty() ? null : previas.getLast();
        if (ultima != null && ultima.getTipo() == tipo) {
            return expediente(e, carga.deHuerto(c.getId(), hito.getHuertoId()));
        }
        if (tipo == TipoDecisionHito.REVOCADA && (ultima == null || ultima.getTipo() != TipoDecisionHito.VERIFICADA)) {
            throw new SolicitudInvalida("Solo se revoca una verificación vigente.");
        }
        DecisionHito d = decisionesMsp.registrar(hito.getHuertoId(), e.getId(), ultima == null ? null : ultima.getId(),
                tipo, s.motivo(), evs.stream().map(RespaldoEvaluado::getId).toList());
        String causa = switch (tipo) {
            case VERIFICADA -> CAUSA_VERIFICADO;
            case OBSERVADA -> CAUSA_OBSERVADO;
            case REVOCADA -> CAUSA_REVOCADA;
        };
        Instantanea despues = ajustar(c, hito.getHuertoId(), antes, new Operacion(UUID.randomUUID(), d.getActorId(),
                causa, d.getMotivo(), evs.getFirst().getRespaldoVersionId(), d.getId()));
        return expediente(e, despues);
    }

    /** Bandeja de hitos del MSP: expedientes vigentes de los huertos de su territorio, pendientes primero. */
    @Transactional(readOnly = true)
    public List<ExpedienteVista> bandeja() {
        Set<Long> territorio = decisionesMsp.huertosRevisables().stream().map(UbicacionHuerto::huertoId)
                .collect(Collectors.toSet());
        Campana c = campanasVistas.vigente();
        Instantanea snap = carga.deCampana(c.getId());
        List<Long> hitoIds = snap.hitos().values().stream().filter(h -> territorio.contains(h.getHuertoId()))
                .map(HitoHuerto::getId).toList();
        if (hitoIds.isEmpty()) {
            return List.of();
        }
        return expedientes.findByHitoIdInOrderByNumeroAsc(hitoIds).stream().map(e -> expediente(e, snap))
                .filter(ExpedienteVista::vigente)
                .sorted(Comparator.comparing((ExpedienteVista x) -> !"PENDIENTE".equals(x.estado()))
                        .thenComparing(ExpedienteVista::enviadoEn))
                .toList();
    }

    private ExpedienteVista expediente(ExpedienteHito e, Instantanea snap) {
        HitoHuerto hito = snap.hitos().get(e.getHitoId());
        MisionCampana m = snap.misiones().get(hito.getMisionCampanaId());
        Campana c = campanas.findById(m.getCampanaId()).orElseThrow();
        List<RespaldoEvaluado> evs = evaluados.findByExpedienteHitoId(e.getId());
        List<DecisionHito> ds = decisionesMsp.decisionesDe(List.of(e.getId()));
        DecisionHito ultima = ds.isEmpty() ? null : ds.getLast();
        boolean vigente = evs.stream().allMatch(x -> snap.esVigente(x.getRespaldoVersionId()));
        Map<Long, RespaldoVersion> porId = snap.versionesPorRespaldo().values().stream().flatMap(List::stream)
                .collect(Collectors.toMap(RespaldoVersion::getId, Function.identity()));
        List<RespaldoVersion> vs = evs.stream().map(x -> porId.get(x.getRespaldoVersionId())).toList();
        Map<Long, List<ReferenciaEvidencia>> refs = referencias
                .findByRespaldoVersionIdInOrderByRespaldoVersionIdAscPosicionAsc(
                        vs.stream().map(RespaldoVersion::getId).toList()).stream()
                .collect(Collectors.groupingBy(ReferenciaEvidencia::getRespaldoVersionId));
        Map<Long, String> resultados = resultados(refs.values().stream().flatMap(List::stream)
                .map(ReferenciaEvidencia::getResultadoItemId).filter(Objects::nonNull).toList());
        ZoneId zona = acceso.zonaHorariaHuerto(hito.getHuertoId());
        List<RespaldoEvaluadoVista> respaldosVista = vs.stream().map(v -> {
            HechoVersion hv = hechoVersion(v.getHechoCompletitudId(), zona);
            return new RespaldoEvaluadoVista(v.getRespaldoId(), v.getNumero(), v.getCondicionCalculada().name(),
                    hv.etapa(), hv.fecha(), hv.numero(), refs.getOrDefault(v.getId(), List.of()).stream()
                    .map(x -> new ReferenciaVista(x.getPosicion(), x.getFinalidad(), x.getActividadVersionId(),
                            x.getFotoId() != null, x.getResultadoItemId() == null ? null
                            : resultados.get(x.getResultadoItemId()))).toList());
        }).toList();
        String huerto = ambito.ubicacion(hito.getHuertoId()).map(UbicacionHuerto::nombre).orElse(null);
        return new ExpedienteVista(e.getId(), e.getNumero(), hito.getId(), hito.getHuertoId(), huerto, m.getNombre(),
                m.getPuntosHuerto(), c.getCodigo() + " · regla " + c.getReglaVersion(),
                cuentas.nombreDeCuenta(e.getEnviadoPor()), e.getEnviadoEn(), vigente,
                ultima == null ? "PENDIENTE" : ultima.getTipo().name(), ultima == null ? null : ultima.getMotivo(),
                ultima == null ? null : cuentas.nombreDeCuenta(ultima.getActorId()),
                ultima == null ? null : ultima.getDecididaEn(), respaldosVista);
    }

    private record HechoVersion(String etapa, String fecha, int numero) {
    }

    private HechoVersion hechoVersion(Long actividadVersionId, ZoneId zona) {
        Map<String, Object> f = jdbc.sql("""
                        SELECT a.tipo, v.fecha_hecho, v.numero FROM actividad_version v
                          JOIN actividad a ON a.id = v.actividad_id WHERE v.id = :id""")
                .param("id", actividadVersionId).query().singleRow();
        Instant fecha = f.get("fecha_hecho") instanceof java.sql.Timestamp t ? t.toInstant()
                : ((java.time.OffsetDateTime) f.get("fecha_hecho")).toInstant();
        return new HechoVersion((String) f.get("tipo"), LocalDate.ofInstant(fecha, zona).toString(),
                ((Number) f.get("numero")).intValue());
    }

    private Map<Long, String> resultados(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<Long, String> r = new HashMap<>();
        jdbc.sql("SELECT id, resultado FROM resultado_item WHERE id IN (:ids)").param("ids", ids)
                .query((rs, n) -> r.put(rs.getLong("id"), rs.getString("resultado"))).list();
        return r;
    }

    // ================================================================ ajustes

    /** Compara los totales del huerto antes y después y explica cada variación por hito y ámbito (RV2-17.6). */
    private Instantanea ajustar(Campana c, Long huertoId, Instantanea antes, Operacion op) {
        Instantanea despues = carga.deHuerto(c.getId(), huertoId);
        int privAntes = antes.privado(huertoId);
        int privDespues = despues.privado(huertoId);
        int pubAntes = antes.publico(huertoId);
        int pubDespues = despues.publico(huertoId);
        Instant ahora = reloj.instant();
        for (Long hitoId : new java.util.TreeSet<>(despues.hitos().keySet())) {
            Instantanea.EstadoHito d = despues.estado(hitoId);
            Instantanea.EstadoHito a = antes.hitos().containsKey(hitoId) ? antes.estado(hitoId) : null;
            int pa = a == null ? 0 : a.puntosPrivados();
            int ua = a == null ? 0 : a.puntosPublicos();
            if (pa != d.puntosPrivados() && privAntes != privDespues) {
                ajustes.save(new AjustePuntaje(hitoId, null, AmbitoPuntaje.PRIVADO_HUERTO, privAntes, privDespues,
                        op.respaldoVersionId(), op.decisionId(), op.causa(), op.motivoPrivado(), op.actorId(), op.id(),
                        ahora));
            }
            if (ua != d.puntosPublicos() && pubAntes != pubDespues) {
                ajustes.save(new AjustePuntaje(hitoId, null, AmbitoPuntaje.PUBLICO, pubAntes, pubDespues,
                        op.respaldoVersionId(), op.decisionId(), op.causa(), op.motivoPrivado(), op.actorId(), op.id(),
                        ahora));
            }
        }
        ajustes.flush();
        return despues;
    }

    // ================================================================ tablero del huerto

    /** HU-034 CA-03 y HU-087: tablero privado con estado, puntos, siguiente paso e historial completo de ajustes. */
    @Transactional(readOnly = true)
    public TableroVista tablero(Long huertoId) {
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_47);
        Campana c = campanasVistas.vigente();
        Instantanea snap = carga.deHuerto(c.getId(), huertoId);
        ZoneId zona = acceso.zonaHorariaHuerto(huertoId);
        LocalDate hoy = LocalDate.ofInstant(reloj.instant(), zona);
        LocalDate desde = LocalDate.ofInstant(c.getInicio(), zona);
        LocalDate hasta = hoy.isBefore(desde) ? desde : hoy;
        if (hasta.isAfter(desde.plusDays(366))) {
            hasta = desde.plusDays(366);
        }
        List<HechoVista> hechos = actividades.calendarioHechos(huertoId, desde, hasta);
        Map<Long, HitoHuerto> hitoPorMision = snap.hitos().values().stream()
                .collect(Collectors.toMap(HitoHuerto::getMisionCampanaId, Function.identity()));
        List<Contribucion> cs = snap.hitos().isEmpty() ? List.of()
                : contribuciones.findByHitoIdIn(snap.hitos().keySet());
        Map<Long, DecisionContribucion> ultimas = progreso.ultimas(cs.stream().map(Contribucion::getId).toList());
        Map<Long, ProgresoMision> progresosPorId = progresos.findAllById(cs.stream()
                .map(Contribucion::getProgresoMisionId).toList()).stream()
                .collect(Collectors.toMap(ProgresoMision::getId, Function.identity()));
        Map<Long, String> integrantes = nombresIntegrantes(cs.stream().map(Contribucion::getIntegranteId).toList());

        List<MisionTablero> filas = new ArrayList<>();
        for (MisionCampana m : campanasVistas.misiones(c)) {
            Criterios cr = progreso.criterios(m);
            HitoHuerto hito = hitoPorMision.get(m.getId());
            Instantanea.EstadoHito estado = hito == null ? null : snap.estado(hito.getId());
            Set<Long> usados = new HashSet<>();
            List<RespaldoVista> rs = new ArrayList<>();
            if (estado != null) {
                for (Instantanea.EstadoRespaldo er : estado.respaldos()) {
                    RespaldoVersion v = er.vigente();
                    HechoVersion hv = hechoVersion(v.getHechoCompletitudId(), zona);
                    Long actividadId = actividadDeVersion(v.getHechoCompletitudId());
                    usados.add(actividadId);
                    rs.add(new RespaldoVista(er.respaldo().getId(), v.getNumero(), v.getCondicionCalculada().name(),
                            v.getDetalleCondicion(), er.confirmacion() != null, er.verificacion().name(),
                            er.decision() == null ? null : er.decision().getMotivo(), actividadId, hv.etapa(),
                            hv.fecha(), hv.numero(), er.confirmacion() == null
                            && v.getCondicionCalculada() == CondicionRespaldo.COMPLETA));
                }
            }
            List<HechoCandidato> candidatos = hechos.stream().filter(x -> x.etapa().name().equals(cr.etapa()))
                    .map(x -> new HechoCandidato(x.actividadId(), x.fecha(), detalleHecho(x),
                            usados.contains(x.actividadId()))).toList();
            List<ContribucionVista> contribs = hito == null ? List.of() : cs.stream()
                    .filter(x -> x.getHitoId().equals(hito.getId()))
                    .map(x -> {
                        DecisionContribucion d = ultimas.get(x.getId());
                        ProgresoMision p = progresosPorId.get(x.getProgresoMisionId());
                        return new ContribucionVista(x.getId(), integrantes.get(x.getIntegranteId()),
                                d == null ? "PENDIENTE" : d.getEstadoResultante().name(), x.getSolicitadaEn(),
                                p.getActividadEducativaCompletadaEn() != null, d == null ? null : d.getMotivo(),
                                progreso.talentosDe(p.getUsuarioId(), c.getId()).stream().anyMatch(t -> t.vigente()
                                        && t.getCodigoTalento().equals(cr.talento().codigo())));
                    }).toList();
            Situacion s = estado == null ? Situacion.SIN_RESPALDO : estado.situacion();
            filas.add(new MisionTablero(campanasVistas.vista(m), hito == null ? null : hito.getId(), s.name(),
                    s.etiqueta(), estado == null ? 0 : estado.puntosPrivados(),
                    estado == null ? 0 : estado.puntosPublicos(), mensaje(s, estado), siguientePaso(s, candidatos),
                    rs, candidatos, contribs));
        }
        return new TableroVista(huertoId, campanasVistas.vista(c), snap.privado(huertoId), snap.publico(huertoId),
                visibilidad.esPublico(huertoId), filas, historial(snap, null));
    }

    private static String detalleHecho(HechoVista x) {
        if (x.planta() != null) {
            return x.planta() + (x.zona() != null ? " · " + x.zona() : "");
        }
        return x.zona() == null ? x.etapaEtiqueta() : x.zona();
    }

    private static String mensaje(Situacion s, Instantanea.EstadoHito e) {
        return switch (s) {
            case REPORTADO -> Mensaje.MSG_39.texto();
            case OBSERVADO -> Mensaje.MSG_33.texto(e.decisionMsp().getMotivo());
            case REVOCADO -> "El MSP revocó la verificación: " + e.decisionMsp().getMotivo()
                    + ". Los puntos siguen reportados en el tablero.";
            default -> null;
        };
    }

    private static String siguientePaso(Situacion s, List<HechoCandidato> candidatos) {
        return switch (s) {
            case SIN_RESPALDO -> candidatos.isEmpty()
                    ? "Registra en la bitácora el hecho que completa la misión."
                    : "Elige el hecho que completa la misión para formar su respaldo.";
            case PENDIENTE_REVISION -> "Revisa el checklist del hecho y confirma el respaldo cuando esté completo.";
            case INCUMPLIDO -> "Registra o corrige un hecho que cumpla la regla de la misión.";
            case REPORTADO -> "Espera la verificación del MSP.";
            case VERIFICADO -> "Misión acreditada: sus puntos cuentan en el ranking.";
            case OBSERVADO, REVOCADO -> "Corrige la evidencia según el motivo del MSP y vuelve a confirmar.";
        };
    }

    /** Historial de ajustes de los hitos, con motivo y actor (HU-087); con usuario, solo sus ajustes personales. */
    List<AjusteVista> historial(Instantanea snap, Long usuarioId) {
        if (snap.hitos().isEmpty()) {
            return List.of();
        }
        List<AjustePuntaje> lista = usuarioId == null
                ? ajustes.findByHitoIdInOrderByRegistradoEnDescIdDesc(snap.hitos().keySet())
                : ajustes.findByUsuarioIdAndHitoIdInOrderByRegistradoEnDescIdDesc(usuarioId, snap.hitos().keySet());
        Map<Long, Integer> numeros = snap.versionesPorRespaldo().values().stream().flatMap(List::stream)
                .collect(Collectors.toMap(RespaldoVersion::getId, RespaldoVersion::getNumero));
        return lista.stream().map(a -> new AjusteVista(a.getId(),
                snap.misiones().get(snap.hitos().get(a.getHitoId()).getMisionCampanaId()).getNombre(),
                a.getAmbito().name(), a.getUsuarioId() == null ? null : cuentas.nombreDeCuenta(a.getUsuarioId()),
                a.getPuntosAntes(), a.getPuntosDespues(), a.getPuntosDespues() - a.getPuntosAntes(),
                a.getCausaPublica(), a.getMotivoPrivado(), cuentas.nombreDeCuenta(a.getActorId()),
                a.getRegistradoEn(), a.getRespaldoVersionId() == null ? null : numeros.get(a.getRespaldoVersionId())))
                .toList();
    }

    private Map<Long, String> nombresIntegrantes(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<Long, String> r = new HashMap<>();
        jdbc.sql("SELECT id, nombre FROM integrante WHERE id IN (:ids)").param("ids", ids)
                .query((rs, n) -> r.put(rs.getLong("id"), rs.getString("nombre"))).list();
        return r;
    }

    // ================================================================ ranking público

    private record HuertoPublico(Long id, String nombre, Long comunidadId, String comunidad) {
    }

    /**
     * HU-036, HU-067 y HU-068: solo huertos publicados con puntos verificados; posición = 1 + puntajes superiores;
     * resúmenes públicos de ajustes sin motivos privados; ranking de comunidades por su mejor huerto.
     */
    @Transactional(readOnly = true)
    public RankingVista ranking(Long campanaId) {
        Campana c = campanasVistas.porId(campanaId);
        Instantanea snap = carga.deCampana(c.getId());
        List<HuertoPublico> publicos = jdbc.sql("""
                        SELECT h.id, h.nombre, c.id AS comunidad_id, c.nombre AS comunidad
                          FROM huerto_publico p JOIN huerto h ON h.id = p.huerto_id
                          JOIN comunidad c ON c.id = h.comunidad_id""")
                .query((rs, n) -> new HuertoPublico(rs.getLong("id"), rs.getString("nombre"),
                        rs.getLong("comunidad_id"), rs.getString("comunidad"))).list();
        Map<Long, List<AjustePuntaje>> ajustesPorHuerto = new HashMap<>();
        if (!snap.hitos().isEmpty()) {
            for (AjustePuntaje a : ajustes.findByHitoIdInOrderByRegistradoEnDescIdDesc(snap.hitos().keySet())) {
                if (a.getAmbito() == AmbitoPuntaje.PUBLICO) {
                    ajustesPorHuerto.computeIfAbsent(snap.hitos().get(a.getHitoId()).getHuertoId(),
                            k -> new ArrayList<>()).add(a);
                }
            }
        }
        record Puntaje(HuertoPublico huerto, int puntos) {
        }
        List<Puntaje> puntajes = publicos.stream().map(h -> new Puntaje(h, snap.publico(h.id())))
                .filter(p -> p.puntos() > 0)
                .sorted(Comparator.comparingInt(Puntaje::puntos).reversed()
                        .thenComparing(p -> p.huerto().nombre(), String.CASE_INSENSITIVE_ORDER))
                .toList();
        String regla = c.getCodigo() + " · regla " + c.getReglaVersion();
        List<FilaHuerto> filas = puntajes.stream().map(p -> new FilaHuerto(
                1 + (int) puntajes.stream().filter(x -> x.puntos() > p.puntos()).count(), p.huerto().id(),
                p.huerto().nombre(), p.huerto().comunidad(), p.puntos(),
                ajustesPorHuerto.getOrDefault(p.huerto().id(), List.of()).stream().map(a -> new AjustePublico(
                        snap.misiones().get(snap.hitos().get(a.getHitoId()).getMisionCampanaId()).getNombre(),
                        a.getCausaPublica(), a.getRegistradoEn(), regla, a.getPuntosAntes(), a.getPuntosDespues(),
                        a.getPuntosDespues() - a.getPuntosAntes())).toList())).toList();

        Map<Long, Puntaje> mejorPorComunidad = new LinkedHashMap<>();
        for (Puntaje p : puntajes) {
            mejorPorComunidad.putIfAbsent(p.huerto().comunidadId(), p);
        }
        List<Puntaje> mejores = new ArrayList<>(mejorPorComunidad.values());
        List<FilaComunidad> comunidades = mejores.stream().map(p -> new FilaComunidad(
                1 + (int) mejores.stream().filter(x -> x.puntos() > p.puntos()).count(), p.huerto().comunidadId(),
                p.huerto().comunidad(), p.puntos(), p.huerto().nombre())).toList();
        return new RankingVista(campanasVistas.vista(c), CRITERIO, CRITERIO_COMUNIDADES, filas, comunidades);
    }
}
