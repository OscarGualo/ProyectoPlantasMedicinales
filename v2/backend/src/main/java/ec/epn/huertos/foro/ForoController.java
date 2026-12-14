package ec.epn.huertos.foro;

import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.foro.ForoDtos.AporteEnviado;
import ec.epn.huertos.foro.ForoDtos.AportePublico;
import ec.epn.huertos.foro.ForoDtos.DecisionSolicitada;
import ec.epn.huertos.foro.ForoDtos.DecisionVista;
import ec.epn.huertos.foro.ForoDtos.EdicionAporte;
import ec.epn.huertos.foro.ForoDtos.MisAportes;
import ec.epn.huertos.foro.ForoDtos.NuevoAporte;
import ec.epn.huertos.foro.ForoDtos.Pagina;
import ec.epn.huertos.foro.ForoDtos.PendienteVista;
import ec.epn.huertos.foro.ForoDtos.RetiroForo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Rutas del foro (diseño detallado, Parte IV, Figura 26 y §6.2). {@code GET /api/yo/aportes} no figura en la tabla
 * de la API: es la consulta del estado de los aportes propios que exige RF-152, junto a {@code /api/yo/progreso}.
 */
@RestController
@RequiredArgsConstructor
class ForoController {

    private final ServicioForo foro;
    private final AutorizacionAmbito acceso;

    /** HU-070: temas y respuestas publicados, por páginas de hasta 50 temas. */
    @GetMapping("/api/publico/foro")
    List<AportePublico> publicados(@RequestParam(defaultValue = "0") int numero,
                                   @RequestParam(defaultValue = "20") int tamano) {
        return foro.publicados(new Pagina(numero, tamano));
    }

    /** HU-038: tema pendiente de su líder (201 con MSG-40). */
    @PostMapping("/api/foro/temas")
    @ResponseStatus(HttpStatus.CREATED)
    AporteEnviado proponerTema(@RequestBody NuevoAporte d) {
        Aporte a = foro.proponer(acceso.actor().id(), new NuevoAporte(d.comunidadId(), null, d.titulo(), d.contenido()));
        return foro.enviado(a.getId());
    }

    /** HU-071: respuesta a un tema publicado, pendiente del líder de la comunidad de quien responde. */
    @PostMapping("/api/foro/temas/{id}/respuestas")
    @ResponseStatus(HttpStatus.CREATED)
    AporteEnviado responder(@PathVariable Long id, @RequestBody NuevoAporte d) {
        Aporte a = foro.proponer(acceso.actor().id(), new NuevoAporte(d.comunidadId(), id, null, d.contenido()));
        return foro.enviado(a.getId());
    }

    /** HU-074: la edición queda pendiente y la versión aprobada sigue visible. */
    @PutMapping("/api/foro/aportes/{id}")
    AporteEnviado editar(@PathVariable Long id, @RequestBody EdicionAporte d) {
        foro.editar(acceso.actor().id(), id, d);
        return foro.enviado(id);
    }

    /** HU-072: aportes propios con el estado de cada versión. */
    @GetMapping("/api/yo/aportes")
    MisAportes misAportes() {
        return foro.misAportes(acceso.actor().id());
    }

    /** HU-039: versiones pendientes de las comunidades que lidera la cuenta. */
    @GetMapping("/api/foro/pendientes")
    List<PendienteVista> pendientes() {
        return foro.pendientes(acceso.actor().id());
    }

    /** HU-039 y HU-073: aprobación o rechazo de la versión pendiente del aporte. */
    @PostMapping("/api/foro/aportes/{id}/decision")
    @ResponseStatus(HttpStatus.CREATED)
    DecisionVista decidir(@PathVariable Long id, @RequestBody DecisionSolicitada d) {
        Long lider = acceso.actor().id();
        return foro.vista(foro.decidir(lider, foro.versionPendiente(id), d));
    }

    /** HU-075: retiro del moderador; las respuestas de un tema retirado salen de la consulta pública. */
    @PostMapping("/api/foro/aportes/{id}/retiro")
    @ResponseStatus(HttpStatus.CREATED)
    DecisionVista retirar(@PathVariable Long id, @RequestBody RetiroForo r) {
        return foro.vista(foro.retirar(acceso.actor().id(), id, r));
    }
}
