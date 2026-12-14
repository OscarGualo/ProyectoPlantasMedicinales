package ec.epn.huertos.acceso;

import ec.epn.huertos.acceso.ServicioCuentas.AceptacionVista;
import ec.epn.huertos.acceso.ServicioCuentas.CuentaCreada;
import ec.epn.huertos.acceso.ServicioCuentas.DocumentoVista;
import ec.epn.huertos.acceso.ServicioCuentas.RegistroCuenta;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Registro de participantes y aceptaciones (HU-021; diseño detallado, Parte IV §6.2, M1). */
@RestController
@RequiredArgsConstructor
class CuentaController {

    private final ServicioCuentas cuentas;
    private final AutorizacionAmbito autorizacion;

    record SolicitudAceptacion(Long documentoVersionId) {
    }

    /** Textos vigentes que se muestran antes de aceptar (casillas desmarcadas en la interfaz). */
    @GetMapping("/api/documentos/vigentes")
    List<DocumentoVista> vigentes() {
        return cuentas.vigentes();
    }

    @PostMapping("/api/cuentas")
    @ResponseStatus(HttpStatus.CREATED)
    CuentaCreada registrar(@RequestBody RegistroCuenta datos) {
        return cuentas.registrar(datos);
    }

    @PostMapping("/api/cuentas/yo/aceptaciones")
    @ResponseStatus(HttpStatus.CREATED)
    AceptacionVista aceptar(@RequestBody SolicitudAceptacion solicitud) {
        return cuentas.aceptarVersion(autorizacion.actor().id(), solicitud.documentoVersionId());
    }

    @GetMapping("/api/cuentas/yo/aceptaciones")
    List<AceptacionVista> constancias() {
        return cuentas.constancias(autorizacion.actor().id());
    }
}
