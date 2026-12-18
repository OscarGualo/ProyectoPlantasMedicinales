package ec.epn.huertos.juego;

import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.ConsultaAmbitoHuerto;
import ec.epn.huertos.acceso.ConsultaAmbitoHuerto.UbicacionHuerto;
import ec.epn.huertos.acceso.ConsultaPertenencia;
import ec.epn.huertos.acceso.LiderSesion;
import ec.epn.huertos.acceso.ServicioAsignaciones;
import ec.epn.huertos.actividades.ActividadDtos.HechoVista;
import ec.epn.huertos.actividades.ConsultaRespaldos;
import ec.epn.huertos.actividades.ConsultaRespaldos.RevisionHecho;
import ec.epn.huertos.actividades.HechoActualizado;
import ec.epn.huertos.actividades.HechoRespaldo;
import ec.epn.huertos.comun.BloqueoHuerto;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.comun.SolicitudInvalida;
import ec.epn.huertos.huertos.ServicioHuertos;
import ec.epn.huertos.huertos.ServicioVisibilidadPublica;
import ec.epn.huertos.institucional.DecisionHito;
import ec.epn.huertos.institucional.DecisionHitoRegistrada;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional;
import ec.epn.huertos.juego.JuegoDtos.AjustePublico;
import ec.epn.huertos.juego.JuegoDtos.AjusteVista;
import ec.epn.huertos.juego.JuegoDtos.ContribucionVista;
import ec.epn.huertos.juego.JuegoDtos.FilaComunidad;
import ec.epn.huertos.juego.JuegoDtos.FilaRanking;
import ec.epn.huertos.juego.JuegoDtos.HechoCandidato;
import ec.epn.huertos.juego.JuegoDtos.MisionTablero;
import ec.epn.huertos.juego.JuegoDtos.NuevoRespaldo;
import ec.epn.huertos.juego.JuegoDtos.RankingVista;
import ec.epn.huertos.juego.JuegoDtos.RespaldoVista;
import ec.epn.huertos.juego.JuegoDtos.ResultadoConfirmacion;
import ec.epn.huertos.juego.JuegoDtos.TableroVista;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Puntaje del huerto (RV2-17; diseño detallado, Figuras 24 y 31): respaldos del hito, confirmación del líder
 * (HU-035, HU-088), recálculo tras una corrección (HU-066) o una decisión del MSP (HU-052 a HU-054), tablero privado
 * (HU-034, HU-087) y ranking público de huertos y comunidades (HU-036, HU-067, HU-068). El puntaje se deriva en cada
 * lectura; cada variación queda explicada en ajuste_puntaje con su {@link CausaAjuste}.
 */
@Service
@RequiredArgsConstructor
public class ServicioPuntaje implements ConsultaPuntaje {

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
    private final ContribucionRepositorio contribuciones;
    private final ProgresoMisionRepositorio progresos;
    private final AjustePuntajeRepositorio ajustes;
    private final CargaInstantanea carga;
    private final Campanas campanasVistas;
    private final ServicioProgreso progreso;
    private final ConsultaRespaldos ciclo;
    private final ServicioRevisionInstitucional institucional;
    private final ServicioVisibilidadPublica visibilidad;
    private final ServicioHuertos huertos;
    private final AutorizacionAmbito acceso;
    private final ServicioAsignaciones cuentas;
    private final ConsultaAmbitoHuerto ambito;
    private final ConsultaPertenencia pertenencias;
    private final Clock reloj;
    private final BloqueoHuerto bloqueo;

    /** Datos de la operación que se guardan en cada ajuste que produce. */
    private record Operacion(UUID id, Long actorId, CausaAjuste causa, String motivoPrivado, Long respaldoVersionId,
                             Long decisionId) {
    }

