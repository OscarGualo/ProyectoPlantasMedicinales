package ec.epn.huertos.aprender;

import ec.epn.huertos.aprender.ServicioAprender.FuenteUso;
import ec.epn.huertos.aprender.ServicioAprender.LeccionVista;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Aprender y Fuentes, sin sesión (Parte IV §6.2, M5). */
@RestController
@RequiredArgsConstructor
class AprenderController {

    private final ServicioAprender servicio;

    @GetMapping("/api/publico/lecciones")
    List<LeccionVista> lecciones() {
        return servicio.lecciones();
    }

    @GetMapping("/api/publico/fuentes")
    List<FuenteUso> fuentes() {
        return servicio.fuentes();
    }
}
