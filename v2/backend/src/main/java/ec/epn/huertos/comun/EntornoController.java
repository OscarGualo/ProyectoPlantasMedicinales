package ec.epn.huertos.comun;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Identificación pública del entorno (RT-V2-01 y AD-V2-12): si la instancia es una demostración con datos ficticios
 * y qué versión del candidato sirve. Ambos son parámetros del entorno, fuera de la imagen; la interfaz los muestra
 * en el pie para que la persona evaluadora coteje la entrega (HU-Q-18 CA-04).
 */
@RestController
class EntornoController {

    private final Entorno entorno;

    EntornoController(@Value("${huertos.entorno.demostracion:false}") boolean demostracion,
                      @Value("${huertos.entorno.version:desarrollo}") String version) {
        this.entorno = new Entorno(demostracion, version);
    }

    @GetMapping("/api/publico/entorno")
    Entorno entorno() {
        return entorno;
    }

    record Entorno(boolean demostracion, String version) {
    }
}
