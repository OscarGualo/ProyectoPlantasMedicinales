package ec.epn.huertos.juego;

import ec.epn.huertos.juego.JuegoDtos.CampanaPublica;
import ec.epn.huertos.juego.JuegoDtos.DecisionContribucionSolicitud;
import ec.epn.huertos.juego.JuegoDtos.NuevoRespaldo;
import ec.epn.huertos.juego.JuegoDtos.ProgresoVista;
import ec.epn.huertos.juego.JuegoDtos.RankingVista;
import ec.epn.huertos.juego.JuegoDtos.Respuesta;
import ec.epn.huertos.juego.JuegoDtos.ResultadoConfirmacion;
import ec.epn.huertos.juego.JuegoDtos.Retroalimentacion;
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

/**
 * API de M10 (diseño detallado, Figura 24 y Parte IV §6.2): campaña, misiones, contribuciones, tablero, progreso y
 * ranking. La bandeja y las decisiones del MSP sobre los hitos son de M4 ({@code RevisionInstitucionalController}).
 * Además del diseño: formar el respaldo de un hito y la decisión y el talento de una contribución, que la Figura 24
 * no enumera y que piden HU-035, HU-086 y HU-069.
 */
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

    /** HU-065: la persona pide al líder que confirme su aporte al hito (la contribución queda pendiente). */
    @PostMapping("/api/hitos/{id}/contribuciones")
    public ResponseEntity<ProgresoVista> contribuir(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.CREATED).body(misiones.contribuir(id));
    }

    // ---------------------------------------------------------------- líder

    @GetMapping("/api/huertos/{id}/tablero")
    public TableroVista tablero(@PathVariable Long id, @RequestParam(required = false) Long campanaId) {
        return puntaje.tableroPrivado(id, campanaId);
    }

    @PostMapping("/api/huertos/{id}/hitos")
    public ResponseEntity<TableroVista> registrarRespaldo(@PathVariable Long id, @RequestBody NuevoRespaldo s) {
        return ResponseEntity.status(HttpStatus.CREATED).body(puntaje.registrarRespaldo(id, s));
    }

    @PostMapping("/api/hitos/{id}/respaldos/{respaldoId}/confirmacion")
    public ResponseEntity<ResultadoConfirmacion> confirmar(@PathVariable Long id, @PathVariable Long respaldoId) {
        ResultadoConfirmacion r = puntaje.confirmarRespaldo(id, respaldoId);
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
        return puntaje.tableroPrivado(progreso.huertoDeContribucion(id), null);
    }

    @PostMapping("/api/contribuciones/{id}/talento")
    public TableroVista reconocerTalento(@PathVariable Long id) {
        progreso.reconocerTalento(id);
        return puntaje.tableroPrivado(progreso.huertoDeContribucion(id), null);
    }
}
