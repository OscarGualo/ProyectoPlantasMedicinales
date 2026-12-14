package ec.epn.huertos.institucional;

import ec.epn.huertos.institucional.ServicioRevisionInstitucional.DecisionVista;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional.ExpedienteHitoVista;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional.ExpedienteResumen;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional.ExpedienteVista;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional.SolicitudDecision;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional.SolicitudRevocacionHuerto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Bandejas, expedientes y decisiones del MSP sobre la ficha del huerto y sobre los hitos del juego (diseño
 * detallado, Figura 13 y Parte IV §6.2).
 */
@RestController
@RequiredArgsConstructor
class RevisionInstitucionalController {

    private final ServicioRevisionInstitucional servicio;

    @GetMapping("/api/msp/expedientes")
    List<ExpedienteResumen> bandeja() {
        return servicio.bandeja();
    }

    @GetMapping("/api/msp/expedientes/{id}")
    ExpedienteVista expediente(@PathVariable Long id) {
        return servicio.consultar(id);
    }

    @PostMapping("/api/msp/expedientes/{id}/decisiones")
    @ResponseStatus(HttpStatus.CREATED)
    DecisionVista decidir(@PathVariable Long id, @RequestBody SolicitudDecision solicitud) {
        return servicio.decidir(id, solicitud);
    }

    @PostMapping("/api/msp/huertos/{id}/revocacion")
    @ResponseStatus(HttpStatus.CREATED)
    DecisionVista revocar(@PathVariable Long id, @RequestBody SolicitudRevocacionHuerto solicitud) {
        return servicio.revocar(id, solicitud);
    }

    @GetMapping("/api/msp/hitos")
    List<ExpedienteHitoVista> bandejaHitos() {
        return servicio.bandejaHitos();
    }

    /** El cuerpo trae tipo, motivo y decisionPreviaId; el expediente es el de la ruta. */
    @PostMapping("/api/msp/expedientes-hito/{id}/decisiones")
    @ResponseStatus(HttpStatus.CREATED)
    ExpedienteHitoVista decidirHito(@PathVariable Long id, @RequestBody SolicitudDecisionHito solicitud) {
        servicio.decidirHito(new SolicitudDecisionHito(id, solicitud == null ? null : solicitud.tipo(),
                solicitud == null ? null : solicitud.motivo(), solicitud == null ? null : solicitud.decisionPreviaId()));
        return servicio.expedienteHito(id);
    }
}
