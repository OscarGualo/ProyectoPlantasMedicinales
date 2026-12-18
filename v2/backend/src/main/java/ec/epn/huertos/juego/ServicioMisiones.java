package ec.epn.huertos.juego;

import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.ConsultaAmbitoHuerto;
import ec.epn.huertos.acceso.ConsultaAmbitoHuerto.UbicacionHuerto;
import ec.epn.huertos.acceso.ConsultaPertenencia;
import ec.epn.huertos.acceso.LiderSesion;
import ec.epn.huertos.acceso.ServicioAsignaciones;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.comun.SolicitudInvalida;
import ec.epn.huertos.juego.JuegoDtos.CampanaPublica;
import ec.epn.huertos.juego.JuegoDtos.HuertoOpcion;
import ec.epn.huertos.juego.JuegoDtos.MisionProgreso;
import ec.epn.huertos.juego.JuegoDtos.ProgresoVista;
import ec.epn.huertos.juego.JuegoDtos.RecompensaVista;
import ec.epn.huertos.juego.JuegoDtos.Respuesta;
import ec.epn.huertos.juego.JuegoDtos.Retroalimentacion;
import ec.epn.huertos.juego.JuegoDtos.TalentoVista;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Misiones de la persona participante (HU-034, HU-037, HU-064, HU-065): consulta de la campaña, inicio, pregunta
 * educativa con retroalimentación, solicitud de atribución y su progreso con nivel, recompensas y talentos. Solo
 * muestra el progreso propio.
 */
@Service
@RequiredArgsConstructor
public class ServicioMisiones {

    private final MisionCampanaRepositorio misiones;
    private final HitoHuertoRepositorio hitos;
    private final ProgresoMisionRepositorio progresos;
    private final ContribucionRepositorio contribuciones;
    private final DecisionContribucionRepositorio decisiones;
    private final Campanas campanas;
    private final CargaInstantanea carga;
    private final ServicioProgreso progreso;
    private final ServicioPuntaje puntaje;
    private final AutorizacionAmbito acceso;
    private final ConsultaPertenencia pertenencias;
    private final ConsultaAmbitoHuerto ambito;
    private final ServicioAsignaciones cuentas;
    private final Clock reloj;

    /** Campaña vigente con sus misiones, sin las respuestas de las preguntas (consulta pública). */
    @Transactional(readOnly = true)
    public CampanaPublica campanaVigente() {
        Campana c = campanas.vigente();
        return new CampanaPublica(campanas.vista(c), campanas.misiones(c).stream().map(campanas::vista).toList());
    }

    private List<HuertoOpcion> huertosDe(Long usuarioId) {
        List<Long> comunidades = pertenencias.comunidadesDe(usuarioId, reloj.instant()).stream()
                .map(ConsultaPertenencia.ComunidadVinculada::id).toList();
        return comunidades.isEmpty() ? List.of() : ambito.huertosDe(List.of(), comunidades).stream()
                .map(h -> new HuertoOpcion(h.id(), h.nombre())).toList();
    }

    /** Pertenencia vigente a la comunidad del huerto (MSG-47 si falta). */
    private LiderSesion exigirParticipante(Long huertoId) {
        if (huertoId == null) {
            throw ErrorNegocio.campoObligatorio("Huerto", "huertoId");
        }
        UbicacionHuerto u = ambito.ubicacion(huertoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        return acceso.exigirPertenencia(u.comunidadId());
    }

    private MisionCampana misionVigente(Long misionId) {
        MisionCampana m = misiones.findById(misionId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_14));
        Campana c = campanas.vigente();
        if (!m.getCampanaId().equals(c.getId()) || !c.incluye(reloj.instant())) {
            throw new SolicitudInvalida("La campaña de la misión no está vigente.");
        }
        return m;
    }

