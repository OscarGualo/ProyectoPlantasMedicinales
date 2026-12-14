package ec.epn.huertos.plantas;

import ec.epn.huertos.plantas.CatalogoDtos.FichaVista;
import ec.epn.huertos.plantas.CatalogoDtos.NuevaFicha;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Catálogo institucional: consulta pública y escritura del MSP con permiso de catálogo (Parte IV §6.2, M5). */
@RestController
@RequiredArgsConstructor
class CatalogoController {

    private final ServicioCatalogo servicio;

    @GetMapping("/api/publico/catalogo-plantas")
    List<FichaVista> seleccionables() {
        return servicio.seleccionables();
    }

    @GetMapping("/api/msp/fichas")
    List<FichaVista> paraMsp() {
        return servicio.paraMsp();
    }

    @PostMapping("/api/msp/fichas")
    @ResponseStatus(HttpStatus.CREATED)
    FichaVista incorporar(@RequestBody NuevaFicha ficha) {
        return servicio.incorporar(ficha);
    }

    @PutMapping("/api/msp/fichas/{codigo}")
    FichaVista versionar(@PathVariable String codigo, @RequestBody NuevaFicha ficha) {
        return servicio.versionar(codigo, ficha);
    }

    @PostMapping("/api/msp/fichas/{codigo}/desactivacion")
    FichaVista desactivar(@PathVariable String codigo) {
        return servicio.desactivar(codigo);
    }
}
