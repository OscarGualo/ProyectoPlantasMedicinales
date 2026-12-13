package ec.epn.huertos.acceso;

import ec.epn.huertos.comun.DatosPruebaRestaurados;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Retardo progresivo de inicio de sesión (RC-I2-15; Anexo B §4; HU-Q-08 CA-04). El contador distingue la
 * cuenta presentada y la dirección de origen. Cinco fallos dentro de 15 minutos activan una espera de 2 s antes
 * del sexto intento; cada fallo admitido posterior la duplica hasta 60 s. Un intento durante la espera la
 * mantiene. Un acceso correcto o 15 minutos sin fallos reinician el contador. Cuentas existentes y
 * desconocidas reciben el mismo trato.
 */
@Component
@RequiredArgsConstructor
public class PoliticaReintentos {

    static final int FALLOS_ANTES_DE_ESPERAR = 5;
    static final Duration VENTANA = Duration.ofMinutes(15);
    static final Duration ESPERA_INICIAL = Duration.ofSeconds(2);
    static final Duration ESPERA_MAXIMA = Duration.ofSeconds(60);

    private final Clock reloj;
    private final ConcurrentMap<String, Estado> estados = new ConcurrentHashMap<>();

    private record Estado(int fallos, Instant ultimoFallo, Instant esperaHasta) {
    }

    /** Antes de comprobar credenciales: si hay una espera en curso, MSG-49 con los segundos restantes. */
    public void antesDeIntentar(String usuario, String origen) {
        Instant ahora = reloj.instant();
        Estado e = estados.computeIfPresent(clave(usuario, origen), (k, actual) -> vencido(actual, ahora) ? null : actual);
        if (e != null && e.esperaHasta() != null && ahora.isBefore(e.esperaHasta())) {
            long milis = Duration.between(ahora, e.esperaHasta()).toMillis();
            throw ErrorNegocio.de(Mensaje.MSG_49, (milis + 999) / 1000);
        }
    }

    public void registrarFallo(String usuario, String origen) {
        Instant ahora = reloj.instant();
        estados.compute(clave(usuario, origen), (k, actual) -> {
            int fallos = (actual == null || vencido(actual, ahora) ? 0 : actual.fallos()) + 1;
            Instant espera = null;
            if (fallos >= FALLOS_ANTES_DE_ESPERAR) {
                long segundos = Math.min(ESPERA_MAXIMA.toSeconds(),
                        ESPERA_INICIAL.toSeconds() << Math.min(fallos - FALLOS_ANTES_DE_ESPERAR, 6));
                espera = ahora.plusSeconds(segundos);
            }
            return new Estado(fallos, ahora, espera);
        });
    }

    public void registrarExito(String usuario, String origen) {
        estados.remove(clave(usuario, origen));
    }

    /** Olvida todos los contadores (restauración de datos de prueba y e2e). */
    @EventListener(DatosPruebaRestaurados.class)
    public void reiniciar() {
        estados.clear();
    }

    private static boolean vencido(Estado e, Instant ahora) {
        boolean sinEspera = e.esperaHasta() == null || !ahora.isBefore(e.esperaHasta());
        return sinEspera && !ahora.isBefore(e.ultimoFallo().plus(VENTANA));
    }

    private static String clave(String usuario, String origen) {
        return (usuario == null ? "" : usuario.trim().toLowerCase(Locale.ROOT)) + "|" + origen;
    }
}