    private ProgresoMision iniciado(Long usuarioId, MisionCampana m, Long huertoId) {
        return progresos.findByUsuarioIdAndMisionCampanaIdAndHuertoId(usuarioId, m.getId(), huertoId)
                .orElseGet(() -> progresos.saveAndFlush(new ProgresoMision(usuarioId, m.getId(), huertoId,
                        reloj.instant())));
    }

    /** HU-034 CA-02: registra el inicio para el huerto y la campaña; repetirlo no crea otro. */
    @Transactional
    public ProgresoVista iniciar(Long misionId, Long huertoId) {
        LiderSesion yo = exigirParticipante(huertoId);
        iniciado(yo.id(), misionVigente(misionId), huertoId);
        return progresoDe(huertoId);
    }

    /**
     * HU-064: con la opción correcta se completa la actividad educativa; con otra, se explica el criterio correcto y
     * se puede responder otra vez. Las opciones se identifican por su texto (§4.13).
     */
    @Transactional
    public Retroalimentacion responder(Long misionId, Respuesta r) {
        Long huertoId = r == null ? null : r.huertoId();
        LiderSesion yo = exigirParticipante(huertoId);
        MisionCampana m = misionVigente(misionId);
        Criterios.Pregunta pregunta = campanas.criterios(m).pregunta();
        List<String> elegidas = r.opcionesElegidas() == null ? List.of() : r.opcionesElegidas();
        if (elegidas.isEmpty() || !pregunta.opciones().containsAll(elegidas)) {
            throw ErrorNegocio.campoObligatorio("Respuesta", "opcionesElegidas");
        }
        ProgresoMision p = iniciado(yo.id(), m, huertoId);
        boolean correcta = elegidas.size() == 1 && elegidas.getFirst().equals(pregunta.opciones()
                .get(pregunta.correcta()));
        if (correcta && p.getActividadEducativaCompletadaEn() == null) {
            p.completarActividadEducativa(reloj.instant());
            progresos.saveAndFlush(p);
        }
        return new Retroalimentacion(correcta, pregunta.explicacion() + " Fuente: " + pregunta.referencia() + ".",
                m.getLeccionVersionId());
    }

    /**
     * HU-065: con la actividad educativa completada, la persona pide al líder que confirme su aporte al hito de su
     * huerto. Queda pendiente y no suma puntos personales. Mientras una solicitud siga pendiente o confirmada no se
     * crea otra; tras un rechazo o un retiro se puede pedir de nuevo (el hito se bloquea para decidirlo).
     */
    @Transactional
    public ProgresoVista contribuir(Long hitoId) {
        HitoHuerto hito = hitos.bloquear(hitoId).orElseThrow(() -> {
            acceso.actor();
            return ErrorNegocio.de(Mensaje.MSG_47);
        });
        LiderSesion yo = exigirParticipante(hito.getHuertoId());
        MisionCampana m = misionVigente(hito.getMisionCampanaId());
        ProgresoMision p = progresos.findByUsuarioIdAndMisionCampanaIdAndHuertoId(yo.id(), m.getId(),
                        hito.getHuertoId())
                .filter(x -> x.getActividadEducativaCompletadaEn() != null)
                .orElseThrow(() -> new SolicitudInvalida("Completa primero la actividad educativa de la misión."));
        Long comunidad = ambito.ubicacion(hito.getHuertoId()).map(UbicacionHuerto::comunidadId).orElseThrow();
        Long integrante = pertenencias.integranteVigente(yo.id(), comunidad, reloj.instant())
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        List<Contribucion> previas = contribuciones.findByProgresoMisionIdAndHitoIdOrderByIdAsc(p.getId(), hitoId);
        Map<Long, DecisionContribucion> ultimas = progreso.ultimas(previas.stream().map(Contribucion::getId)
                .toList());
        boolean abierta = previas.stream().map(x -> EstadoContribucion.de(ultimas.get(x.getId())))
                .anyMatch(e -> e == EstadoContribucion.PENDIENTE || e == EstadoContribucion.CONFIRMADA);
        if (!abierta) {
            contribuciones.saveAndFlush(new Contribucion(p.getId(), hitoId, integrante, reloj.instant()));
        }
        return progresoDe(hito.getHuertoId());
    }

