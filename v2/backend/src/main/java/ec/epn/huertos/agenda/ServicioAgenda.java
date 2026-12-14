package ec.epn.huertos.agenda;

import ec.epn.huertos.acceso.Asignacion;
import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.huertos.ServicioHuertos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Agenda de labores planificadas (M8; HU-059, RF-144). Solo el liderazgo vigente del huerto programa y reprograma;
 * la fecha prevista debe ser posterior al día local del huerto.
 */
@Service
@RequiredArgsConstructor
public class ServicioAgenda implements ConsultaAgenda {

    private final LaborPlanificadaRepositorio labores;
    private final AutorizacionAmbito acceso;
    private final ServicioHuertos huertos;
    private final Clock reloj;

    /** {@code NuevaLabor}: qué se hará y en qué fecha local. */
    public record NuevaLabor(String labor, LocalDate fechaPrevista) {
    }

    public record LaborVista(Long id, Long huertoId, String labor, LocalDate fechaPrevista, LocalDate fechaAviso,
                             String zonaHoraria, String estado) {

        static LaborVista de(LaborPlanificada l) {
            return new LaborVista(l.getId(), l.getHuertoId(), l.getLabor(), l.getFechaPrevista(), l.getFechaAviso(),
                    l.getZonaHoraria(), "PLANIFICADA");
        }
    }

    /** Labores planificadas desde hoy, en orden de fecha (fuera del ámbito, MSG-47). */
    @Transactional(readOnly = true)
    public List<LaborVista> agenda(Long huertoId) {
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_47);
        LocalDate hoy = hoy(huertoId);
        return labores.findByHuertoIdAndFechaPrevistaGreaterThanEqualOrderByFechaPrevistaAscIdAsc(huertoId, hoy)
                .stream().map(LaborVista::de).toList();
    }

    /** HU-059: conserva la labor como planificada, distinta de los hechos y sin evidencia. */
    @Transactional
    public LaborVista programar(Long huertoId, NuevaLabor d) {
        Asignacion a = acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_03);
        String labor = labor(d);
        LocalDate fecha = futura(huertoId, d.fechaPrevista());
        LaborPlanificada l = labores.saveAndFlush(new LaborPlanificada(huertoId, labor, fecha,
                huertos.zonaHoraria(huertoId).getId(), a.getUsuarioId(), reloj.instant()));
        return LaborVista.de(l);
    }

    /** Cambia la labor o su fecha; el aviso se recalcula con los valores nuevos. */
    @Transactional
    public LaborVista reprogramar(Long laborId, NuevaLabor d) {
        acceso.actor();
        LaborPlanificada l = labores.findById(laborId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        acceso.exigirLiderazgoHuerto(l.getHuertoId(), Mensaje.MSG_03);
        l.programar(labor(d), futura(l.getHuertoId(), d.fechaPrevista()),
                huertos.zonaHoraria(l.getHuertoId()).getId(), reloj.instant());
        labores.flush();
        return LaborVista.de(l);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LaborPlanificada> laboresVigentes(Collection<Long> huertoIds) {
        List<LaborPlanificada> lista = new ArrayList<>();
        for (Long h : huertoIds) {
            lista.addAll(labores.findByHuertoIdAndFechaPrevistaGreaterThanEqualOrderByFechaPrevistaAscIdAsc(h, hoy(h)));
        }
        return lista;
    }

    LocalDate hoy(Long huertoId) {
        ZoneId zona = huertos.zonaHoraria(huertoId);
        return LocalDate.ofInstant(reloj.instant(), zona);
    }

    private static String labor(NuevaLabor d) {
        String l = d == null || d.labor() == null ? null : d.labor().trim();
        if (l == null || l.isEmpty()) {
            throw ErrorNegocio.campoObligatorio("Labor", "labor");
        }
        if (l.length() > 150) {
            throw ErrorNegocio.campoObligatorio("Labor (hasta 150 caracteres)", "labor");
        }
        return l;
    }

    private LocalDate futura(Long huertoId, LocalDate fecha) {
        if (fecha == null || !fecha.isAfter(hoy(huertoId))) {
            throw ErrorNegocio.campoObligatorio("Fecha prevista posterior a hoy", "fechaPrevista");
        }
        return fecha;
    }
}