    private record Recalculo(Instantanea despues, List<AjustePuntaje> ajustes) {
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
        bloqueo.ciclo(huertoId);
        if (s == null || s.misionId() == null) {
            throw ErrorNegocio.campoObligatorio("Misión", "misionId");
        }
        if (s.actividadId() == null) {
            throw ErrorNegocio.campoObligatorio("Hecho que completa el hito", "actividadId");
        }
        MisionCampana m = misiones.findById(s.misionId()).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_14));
        Campana c = campanas.findById(m.getCampanaId()).orElseThrow();
        HechoRespaldo h = ciclo.hechoParaRespaldo(s.actividadId())
                .filter(x -> x.huertoId().equals(huertoId)).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        Criterios cr = campanasVistas.criterios(m);
        if (!cr.etapa().equals(h.etapa())) {
            throw new SolicitudInvalida("La misión se completa con un hecho de la etapa " + cr.etapa());
        }
        HitoHuerto hito = hitos.findByHuertoIdAndMisionCampanaId(huertoId, m.getId())
                .orElseGet(() -> hitos.saveAndFlush(new HitoHuerto(huertoId, m.getId(), reloj.instant())));
        hito = hitos.bloquear(hito.getId()).orElseThrow();
        Map<Long, RevisionHecho> usados = ciclo.revisiones(versiones.findByHitoIdInOrderByRespaldoIdAscNumeroAsc(
                List.of(hito.getId())).stream().map(RespaldoVersion::getHechoCompletitudId).toList());
        if (usados.values().stream().anyMatch(x -> x.actividadId().equals(s.actividadId()))) {
            return tablero(huertoId, c.getId());
        }
        Instantanea antes = carga.deHuerto(c.getId(), huertoId);
        Respaldo r = respaldos.saveAndFlush(new Respaldo(hito.getId(), lider.id(), reloj.instant()));
        RespaldoVersion v = crearVersion(r, 1, c, m, h);
        recalcular(c, huertoId, antes, new Operacion(UUID.randomUUID(), lider.id(), null,
                "Respaldo registrado con el hecho " + s.actividadId(), v.getId(), null));
        return tablero(huertoId, c.getId());
    }

    private RespaldoVersion crearVersion(Respaldo r, int numero, Campana c, MisionCampana m, HechoRespaldo h) {
        ReglaMision.Evaluacion e = ReglaMision.evaluar(c, m, campanasVistas.criterios(m), h,
                acceso.zonaHorariaHuerto(h.huertoId()));
        RespaldoVersion v = versiones.saveAndFlush(new RespaldoVersion(r, numero, h.versionId(), e.huella(),
                e.condicion(), reloj.instant()));
        int pos = 1;
        for (ReglaMision.Referencia x : e.referencias()) {
            referencias.save(new ReferenciaEvidencia(v.getId(), pos++, x.actividadVersionId(), x.fotoId(), x.clipId(),
                    x.resultadoItemId(), x.finalidad()));
        }
        referencias.flush();
        return v;
    }

    /**
     * HU-035 y HU-088 (Figura 31): el líder confirma la versión vigente completa del respaldo. El tablero suma la
     * recompensa como reportada (MSG-39) y la versión confirmada pasa a un expediente de M4 para el MSP. Con
     * controles pendientes o una condición incumplida, 422 MSG-38. Repetir la confirmación conserva una sola
     * recompensa (CA-02).
     */
    @Transactional
    public ResultadoConfirmacion confirmarRespaldo(Long hitoId, Long respaldoId) {
        HitoHuerto previo = hitos.findById(hitoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        acceso.exigirLiderazgoHuerto(previo.getHuertoId(), Mensaje.MSG_47);
        bloqueo.ciclo(previo.getHuertoId());
        HitoHuerto hito = hitos.bloquear(hitoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        LiderSesion lider = acceso.actor();
        Respaldo r = respaldos.findById(respaldoId).filter(x -> x.getHitoId().equals(hitoId))
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        RespaldoVersion v = versiones.findFirstByRespaldoIdOrderByNumeroDesc(r.getId()).orElseThrow();
        MisionCampana m = misiones.findById(hito.getMisionCampanaId()).orElseThrow();
        Campana c = campanas.findById(m.getCampanaId()).orElseThrow();
        if (confirmaciones.findByRespaldoVersionId(v.getId()).isPresent()) {
            return new ResultadoConfirmacion(false, Mensaje.MSG_39.texto(), tablero(hito.getHuertoId(),
                    c.getId()));
        }
        if (v.getCondicionCalculada() != CondicionRespaldo.COMPLETA) {
            throw ErrorNegocio.de(Mensaje.MSG_38);
        }
        Instantanea antes = carga.deHuerto(c.getId(), hito.getHuertoId());
        confirmaciones.saveAndFlush(new ConfirmacionRespaldo(v.getId(), lider.id(), reloj.instant()));
        institucional.recibirHito(hitoId, List.of(v.getId()), lider.id());
        recalcular(c, hito.getHuertoId(), antes, new Operacion(UUID.randomUUID(), lider.id(),
                CausaAjuste.RESPALDO_CONFIRMADO, "Respaldo confirmado por el líder (versión " + v.getNumero() + ")",
                v.getId(), null));
        return new ResultadoConfirmacion(true, Mensaje.MSG_39.texto(), tablero(hito.getHuertoId(),
                c.getId()));
    }

    // ================================================================ recálculo

    /**
     * RV2-17.4: una corrección o una revisión del checklist que cambia lo que usa la regla crea otra versión del
     * respaldo, sin confirmación: la verificación anterior queda histórica. Si la huella no cambia (por ejemplo, una
     * nota de seguimiento), el respaldo y su decisión siguen vigentes.
     */
    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void alActualizarHecho(HechoActualizado ev) {
        Set<Long> ids = new HashSet<>(versiones.respaldosQueUsan(ciclo.revisionesDe(ev.actividadId())));
        if (ev.cultivoId() != null) {
            ids.addAll(versiones.respaldosDelCiclo(ev.huertoId(), ev.cultivoId()));
        }
        actualizarRespaldos(respaldos.findAllById(ids), ev.actorId(), ev.motivo());
    }

    /** Reevalúa los respaldos persistidos con versiones anteriores de las reglas. */
    @Transactional
    public void revalidarHuerto(Long huertoId) {
        bloqueo.ciclo(huertoId);
        List<Long> ids = hitos.findByHuertoIdOrderByIdAsc(huertoId).stream().map(HitoHuerto::getId).toList();
        if (!ids.isEmpty()) {
            actualizarRespaldos(respaldos.findByHitoIdInOrderByIdAsc(ids), null,
                    "Revalidación automática de evidencias V2: comprobación de la regla corregida.");
        }
    }

    private void actualizarRespaldos(List<Respaldo> afectados, Long actor, String motivo) {
        Map<Long, List<Respaldo>> porHito = afectados.stream()
                .collect(Collectors.groupingBy(Respaldo::getHitoId, TreeMap::new, Collectors.toList()));
        for (Map.Entry<Long, List<Respaldo>> e : porHito.entrySet()) {
            HitoHuerto hito = hitos.bloquear(e.getKey()).orElseThrow();
            MisionCampana m = misiones.findById(hito.getMisionCampanaId()).orElseThrow();
            Campana c = campanas.findById(m.getCampanaId()).orElseThrow();
            Instantanea antes = carga.deHuerto(c.getId(), hito.getHuertoId());
            Long ultima = null;
            for (Respaldo r : e.getValue()) {
                RespaldoVersion v = versiones.findFirstByRespaldoIdOrderByNumeroDesc(r.getId()).orElseThrow();
                HechoRespaldo h = ciclo.hechoParaRespaldo(ciclo.revisiones(List.of(v.getHechoCompletitudId()))
                        .get(v.getHechoCompletitudId()).actividadId()).orElseThrow();
                ReglaMision.Evaluacion nueva = ReglaMision.evaluar(c, m, campanasVistas.criterios(m), h,
                        acceso.zonaHorariaHuerto(hito.getHuertoId()));
                if (!mismaEvaluacion(v, nueva)) {
                    ultima = crearVersion(r, v.getNumero() + 1, c, m, h).getId();
                }
            }
            if (ultima == null) {
                continue;
            }
            Operacion op = new Operacion(UUID.randomUUID(), actor, CausaAjuste.EVIDENCIA_CORREGIDA,
                    motivo, ultima, null);
            Recalculo x = recalcular(c, hito.getHuertoId(), antes, op);
            progreso.revisarContribuciones(x.despues(), List.of(hito.getId()), actor, motivo, op.id());
        }
    }

    /** Una versión válida de una regla anterior puede conservarse si conserva condición y referencias exactas. */
    private boolean mismaEvaluacion(RespaldoVersion v, ReglaMision.Evaluacion nueva) {
        if (nueva.huella().equals(v.getHuellaDeterminante())) {
            return true;
        }
        if (nueva.condicion() != v.getCondicionCalculada()) {
            return false;
        }
        List<ReglaMision.Referencia> guardadas = referencias
                .findByRespaldoVersionIdInOrderByRespaldoVersionIdAscPosicionAsc(List.of(v.getId())).stream()
                .map(x -> new ReglaMision.Referencia(x.getActividadVersionId(), x.getFotoId(), x.getClipId(),
                        x.getResultadoItemId(), x.getFinalidad())).toList();
        return guardadas.equals(nueva.referencias());
    }

    /**
     * Figura 31: M4 publica la decisión del MSP y el puntaje del hito se recalcula en la misma transacción. Con
     * MANDATORY, un publicador sin transacción falla en lugar de dejar la decisión sin sus ajustes (RC-I2-14).
     */
    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void alDecidirHito(DecisionHitoRegistrada ev) {
        recalcularHito(ev.hitoId(), CausaAjuste.deDecision(ev.resultado()));
    }

    /**
     * Recalcula el hito tras la última decisión del MSP sobre sus respaldos y registra los ajustes de los totales
     * privado y público del huerto con la causa dada. El «antes» es el mismo estado sin esa decisión.
     */
    @Transactional
    public List<AjustePuntaje> recalcular(Long hitoId, CausaAjuste causa) {
        return recalcularHito(hitoId, causa);
    }

    private List<AjustePuntaje> recalcularHito(Long hitoId, CausaAjuste causa) {
        HitoHuerto hito = hitos.bloquear(hitoId).orElseThrow();
        MisionCampana m = misiones.findById(hito.getMisionCampanaId()).orElseThrow();
        Campana c = campanas.findById(m.getCampanaId()).orElseThrow();
        Comparator<DecisionHito> cronologico = Comparator.comparing(DecisionHito::getDecididaEn)
                .thenComparing(DecisionHito::getId);
        record Alcance(DecisionHito decision, Long respaldoVersionId) {
        }
        Alcance ultima = institucional.verificacionesHito(List.of(hitoId)).stream()
                .flatMap(v -> v.decisiones().stream().map(d -> new Alcance(d, v.respaldoVersionId())))
                .max(Comparator.comparing(Alcance::decision, cronologico))
                .orElseThrow(() -> new IllegalStateException("El hito " + hitoId + " no tiene decisiones del MSP"));
        DecisionHito d = ultima.decision();
        Instantanea antes = carga.deHuerto(c.getId(), hito.getHuertoId(), d.getId());
        return recalcular(c, hito.getHuertoId(), antes, new Operacion(UUID.randomUUID(), d.getActorId(), causa,
                d.getMotivo(), ultima.respaldoVersionId(), d.getId())).ajustes();
    }

    /** Compara los totales del huerto antes y después y explica cada variación por hito y ámbito (RV2-17.6). */
    private Recalculo recalcular(Campana c, Long huertoId, Instantanea antes, Operacion op) {
        Instantanea despues = carga.deHuerto(c.getId(), huertoId);
        int privAntes = antes.privado(huertoId);
        int privDespues = despues.privado(huertoId);
        int pubAntes = antes.publico(huertoId);
        int pubDespues = despues.publico(huertoId);
        String causa = op.causa() == null ? null : op.causa().causaPublica();
        Instant ahora = reloj.instant();
        List<AjustePuntaje> nuevos = new ArrayList<>();
        for (Long hitoId : new TreeSet<>(despues.hitos().keySet())) {
            Instantanea.EstadoHito d = despues.estado(hitoId);
            Instantanea.EstadoHito a = antes.hitos().containsKey(hitoId) ? antes.estado(hitoId) : null;
            int pa = a == null ? 0 : a.puntosPrivados();
            int ua = a == null ? 0 : a.puntosPublicos();
            if (pa != d.puntosPrivados() && privAntes != privDespues) {
                nuevos.add(new AjustePuntaje(hitoId, null, AmbitoPuntaje.PRIVADO_HUERTO, privAntes, privDespues,
                        op.respaldoVersionId(), op.decisionId(), causa, op.motivoPrivado(), op.actorId(), op.id(),
                        ahora));
            }
            if (ua != d.puntosPublicos() && pubAntes != pubDespues) {
                nuevos.add(new AjustePuntaje(hitoId, null, AmbitoPuntaje.PUBLICO, pubAntes, pubDespues,
                        op.respaldoVersionId(), op.decisionId(), causa, op.motivoPrivado(), op.actorId(), op.id(),
                        ahora));
            }
        }
        List<AjustePuntaje> guardados = ajustes.saveAllAndFlush(nuevos);
        return new Recalculo(despues, guardados);
    }

    // ================================================================ tablero del huerto

    /**
     * HU-034 CA-03 y HU-087: tablero privado de la campaña (la vigente si no se indica) con estado, puntos, siguiente
     * paso e historial completo de ajustes.
     */
    @Transactional(readOnly = true)
    public TableroVista tableroPrivado(Long huertoId, Long campanaId) {
        return tablero(huertoId, campanaId);
    }

    /** Datos de la campaña que comparten las filas del tablero privado. */
    private record DatosTablero(Campana campana, Long huertoId, ZoneId zona, Instantanea snap,
                                Map<Long, HitoHuerto> hitoPorMision, List<HechoVista> hechos,
                                List<Contribucion> contribuciones, Map<Long, DecisionContribucion> ultimas,
                                Map<Long, ProgresoMision> progresos, Map<Long, String> integrantes,
                                Map<Long, RevisionHecho> revisiones) {
    }

    private TableroVista tablero(Long huertoId, Long campanaId) {
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_47);
        Campana c = campanasVistas.porId(campanaId);
        DatosTablero datos = datosTablero(c, huertoId);
        List<MisionTablero> filas = new ArrayList<>();
        for (MisionCampana m : campanasVistas.misiones(c)) {
            filas.add(filaMision(datos, m));
        }
        Instantanea snap = datos.snap();
        return new TableroVista(huertoId, campanasVistas.vista(c), snap.privado(huertoId), snap.publico(huertoId),
                visibilidad.esPublico(huertoId), filas, historial(snap, null));
    }

    private DatosTablero datosTablero(Campana c, Long huertoId) {
        Instantanea snap = carga.deHuerto(c.getId(), huertoId);
        ZoneId zona = acceso.zonaHorariaHuerto(huertoId);
        LocalDate hoy = LocalDate.ofInstant(reloj.instant(), zona);
        LocalDate desde = LocalDate.ofInstant(c.getInicio(), zona);
        LocalDate hasta = hoy.isBefore(desde) ? desde : hoy;
        if (hasta.isAfter(desde.plusDays(366))) {
            hasta = desde.plusDays(366);
        }
        List<HechoVista> hechos = ciclo.calendarioHechos(huertoId, desde, hasta);
        Map<Long, HitoHuerto> hitoPorMision = snap.hitos().values().stream()
                .collect(Collectors.toMap(HitoHuerto::getMisionCampanaId, Function.identity()));
        List<Contribucion> cs = snap.hitos().isEmpty() ? List.of()
                : contribuciones.findByHitoIdIn(snap.hitos().keySet());
        Map<Long, DecisionContribucion> ultimas = progreso.ultimas(cs.stream().map(Contribucion::getId).toList());
        Map<Long, ProgresoMision> progresosPorId = progresos.findAllById(cs.stream()
                .map(Contribucion::getProgresoMisionId).toList()).stream()
                .collect(Collectors.toMap(ProgresoMision::getId, Function.identity()));
        Map<Long, String> integrantes = pertenencias.nombresIntegrantes(cs.stream()
                .map(Contribucion::getIntegranteId).collect(Collectors.toSet()));
        Map<Long, RevisionHecho> revisiones = ciclo.revisiones(snap.versionesPorRespaldo().values().stream()
                .flatMap(List::stream).map(RespaldoVersion::getHechoCompletitudId).collect(Collectors.toSet()));
        return new DatosTablero(c, huertoId, zona, snap, hitoPorMision, hechos, cs, ultimas, progresosPorId,
                integrantes, revisiones);
    }

    private MisionTablero filaMision(DatosTablero datos, MisionCampana m) {
        Criterios cr = campanasVistas.criterios(m);
        HitoHuerto hito = datos.hitoPorMision().get(m.getId());
        Instantanea.EstadoHito estado = hito == null ? null : datos.snap().estado(hito.getId());
        Set<Long> usados = new HashSet<>();
        List<RespaldoVista> rs = estado == null ? List.of() : respaldosVista(datos, m, cr, estado, usados);
        List<HechoCandidato> candidatos = datos.hechos().stream().filter(x -> x.etapa().name().equals(cr.etapa()))
                .map(x -> new HechoCandidato(x.actividadId(), x.fecha(), detalleHecho(x),
                        usados.contains(x.actividadId()))).toList();
        List<ContribucionVista> contribs = hito == null ? List.of() : contribucionesVista(datos, hito, cr);
        Situacion s = estado == null ? Situacion.SIN_RESPALDO : estado.situacion();
        int puntosPrivados = estado == null ? 0 : estado.puntosPrivados();
        int puntosPublicos = estado == null ? 0 : estado.puntosPublicos();
        return new MisionTablero(campanasVistas.vista(m), hito == null ? null : hito.getId(), s.name(),
                s.etiqueta(), puntosPrivados, puntosPublicos, mensaje(s, estado), siguientePaso(s, candidatos),
                rs, candidatos, contribs);
    }

    /** Respaldos vigentes del hito; anota en {@code usados} los hechos que ya forman un respaldo. */
    private List<RespaldoVista> respaldosVista(DatosTablero datos, MisionCampana m, Criterios cr,
                                               Instantanea.EstadoHito estado, Set<Long> usados) {
        List<RespaldoVista> rs = new ArrayList<>();
        for (Instantanea.EstadoRespaldo er : estado.respaldos()) {
            RespaldoVersion v = er.vigente();
            RevisionHecho hv = datos.revisiones().get(v.getHechoCompletitudId());
            usados.add(hv.actividadId());
            String motivoDecision = er.decision() == null ? null : er.decision().getMotivo();
            boolean confirmable = er.confirmacion() == null
                    && v.getCondicionCalculada() == CondicionRespaldo.COMPLETA;
            rs.add(new RespaldoVista(er.respaldo().getId(), v.getNumero(), v.getCondicionCalculada().name(),
                    detalle(datos.campana(), m, cr, v, hv, datos.huertoId()), er.confirmacion() != null,
                    er.verificacion().name(), motivoDecision, hv.actividadId(), hv.etapa(),
                    LocalDate.ofInstant(hv.fechaHecho(), datos.zona()).toString(), hv.numero(), confirmable));
        }
        return rs;
    }

    private List<ContribucionVista> contribucionesVista(DatosTablero datos, HitoHuerto hito, Criterios cr) {
        return datos.contribuciones().stream()
                .filter(x -> x.getHitoId().equals(hito.getId()))
                .map(x -> contribucionVista(datos, x, cr))
                .toList();
    }

    private ContribucionVista contribucionVista(DatosTablero datos, Contribucion x, Criterios cr) {
        DecisionContribucion d = datos.ultimas().get(x.getId());
        ProgresoMision p = datos.progresos().get(x.getProgresoMisionId());
        String motivo = d == null ? null : d.getMotivo();
        boolean conTalento = progreso.talentosDe(p.getUsuarioId(), datos.campana().getId()).stream()
                .anyMatch(t -> t.vigente() && t.getCodigoTalento().equals(cr.talento().codigo()));
        return new ContribucionVista(x.getId(), datos.integrantes().get(x.getIntegranteId()),
                EstadoContribucion.de(d).name(), x.getSolicitadaEn(),
                p.getActividadEducativaCompletadaEn() != null, motivo, conTalento);
    }

    /**
     * Explicación de una versión pendiente o incumplida: se deriva aplicando la regla al hecho, mientras la versión
     * siga siendo la evaluación vigente de ese hecho (misma huella).
     */
    private String detalle(Campana c, MisionCampana m, Criterios cr, RespaldoVersion v, RevisionHecho hv,
                           Long huertoId) {
        if (v.getCondicionCalculada() == CondicionRespaldo.COMPLETA) {
            return null;
        }
        return ciclo.hechoParaRespaldo(hv.actividadId())
                .map(h -> ReglaMision.evaluar(c, m, cr, h, acceso.zonaHorariaHuerto(huertoId)))
                .filter(e -> mismaEvaluacion(v, e))
                .map(ReglaMision.Evaluacion::detalle).orElse(null);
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
                a.getCausaPublica(), a.getMotivoPrivado(), a.getActorId() == null ? "Sistema" : cuentas.nombreDeCuenta(a.getActorId()),
                a.getRegistradoEn(), a.getRespaldoVersionId() == null ? null : numeros.get(a.getRespaldoVersionId())))
                .toList();
    }

    // ================================================================ ranking público

    private record HuertoPublico(Long id, String nombre, Long comunidadId, String comunidad) {
    }

    private record Puntaje(HuertoPublico huerto, int puntos) {
    }

    @Override
    @Transactional(readOnly = true)
    public List<FilaRanking> rankingPublico(Long campanaId) {
        return rankingDe(campanaId).huertos();
    }

    /**
     * HU-036, HU-067 y HU-068: solo huertos publicados con puntos verificados; posición = 1 + puntajes superiores;
     * resúmenes públicos de ajustes sin motivos privados; ranking de comunidades por su mejor huerto.
     */
    @Transactional(readOnly = true)
    public RankingVista ranking(Long campanaId) {
        return rankingDe(campanaId);
    }

    private RankingVista rankingDe(Long campanaId) {
        Campana c = campanasVistas.porId(campanaId);
        Instantanea snap = carga.deCampana(c.getId());
        Map<Long, String> comunidades = new HashMap<>();
        List<HuertoPublico> publicos = visibilidad.huertosPublicos().stream()
                .map(ambito::ubicacion).flatMap(java.util.Optional::stream)
                .map((UbicacionHuerto u) -> new HuertoPublico(u.huertoId(), u.nombre(), u.comunidadId(),
                        comunidades.computeIfAbsent(u.comunidadId(), huertos::nombreComunidad)))
                .toList();
        Map<Long, List<AjustePuntaje>> ajustesPorHuerto = new HashMap<>();
        if (!snap.hitos().isEmpty()) {
            for (AjustePuntaje a : ajustes.findByHitoIdInOrderByRegistradoEnDescIdDesc(snap.hitos().keySet())) {
                if (a.getAmbito() == AmbitoPuntaje.PUBLICO) {
                    ajustesPorHuerto.computeIfAbsent(snap.hitos().get(a.getHitoId()).getHuertoId(),
                            k -> new ArrayList<>()).add(a);
                }
            }
        }
        List<Puntaje> puntajes = publicos.stream().map(h -> new Puntaje(h, snap.publico(h.id())))
                .filter(p -> p.puntos() > 0)
                .sorted(Comparator.comparingInt(Puntaje::puntos).reversed()
                        .thenComparing(p -> p.huerto().nombre(), String.CASE_INSENSITIVE_ORDER))
                .toList();
        String regla = Campanas.regla(c);
        List<FilaRanking> filas = puntajes.stream().map(p -> new FilaRanking(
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
        List<FilaComunidad> filasComunidad = mejores.stream().map(p -> new FilaComunidad(
                1 + (int) mejores.stream().filter(x -> x.puntos() > p.puntos()).count(), p.huerto().comunidadId(),
                p.huerto().comunidad(), p.puntos(), p.huerto().nombre())).toList();
        return new RankingVista(campanasVistas.vista(c), CRITERIO, CRITERIO_COMUNIDADES, filas, filasComunidad);
    }
}
