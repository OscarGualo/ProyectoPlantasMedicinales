package ec.epn.huertos.actividades;

import ec.epn.huertos.actividades.ServicioClips.ClipVista;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Carga y reproducción bajo demanda de los clips (diseño detallado, Parte IV §6.2, M7). */
@RestController
@RequiredArgsConstructor
class ClipController {

    private final ServicioClips servicio;

    @PostMapping(path = "/api/actividades/{id}/clip", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ClipVista adjuntar(@PathVariable Long id, @RequestPart(name = "clip", required = false) MultipartFile clip) {
        return servicio.adjuntar(id, clip);
    }

    /** Con la cabecera {@code Range}, Spring responde 206 con la parte pedida (lectura parcial del reproductor). */
    @GetMapping("/api/clips/{id}")
    ResponseEntity<Resource> clip(@PathVariable Long id) {
        Clip c = servicio.entregar(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(c.getTipoMime()))
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .cacheControl(CacheControl.noStore())
                .body(new ByteArrayResource(c.getContenido()));
    }
}
