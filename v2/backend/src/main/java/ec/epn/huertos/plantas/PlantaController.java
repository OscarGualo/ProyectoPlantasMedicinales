package ec.epn.huertos.plantas;

import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.plantas.PlantaDtos.PlantaSolicitud;
import ec.epn.huertos.plantas.PlantaDtos.PlantaVista;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

/** Especies vinculadas por el líder y su foto propia (diseño detallado, Parte IV §6.2, M5). */
@RestController
@RequiredArgsConstructor
class PlantaController {

    private final ServicioPlantas servicio;

    @GetMapping("/api/huertos/{huertoId}/plantas")
    List<PlantaVista> listar(@PathVariable Long huertoId) {
        return servicio.paraGestion(huertoId);
    }

    @PostMapping(path = "/api/huertos/{huertoId}/plantas", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    PlantaVista registrar(@PathVariable Long huertoId, @ModelAttribute PlantaSolicitud solicitud,
                          @RequestPart(name = "foto", required = false) MultipartFile foto,
                          HttpServletRequest req) {
        soloCatalogo(req);
        return servicio.registrar(huertoId, solicitud, foto);
    }

    @PutMapping(path = "/api/plantas/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    PlantaVista modificar(@PathVariable Long id, @ModelAttribute PlantaSolicitud solicitud,
                          @RequestPart(name = "foto", required = false) MultipartFile foto,
                          HttpServletRequest req) {
        soloCatalogo(req);
        return servicio.modificar(id, solicitud, foto);
    }

    @PutMapping(path = "/api/plantas/{id}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    PlantaVista foto(@PathVariable Long id, @RequestPart(name = "foto", required = false) MultipartFile foto) {
        return servicio.cambiarFoto(id, foto);
    }

    /** HU-006 CA-03: cualquier dato educativo enviado por el líder se rechaza con MSG-28. */
    private static void soloCatalogo(HttpServletRequest req) {
        if (req.getParameterMap().keySet().stream()
                .anyMatch(k -> !Set.of("catalogoCodigo", "foto", "_csrf").contains(k))) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_28, "catalogoCodigo");
        }
    }
}
