package ec.epn.huertos.institucional;

import ec.epn.huertos.acceso.ServicioAsignaciones.AsignacionVista;
import ec.epn.huertos.institucional.ServicioAutorizacionLider.PanelLiderazgos;
import ec.epn.huertos.institucional.ServicioAutorizacionLider.SolicitudAutorizacion;
import ec.epn.huertos.institucional.ServicioAutorizacionLider.SolicitudRevocacion;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Asignaciones de liderazgo en el panel del MSP (diseño detallado, Parte IV §6.2, M4). */
@RestController
@RequiredArgsConstructor
class AutorizacionLiderController {

    private final ServicioAutorizacionLider servicio;

    @GetMapping("/api/msp/asignaciones")
    PanelLiderazgos panel() {
        return servicio.panel();
    }

    @PostMapping("/api/msp/asignaciones")
    @ResponseStatus(HttpStatus.CREATED)
    AsignacionVista autorizar(@RequestBody SolicitudAutorizacion solicitud) {
        return servicio.autorizar(solicitud);
    }

    @PostMapping("/api/msp/asignaciones/{id}/revocacion")
    AsignacionVista revocar(@PathVariable Long id, @RequestBody SolicitudRevocacion solicitud) {
        return servicio.revocar(id, solicitud);
    }
}
