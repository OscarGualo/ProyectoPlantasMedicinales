package ec.epn.huertos.agenda;

import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.ConsultaAmbitoHuerto.HuertoGestionado;
import ec.epn.huertos.acceso.LiderSesion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Bandeja de avisos internos (M8; HU-058, RF-083): labores de los huertos que la cuenta lidera hoy, desde el día
 * anterior a su fecha prevista en la zona del huerto. Leer los avisos no cambia la agenda ni la bitácora.
 */
@Service
@RequiredArgsConstructor
public class ServicioAvisos {

    private final ConsultaAgenda agenda;
    private final ServicioAgenda calendario;
    private final AutorizacionAmbito acceso;

    /** {@code Aviso}: labor, fecha prevista, huerto y si es hoy o mañana. */
    public record Aviso(Long laborId, String labor, LocalDate fechaPrevista, Long huertoId, String huerto,
                        String cuando) {
    }

    @Transactional(readOnly = true)
    public List<Aviso> avisos() {
        LiderSesion actor = acceso.actor();
        Map<Long, HuertoGestionado> propios = acceso.huertosGestionados(actor.id()).stream()
                .collect(Collectors.toMap(HuertoGestionado::id, Function.identity()));
        return agenda.laboresVigentes(propios.keySet()).stream()
                .filter(l -> l.correspondeAviso(calendario.hoy(l.getHuertoId())))
                .map(l -> new Aviso(l.getId(), l.getLabor(), l.getFechaPrevista(), l.getHuertoId(),
                        propios.get(l.getHuertoId()).nombre(),
                        l.getFechaPrevista().equals(calendario.hoy(l.getHuertoId())) ? "HOY" : "MANANA"))
                .toList();
    }
}
