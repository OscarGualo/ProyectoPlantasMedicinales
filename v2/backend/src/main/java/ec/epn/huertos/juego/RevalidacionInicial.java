package ec.epn.huertos.juego;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Revisa respaldos persistidos con versiones previas de la regla durante el arranque. */
@Component
@RequiredArgsConstructor
class RevalidacionInicial implements ApplicationRunner {

    private final HitoHuertoRepositorio hitos;
    private final ServicioPuntaje puntaje;

    @Override
    public void run(ApplicationArguments args) {
        hitos.findAll().stream().map(HitoHuerto::getHuertoId).distinct().sorted()
                .forEach(puntaje::revalidarHuerto);
    }
}
