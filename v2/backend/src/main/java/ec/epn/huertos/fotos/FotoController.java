package ec.epn.huertos.fotos;

import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
class FotoController {

    private final ServicioFotos servicio;

    @GetMapping("/api/fotos/{id}")
    ResponseEntity<byte[]> foto(@PathVariable Long id) {
        Foto f = servicio.visible(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(f.getTipoMime()))
                .cacheControl(CacheControl.noStore())
                .body(f.getContenido());
    }

    public record RespaldoCargado(Long fotoId) {
    }

    /** Carga un respaldo fotográfico para el envío de la ficha (HU-047); se vincula al enviar el expediente. */
    @PostMapping("/api/huertos/{id}/respaldos")
    @ResponseStatus(HttpStatus.CREATED)
    RespaldoCargado respaldo(@PathVariable Long id, @RequestParam(value = "foto", required = false) MultipartFile foto) {
        return new RespaldoCargado(servicio.guardarRespaldo(id, foto));
    }
}
