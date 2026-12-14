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
        return progreso(huertoId);
    }

    /**
     * HU-064: con la opción correcta se completa la actividad educativa; con otra, se explica el criterio correcto y
     * se puede responder otra vez.
     */
    @Transactional
    public Retroalimentacion responder(Long misionId, Respuesta r) {
        Long huertoId = r == null ? null : r.huertoId();
        LiderSesion yo = exigirParticipante(huertoId);
        MisionCampana m = misionVigente(misionId);
        Criterios.Pregunta pregunta = progreso.criterios(m).pregunta();
        if (r.opcion() == null || r.opcion() < 0 || r.opcion() >= pregunta.opciones().size()) {
            throw ErrorNegocio.campoObligatorio("Respuesta", "opcion");
        }
        ProgresoMision p = iniciado(yo.id(), m, huertoId);
        boolean correcta = r.opcion() == pregunta.correcta();
        if (correcta) {
            p.completarActividadEducativa(reloj.instant());
            progresos.saveAndFlush(p);
        }
        return new Retroalimentacion(correcta, pregunta.explicacion(), pregunta.referencia(),
                p.getActividadEducativaCompletadaEn() != null);
    }

    /**
     * HU-065: con la actividad educativa completada y el hito del huerto ya registrado, la persona pide al líder que
     * confirme su aporte. Queda pendiente y no suma puntos personales.
     */
    @Transactional
    public ProgresoVista contribuir(Long misionId, Long huertoId) {
        LiderSesion yo = exigirParticipante(huertoId);
        MisionCampana m = misionVigente(misionId);
        ProgresoMision p = progresos.findByUsuarioIdAndMisionCampanaIdAndHuertoId(yo.id(), m.getId(), huertoId)
                .filter(x -> x.getActividadEducativaCompletadaEn() != null)
                .orElseThrow(() -> new SolicitudInvalida("Completa primero la actividad educativa de la misión."));
        HitoHuerto hito = hitos.findByHuertoIdAndMisionCampanaId(huertoId, m.getId())
                .orElseThrow(() -> new SolicitudInvalida("El huerto aún no registra el hito de esta misión."));
        Long comunidad = ambito.ubicacion(huertoId).map(UbicacionHuerto::comunidadId).orElseThrow();
        Long integrante = pertenencias.integranteVigente(yo.id(), comunidad, reloj.instant())
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        if (contribuciones.findByProgresoMisionIdAndHitoId(p.getId(), hito.getId()).isEmpty()) {
            contribuciones.saveAndFlush(new Contribucion(p.getId(), hito.getId(), integrante, reloj.instant()));
        }
        return progreso(huertoId);
    }

    /** HU-037: progreso propio en el huerto elegido (o el primero de sus comunidades). */
    @Transactional(readOnly = true)
    public ProgresoVista progreso(Long huertoId) {
        LiderSesion yo = acceso.actor();
        List<HuertoOpcion> huertos = huertosDe(yo.id());
        Campana c = campanas.vigente();
        Long elegido = huertoId != null ? huertoId : huertos.isEmpty() ? null : huertos.getFirst().id();
        if (elegido != null && huertos.stream().noneMatch(h -> h.id().equals(elegido))) {
            throw ErrorNegocio.de(Mensaje.MSG_47);
        }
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
            Contribucion contrib = p == null || hito.isEmpty() ? null : cs.stream()
                    .filter(x -> x.getProgresoMisionId().equals(p.getId()) && x.getHitoId().equals(hito.get().getId()))
                    .findFirst().orElse(null);
            List<DecisionContribucion> ds = contrib == null ? List.of()
                    : historialDecisiones.getOrDefault(contrib.getId(), List.of());
            DecisionContribucion ultima = ds.isEmpty() ? null : ds.getLast();
            String estado = contrib == null ? null : ultima == null ? "PENDIENTE" : ultima.getEstadoResultante().name();
            boolean completada = p != null && p.getActividadEducativaCompletadaEn() != null;
            filas.add(new MisionProgreso(campanas.vista(m), p != null, p == null ? null : p.getIniciadaEn(),
                    completada, hito.isPresent(), estado, ultima == null ? null : ultima.getMotivo(),
                    acreditadas.containsKey(m.getId()), siguientePaso(p, completada, hito.isPresent(), estado, m)));
            for (DecisionContribucion d : ds) {
                if (d.getEstadoResultante() == EstadoContribucion.CONFIRMADA) {
                    DecisionContribucion despues = ds.stream().filter(x -> x.getDecididaEn().isAfter(d.getDecididaEn())
                            || (x.getDecididaEn().equals(d.getDecididaEn()) && x.getId() > d.getId()))
                            .findFirst().orElse(null);
                    recompensas.add(new RecompensaVista(m.getNombre(), m.getPuntosPersonales(),
                            "Contribución confirmada por " + cuentas.nombreDeCuenta(d.getActorId())
                                    + " con la actividad educativa completada.", despues == null, d.getDecididaEn(),
                            despues == null ? null : despues.getMotivo()));
                }
            }
        }
        Map<String, MisionCampana> porTalento = ms.stream()
                .collect(Collectors.toMap(m -> progreso.criterios(m).talento().codigo(), Function.identity()));
        List<TalentoVista> talentosVista = talentos.stream().map(t -> {
            MisionCampana m = porTalento.get(t.getCodigoTalento());
            return new TalentoVista(t.getCodigoTalento(), m == null ? t.getCodigoTalento()
                    : progreso.criterios(m).talento().nombre(), m == null ? null : m.getNombre(),
                    "Contribución acreditada a la misión, con evidencia revisada por el líder.", t.vigente(),
                    t.getReconocidoEn(), t.getRetiradoEn());
        }).toList();
        Instantanea snap = carga.deCampana(c.getId());
        return new ProgresoVista(huertos, elegido, campanas.vista(c), nivel.name(), nivel.etiqueta(), nivel.criterio(),
                progreso.puntosPersonales(yo.id(), c.getId()), acreditadas.size(), filas, recompensas, talentosVista,
                puntaje.historial(snap, yo.id()));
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
