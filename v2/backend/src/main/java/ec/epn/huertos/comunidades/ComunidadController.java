package ec.epn.huertos.comunidades;

import ec.epn.huertos.comunidades.ComunidadDtos.AltaComunidad;
import ec.epn.huertos.comunidades.ComunidadDtos.ComunidadRegistrada;
import ec.epn.huertos.comunidades.ComunidadDtos.ComunidadResumen;
import ec.epn.huertos.comunidades.ComunidadDtos.DatosIntegrante;
import ec.epn.huertos.comunidades.ComunidadDtos.DecisionSolicitud;
import ec.epn.huertos.comunidades.ComunidadDtos.IntegranteVista;
import ec.epn.huertos.comunidades.ComunidadDtos.NuevoHuerto;
import ec.epn.huertos.comunidades.ComunidadDtos.SolicitudVista;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API de M2 (diseño detallado, Parte IV §6.2). */
@RestController
@RequiredArgsConstructor
class ComunidadController {

    private final ServicioComunidades servicio;

    @GetMapping("/api/comunidades")
    List<ComunidadResumen> listar() {
        return servicio.listar();
    }

    @PostMapping("/api/comunidades")
    @ResponseStatus(HttpStatus.CREATED)
    ComunidadRegistrada registrar(@RequestBody AltaComunidad datos) {
        return servicio.registrar(datos);
    }

    @GetMapping("/api/comunidades/{id}")
    ComunidadDtos.FichaComunidad ficha(@PathVariable Long id) {
        return servicio.ficha(id);
    }

    @PutMapping("/api/comunidades/{id}")
    ComunidadDtos.FichaComunidad actualizar(@PathVariable Long id, @RequestBody ComunidadDtos.DatosComunidad datos) {
        return servicio.actualizar(id, datos);
    }

    @PostMapping("/api/comunidades/{id}/huertos")
    @ResponseStatus(HttpStatus.CREATED)
    ComunidadRegistrada registrarHuerto(@PathVariable Long id, @RequestBody NuevoHuerto datos) {
        return servicio.registrarHuerto(id, datos);
    }

    @GetMapping("/api/comunidades/{id}/integrantes")
    List<IntegranteVista> integrantes(@PathVariable Long id) {
        return servicio.integrantes(id);
    }

    @PostMapping("/api/comunidades/{id}/integrantes")
    @ResponseStatus(HttpStatus.CREATED)
    IntegranteVista registrarIntegrante(@PathVariable Long id, @RequestBody DatosIntegrante datos) {
        return servicio.registrarIntegrante(id, datos);
    }

    @PutMapping("/api/integrantes/{id}")
    IntegranteVista actualizar(@PathVariable Long id, @RequestBody DatosIntegrante datos) {
        return servicio.actualizarIntegrante(id, datos);
    }

    @PostMapping("/api/integrantes/{id}/baja")
    IntegranteVista baja(@PathVariable Long id) {
        return servicio.darDeBaja(id);
    }

    @PostMapping("/api/comunidades/{id}/solicitudes")
    @ResponseStatus(HttpStatus.CREATED)
    SolicitudVista solicitar(@PathVariable Long id) {
        return servicio.solicitar(id);
    }

    @GetMapping("/api/comunidades/{id}/solicitudes")
    List<SolicitudVista> pendientes(@PathVariable Long id) {
        return servicio.pendientes(id);
    }

    @GetMapping("/api/cuentas/yo/solicitudes")
    List<SolicitudVista> mias() {
        return servicio.misSolicitudes();
    }

    @PostMapping("/api/solicitudes/{id}/decision")
    SolicitudVista decidir(@PathVariable Long id, @RequestBody DecisionSolicitud decision) {
        return servicio.decidir(id, decision);
    }
}