    /** HU-037: progreso propio en el huerto elegido (o el primero de sus comunidades). */
    @Transactional(readOnly = true)
    public ProgresoVista progreso(Long huertoId) {
        return progresoDe(huertoId);
    }

    private ProgresoVista progresoDe(Long huertoId) {
        LiderSesion yo = acceso.actor();
        List<HuertoOpcion> huertos = huertosDe(yo.id());
        Campana c = campanas.vigente();
        Long elegido = huertoElegido(huertoId, huertos);
        List<MisionCampana> ms = campanas.misiones(c);
        Map<Long, DecisionContribucion> acreditadas = progreso.acreditadas(yo.id(), c.getId());
        List<TalentoReconocimiento> talentos = progreso.talentosDe(yo.id(), c.getId());
        Nivel nivel = Nivel.de(acreditadas.size(), talentos.stream().anyMatch(TalentoReconocimiento::vigente));

        Map<Long, ProgresoMision> propios = progresos.findByUsuarioIdAndMisionCampanaIdIn(yo.id(),
                        ms.stream().map(MisionCampana::getId).toList()).stream()
                .filter(p -> p.getHuertoId().equals(elegido))
                .collect(Collectors.toMap(ProgresoMision::getMisionCampanaId, Function.identity()));
        List<Contribucion> cs = propios.isEmpty() ? List.of()
                : contribuciones.findByProgresoMisionIdIn(propios.values().stream().map(ProgresoMision::getId).toList());
        Map<Long, List<DecisionContribucion>> historialDecisiones = cs.isEmpty() ? Map.of()
                : decisiones.findByContribucionIdInOrderByDecididaEnAscIdAsc(cs.stream().map(Contribucion::getId)
                .toList()).stream().collect(Collectors.groupingBy(DecisionContribucion::getContribucionId));

        List<MisionProgreso> filas = new ArrayList<>();
        List<RecompensaVista> recompensas = new ArrayList<>();
        for (MisionCampana m : ms) {
            ProgresoMision p = propios.get(m.getId());
            Optional<HitoHuerto> hito = elegido == null ? Optional.empty()
                    : hitos.findByHuertoIdAndMisionCampanaId(elegido, m.getId());
            List<DecisionContribucion> ds = ultimaContribucion(p, hito.orElse(null), cs)
                    .map(x -> historialDecisiones.getOrDefault(x.getId(), List.of())).orElse(null);
            filas.add(fila(m, p, hito.orElse(null), ds, acreditadas.containsKey(m.getId())));
            recompensas.addAll(recompensas(m, ds == null ? List.of() : ds));
        }
        List<TalentoVista> talentosVista = talentosVista(ms, talentos);
        Instantanea snap = carga.deCampana(c.getId());
        return new ProgresoVista(huertos, elegido, campanas.vista(c), nivel.name(), nivel.etiqueta(), nivel.criterio(),
                progreso.puntosPersonales(yo.id(), c.getId()), acreditadas.size(), filas, recompensas, talentosVista,
                puntaje.historial(snap, yo.id()));
    }

    /** Huerto pedido o, sin indicarlo, el primero de sus comunidades; uno ajeno es MSG-47. */
    private static Long huertoElegido(Long huertoId, List<HuertoOpcion> huertos) {
        if (huertoId == null) {
            return huertos.isEmpty() ? null : huertos.getFirst().id();
        }
        if (huertos.stream().noneMatch(h -> h.id().equals(huertoId))) {
            throw ErrorNegocio.de(Mensaje.MSG_47);
        }
        return huertoId;
    }

