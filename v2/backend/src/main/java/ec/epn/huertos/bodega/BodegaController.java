package ec.epn.huertos.bodega;

import ec.epn.huertos.bodega.BodegaDtos.EspacioVista;
import ec.epn.huertos.bodega.BodegaDtos.EtiquetaVista;
import ec.epn.huertos.bodega.BodegaDtos.LoteVista;
import ec.epn.huertos.bodega.BodegaDtos.MovimientoVista;
import ec.epn.huertos.bodega.BodegaDtos.NuevoEspacio;
import ec.epn.huertos.bodega.BodegaDtos.NuevoRecurso;
import ec.epn.huertos.bodega.BodegaDtos.RecursoVista;
import ec.epn.huertos.bodega.BodegaDtos.ResultadoMovimiento;
import ec.epn.huertos.bodega.BodegaDtos.SolicitudMovimiento;
import ec.epn.huertos.bodega.BodegaDtos.Ubicacion;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Bodega, recursos, movimientos y lotes (diseño detallado, Parte IV §6.2, M9). */
@RestController
@RequiredArgsConstructor
class BodegaController {

    private final ServicioBodega servicio;

    @GetMapping("/api/huertos/{id}/espacios")
    List<EspacioVista> espacios(@PathVariable Long id) {
        return servicio.espacios(id);
    }

    @PostMapping("/api/huertos/{id}/espacios")
    @ResponseStatus(HttpStatus.CREATED)
    EspacioVista registrarEspacio(@PathVariable Long id, @RequestBody NuevoEspacio d) {
        return servicio.registrarEspacio(id, d);
    }

    @GetMapping("/api/huertos/{id}/recursos")
    List<RecursoVista> recursos(@PathVariable Long id) {
        return servicio.recursos(id);
    }

    @PostMapping("/api/huertos/{id}/recursos")
    @ResponseStatus(HttpStatus.CREATED)
    RecursoVista registrarRecurso(@PathVariable Long id, @RequestBody NuevoRecurso d) {
        return servicio.registrarRecurso(id, d);
    }

    @PutMapping("/api/recursos/{id}/espacio")
    RecursoVista ubicar(@PathVariable Long id, @RequestBody Ubicacion u) {
        return servicio.ubicar(id, u.espacioId());
    }

    @GetMapping("/api/recursos/{id}/movimientos")
    List<MovimientoVista> movimientos(@PathVariable Long id) {
        return servicio.movimientos(id);
    }

    /** 201 al confirmar; 200 si la clave ya estaba confirmada y se recupera su resultado (HU-061 CA-04). */
    @PostMapping("/api/huertos/{id}/movimientos")
    ResponseEntity<ResultadoMovimiento> movimiento(@PathVariable Long id, @RequestBody SolicitudMovimiento s) {
        ResultadoMovimiento r = servicio.registrarMovimiento(id, s);
        return ResponseEntity.status(r.creado() ? HttpStatus.CREATED : HttpStatus.OK).body(r);
    }

    @GetMapping("/api/huertos/{id}/lotes")
    List<LoteVista> lotes(@PathVariable Long id) {
        return servicio.lotes(id);
    }

    @GetMapping("/api/lotes/{id}/etiqueta")
    EtiquetaVista etiqueta(@PathVariable Long id) {
        return servicio.etiqueta(id);
    }
}
