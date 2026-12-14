package ec.epn.huertos.huertos;

import ec.epn.huertos.huertos.HuertoDtos.DatosFicha;
import ec.epn.huertos.huertos.HuertoDtos.EnvioFicha;
import ec.epn.huertos.huertos.HuertoDtos.ExpedienteEnviado;
import ec.epn.huertos.huertos.HuertoDtos.HuertoGestion;
import ec.epn.huertos.huertos.HuertoDtos.SolicitudPublicacion;
import ec.epn.huertos.huertos.HuertoDtos.ZonaVista;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional.EnvioHistorial;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Gestión de la ficha por el líder (diseño detallado, Parte IV §6.2–6.3, M3). */
@RestController
@RequestMapping("/api/huertos/{id}")
@RequiredArgsConstructor
class HuertoGestionController {

    private final ServicioFichaHuerto fichas;
    private final ServicioHuertos huertos;

    @GetMapping
    HuertoGestion obtener(@PathVariable Long id) {
        return fichas.paraGestion(id);
    }

    @GetMapping("/zonas")
    List<ZonaVista> zonas(@PathVariable Long id) {
        return huertos.zonasParaGestion(id);
    }

    @PutMapping("/ficha")
    HuertoGestion ficha(@PathVariable Long id, @RequestBody DatosFicha datos) {
        return fichas.guardarCambio(id, datos);
    }

    @GetMapping("/expedientes")
    List<EnvioHistorial> expedientes(@PathVariable Long id) {
        return fichas.expedientes(id);
    }

    @PostMapping("/expedientes")
    @ResponseStatus(HttpStatus.CREATED)
    ExpedienteEnviado enviar(@PathVariable Long id, @RequestBody EnvioFicha envio) {
        return fichas.enviar(id, envio);
    }

    @PostMapping("/publicacion")
    HuertoGestion publicar(@PathVariable Long id, @RequestBody(required = false) SolicitudPublicacion solicitud) {
        return fichas.publicar(id, solicitud);
    }
}