    /** Contribución más reciente del progreso al hito del huerto, si ambos existen. */
    private static Optional<Contribucion> ultimaContribucion(ProgresoMision p, HitoHuerto hito,
                                                             List<Contribucion> cs) {
        if (p == null || hito == null) {
            return Optional.empty();
        }
        Long hitoId = hito.getId();
        return cs.stream().filter(x -> x.getProgresoMisionId().equals(p.getId()) && x.getHitoId().equals(hitoId))
                .max(Comparator.comparing(Contribucion::getId));
    }

    /** Fila de la misión; {@code decisiones} es null si no hay contribución. */
    private MisionProgreso fila(MisionCampana m, ProgresoMision p, HitoHuerto hito,
                                List<DecisionContribucion> decisiones, boolean acreditada) {
        DecisionContribucion ultima = decisiones == null || decisiones.isEmpty() ? null : decisiones.getLast();
        String estado = decisiones == null ? null : EstadoContribucion.de(ultima).name();
        boolean completada = p != null && p.getActividadEducativaCompletadaEn() != null;
        return new MisionProgreso(campanas.vista(m), p != null, p == null ? null : p.getIniciadaEn(),
                completada, hito == null ? null : hito.getId(), estado,
                ultima == null ? null : ultima.getMotivo(), acreditada,
                siguientePaso(p, completada, hito != null, estado, m));
    }

    /** Recompensas personales: cada confirmación, vigente hasta que una decisión posterior la cambie. */
    private List<RecompensaVista> recompensas(MisionCampana m, List<DecisionContribucion> ds) {
        List<RecompensaVista> lista = new ArrayList<>();
        for (DecisionContribucion d : ds) {
            if (d.getEstadoResultante() != EstadoContribucion.CONFIRMADA) {
                continue;
            }
            DecisionContribucion despues = ds.stream().filter(x -> x.getDecididaEn().isAfter(d.getDecididaEn())
                            || (x.getDecididaEn().equals(d.getDecididaEn()) && x.getId() > d.getId()))
                    .findFirst().orElse(null);
            lista.add(new RecompensaVista(m.getNombre(), m.getPuntosPersonales(),
                    "Contribución confirmada por " + cuentas.nombreDeCuenta(d.getActorId())
                            + " con la actividad educativa completada.", despues == null, d.getDecididaEn(),
                    despues == null ? null : despues.getMotivo()));
        }
        return lista;
    }

    private List<TalentoVista> talentosVista(List<MisionCampana> ms, List<TalentoReconocimiento> talentos) {
        Map<String, MisionCampana> porTalento = ms.stream()
                .collect(Collectors.toMap(m -> campanas.criterios(m).talento().codigo(), Function.identity()));
        return talentos.stream().map(t -> {
            MisionCampana m = porTalento.get(t.getCodigoTalento());
            String nombre = m == null ? t.getCodigoTalento() : campanas.criterios(m).talento().nombre();
            return new TalentoVista(t.getCodigoTalento(), nombre, m == null ? null : m.getNombre(),
                    "Contribución acreditada a la misión, con evidencia revisada por el líder.", t.vigente(),
                    t.getReconocidoEn(), t.getRetiradoEn());
        }).toList();
    }

    private static String siguientePaso(ProgresoMision p, boolean completada, boolean hito, String estado,
                                        MisionCampana m) {
        if (p == null) {
            return "Inicia la misión y abre su lección.";
        }
        if (!completada) {
            return "Lee la lección y responde su pregunta.";
        }
        if (estado == null) {
            return hito ? "Pide al líder que confirme tu aporte al hito."
                    : "Cuando el líder registre el respaldo del hito podrás pedir que confirme tu aporte.";
        }
        return switch (estado) {
            case "PENDIENTE" -> "Tu solicitud espera la confirmación del líder.";
            case "CONFIRMADA" -> "Aporte confirmado: sumas " + m.getPuntosPersonales() + " puntos.";
            case "RECHAZADA" -> "El líder no confirmó tu aporte. Revisa el motivo.";
            default -> "La evidencia cambió y tu aporte se retiró. Revisa el motivo.";
        };
    }

    Instant ahora() {
        return reloj.instant();
    }
}
