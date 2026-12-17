package ec.epn.huertos.actividades;

import ec.epn.huertos.actividades.ActividadDtos.ActividadVista;
import ec.epn.huertos.actividades.ActividadDtos.ChecklistVista;
import ec.epn.huertos.actividades.ActividadDtos.CorreccionActividad;
import ec.epn.huertos.actividades.ActividadDtos.FotoEvidencia;
import ec.epn.huertos.actividades.ActividadDtos.HechoVista;
import ec.epn.huertos.actividades.ActividadDtos.HistorialActividad;
import ec.epn.huertos.actividades.ActividadDtos.NotaVista;
import ec.epn.huertos.actividades.ActividadDtos.NuevaNota;
import ec.epn.huertos.actividades.ActividadDtos.RegistroActividad;
import ec.epn.huertos.actividades.ActividadDtos.SolicitudChecklist;
import ec.epn.huertos.actividades.ActividadDtos.SolicitudPublicacionFoto;
import ec.epn.huertos.actividades.ServicioActividades.Registro;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

/** Ciclo agrícola por etapas (diseño detallado, Parte IV §6.2, M7). */
@RestController
@RequiredArgsConstructor
class ActividadController {

    private final ServicioActividades servicio;

    /** RegistroActividad: 201 si el hecho es nuevo; 200 con el mismo hecho si el envío se repitió. */
    @PostMapping(path = "/api/huertos/{id}/actividades", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<ActividadVista> registrar(@PathVariable Long id, @ModelAttribute RegistroActividad solicitud,
                                             @RequestPart(name = "foto", required = false) MultipartFile foto) {
        Registro r = servicio.registrar(id, solicitud, foto);
        return ResponseEntity.status(r.creada() ? HttpStatus.CREATED : HttpStatus.OK).body(r.actividad());
    }

    @PostMapping(path = "/api/actividades/{id}/correcciones", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<ActividadVista> corregir(@PathVariable Long id, @ModelAttribute CorreccionActividad solicitud,
                                            @RequestPart(name = "foto", required = false) MultipartFile foto) {
        Registro r = servicio.corregir(id, solicitud, foto);
        return ResponseEntity.status(r.creada() ? HttpStatus.CREATED : HttpStatus.OK).body(r.actividad());
    }

    @GetMapping("/api/actividades/{id}")
    ActividadVista actividad(@PathVariable Long id) {
        return servicio.actividad(id);
    }

    @GetMapping("/api/actividades/{id}/comparacion")
    ResponseEntity<ActividadDtos.ComparacionVista> comparacion(@PathVariable Long id) {
        return servicio.comparacion(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/api/actividades/{id}/revisiones")
    HistorialActividad revisiones(@PathVariable Long id) {
        return servicio.historial(id);
    }

    @GetMapping("/api/actividades/{id}/notas")
    List<NotaVista> notas(@PathVariable Long id) {
        return servicio.notas(id);
    }

    @PostMapping("/api/actividades/{id}/notas")
    ResponseEntity<List<NotaVista>> agregarNota(@PathVariable Long id, @RequestBody NuevaNota n) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.agregarNota(id, n));
    }

    @GetMapping("/api/actividades/{id}/checklist")
    ChecklistVista checklist(@PathVariable Long id) {
        return servicio.checklist(id);
    }

    @PutMapping("/api/actividades/{id}/checklist")
    ChecklistVista revisarChecklist(@PathVariable Long id, @RequestBody SolicitudChecklist solicitud) {
        return servicio.revisarChecklist(id, solicitud);
    }

    @GetMapping("/api/huertos/{id}/calendario-hechos")
    List<HechoVista> calendarioHechos(@PathVariable Long id,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return servicio.calendarioHechos(id, desde, hasta);
    }

    @GetMapping("/api/cultivos/{id}/fotos")
    List<FotoEvidencia> fotosDeCultivo(@PathVariable Long id) {
        return servicio.fotosDeCultivo(id);
    }

    @PutMapping("/api/fotos/{id}/publicacion")
    FotoEvidencia publicarFoto(@PathVariable Long id, @RequestBody SolicitudPublicacionFoto solicitud) {
        return servicio.publicarFoto(id, solicitud != null && Boolean.TRUE.equals(solicitud.publicar()));
    }
}
