package ec.epn.huertos.agenda;

import ec.epn.huertos.agenda.ServicioAgenda.LaborVista;
import ec.epn.huertos.agenda.ServicioAgenda.NuevaLabor;
import ec.epn.huertos.agenda.ServicioAvisos.Aviso;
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

/** Agenda y avisos (diseño detallado, Parte IV §6.2, M8). */
@RestController
@RequiredArgsConstructor
class AgendaController {

    private final ServicioAgenda agenda;
    private final ServicioAvisos avisos;

    @GetMapping("/api/huertos/{id}/agenda")
    List<LaborVista> agenda(@PathVariable Long id) {
        return agenda.agenda(id);
    }

    @PostMapping("/api/huertos/{id}/agenda")
    @ResponseStatus(HttpStatus.CREATED)
    LaborVista programar(@PathVariable Long id, @RequestBody NuevaLabor labor) {
        return agenda.programar(id, labor);
    }

    @PutMapping("/api/agenda/{id}")
    LaborVista reprogramar(@PathVariable Long id, @RequestBody NuevaLabor labor) {
        return agenda.reprogramar(id, labor);
    }

    @GetMapping("/api/avisos")
    List<Aviso> avisos() {
        return avisos.avisos();
    }
}
