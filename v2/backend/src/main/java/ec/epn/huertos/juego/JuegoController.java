package ec.epn.huertos.juego;

import ec.epn.huertos.juego.JuegoDtos.CampanaPublica;
import ec.epn.huertos.juego.JuegoDtos.DecisionContribucionSolicitud;
import ec.epn.huertos.juego.JuegoDtos.ExpedienteVista;
import ec.epn.huertos.juego.JuegoDtos.NuevoRespaldo;
import ec.epn.huertos.juego.JuegoDtos.ProgresoVista;
import ec.epn.huertos.juego.JuegoDtos.RankingVista;
import ec.epn.huertos.juego.JuegoDtos.Respuesta;
import ec.epn.huertos.juego.JuegoDtos.ResultadoConfirmacion;
import ec.epn.huertos.juego.JuegoDtos.Retroalimentacion;
import ec.epn.huertos.juego.JuegoDtos.SolicitudDecisionHito;
import ec.epn.huertos.juego.JuegoDtos.SolicitudHuerto;
import ec.epn.huertos.juego.JuegoDtos.TableroVista;
import ec.epn.huertos.comun.ErrorNegocio;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API de M10 (diseño detallado, Figura 24): campaña, misiones, tablero, progreso, ranking y hitos del MSP. */
@RestController
@RequiredArgsConstructor
public class JuegoController {

    private final ServicioMisiones misiones;
    private final ServicioPuntaje puntaje;
    private final ServicioProgreso progreso;

    @GetMapping("/api/publico/campanas/vigente")
    public CampanaPublica campanaVigente() {
        return misiones.campanaVigente();
    }

    @GetMapping("/api/publico/ranking")
    public RankingVista ranking(@RequestParam(required = false) Long campanaId) {
        return puntaje.ranking(campanaId);
    }

    // ---------------------------------------------------------------- participante

    @GetMapping("/api/yo/progreso")
    public ProgresoVista progreso(@RequestParam(required = false) Long huertoId) {
        return misiones.progreso(huertoId);
    }

    @PostMapping("/api/misiones/{id}/inicio")
    public ProgresoVista iniciar(@PathVariable Long id, @RequestBody SolicitudHuerto s) {
        return misiones.iniciar(id, s == null ? null : s.huertoId());
    }

    @PostMapping("/api/misiones/{id}/respuesta")
    public Retroalimentacion responder(@PathVariable Long id, @RequestBody Respuesta r) {
        return misiones.responder(id, r);
    }

    @PostMapping("/api/misiones/{id}/contribucion")
    public ProgresoVista contribuir(@PathVariable Long id, @RequestBody SolicitudHuerto s) {
        return misiones.contribuir(id, s == null ? null : s.huertoId());
    }

    // ---------------------------------------------------------------- líder

    @GetMapping("/api/huertos/{id}/tablero")
    public TableroVista tablero(@PathVariable Long id) {
        return puntaje.tablero(id);
    }

    @PostMapping("/api/huertos/{id}/hitos")
    public ResponseEntity<TableroVista> registrarRespaldo(@PathVariable Long id, @RequestBody NuevoRespaldo s) {
        return ResponseEntity.status(HttpStatus.CREATED).body(puntaje.registrarRespaldo(id, s));
    }

    @PostMapping("/api/hitos/{id}/respaldos/{respaldoId}/confirmacion")
    public ResponseEntity<ResultadoConfirmacion> confirmar(@PathVariable Long id, @PathVariable Long respaldoId) {
        ResultadoConfirmacion r = puntaje.confirmar(id, respaldoId);
        return ResponseEntity.status(r.creada() ? HttpStatus.CREATED : HttpStatus.OK).body(r);
    }

    @PostMapping("/api/contribuciones/{id}/decision")
    public TableroVista decidirContribucion(@PathVariable Long id, @RequestBody DecisionContribucionSolicitud s) {
        String estado = s == null ? null : s.estado();
        if ("CONFIRMADA".equals(estado)) {
            progreso.acreditar(id);
        } else if ("RECHAZADA".equals(estado)) {
            progreso.rechazar(id, s.motivo());
        } else {
            throw ErrorNegocio.campoObligatorio("Decisión", "estado");
        }
        return puntaje.tablero(progreso.huertoDeContribucion(id));
    }

    @PostMapping("/api/contribuciones/{id}/talento")
    public TableroVista reconocerTalento(@PathVariable Long id) {
        progreso.reconocerTalento(id);
        return puntaje.tablero(progreso.huertoDeContribucion(id));
    }

    // ---------------------------------------------------------------- MSP

    @GetMapping("/api/msp/hitos")
    public List<ExpedienteVista> bandeja() {
        return puntaje.bandeja();
    }

    @PostMapping("/api/msp/hitos/expedientes/{id}/decision")
    public ExpedienteVista decidir(@PathVariable Long id, @RequestBody SolicitudDecisionHito s) {
        return puntaje.decidir(id, s);
    }
}
