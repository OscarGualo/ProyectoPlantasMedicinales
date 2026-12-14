package ec.epn.huertos.acceso;

import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/** HU-Q-08 CA-04 (P-V2-15-Q0804): progresión de esperas del Anexo B §4 con reloj controlado. */
class PoliticaReintentosTest {

    private static final String ORIGEN = "203.0.113.7";

    private RelojManual reloj;
    private PoliticaReintentos politica;

    @BeforeEach
    void preparar() {
        reloj = new RelojManual(Instant.parse("2026-10-31T17:00:00Z"));
        politica = new PoliticaReintentos(reloj);
    }

    @ParameterizedTest(name = "cuenta {0}")
    @ValueSource(strings = {"l1", "cuenta.desconocida"})
    @DisplayName("P-V2-15-Q0804 Cinco fallos activan 2 s; luego se duplica hasta 60 s, igual para cualquier cuenta")
    void progresion(String cuenta) {
        for (int i = 0; i < 4; i++) {
            fallar(cuenta);
            assertThatCode(() -> politica.antesDeIntentar(cuenta, ORIGEN)).doesNotThrowAnyException();
        }
        long[] esperas = {2, 4, 8, 16, 32, 60, 60};
        for (long espera : esperas) {
            fallar(cuenta);
            assertThat(segundosDeEspera(cuenta)).isEqualTo(espera);
            reloj.avanzar(Duration.ofSeconds(espera - 1));
            assertThat(segundosDeEspera(cuenta)).isEqualTo(1);
            reloj.avanzar(Duration.ofSeconds(1));
            // Al terminar la espera se admite la siguiente comprobación de credenciales.
            assertThatCode(() -> politica.antesDeIntentar(cuenta, ORIGEN)).doesNotThrowAnyException();
        }
    }

    @Test
    @DisplayName("P-V2-15-Q0804 Un acceso correcto restablece el contador")
    void exitoRestablece() {
        for (int i = 0; i < 5; i++) {
            fallar("l1");
        }
        reloj.avanzar(Duration.ofSeconds(2));
        politica.registrarExito("l1", ORIGEN);
        fallar("l1");
        assertThatCode(() -> politica.antesDeIntentar("l1", ORIGEN)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("P-V2-15-Q0804 Quince minutos sin fallos restablecen el contador")
    void ventanaRestablece() {
        for (int i = 0; i < 5; i++) {
            fallar("l1");
        }
        reloj.avanzar(Duration.ofMinutes(15));
        fallar("l1");
        assertThatCode(() -> politica.antesDeIntentar("l1", ORIGEN)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("El contador distingue cuenta y dirección de origen")
    void distingueOrigen() {
        for (int i = 0; i < 5; i++) {
            fallar("l1");
        }
        assertThatCode(() -> politica.antesDeIntentar("l1", "198.51.100.2")).doesNotThrowAnyException();
        assertThatCode(() -> politica.antesDeIntentar("l2", ORIGEN)).doesNotThrowAnyException();
        assertThat(segundosDeEspera("L1 ")).isEqualTo(2);
    }

    private void fallar(String cuenta) {
        politica.registrarFallo(cuenta, ORIGEN);
    }

    private long segundosDeEspera(String cuenta) {
        ErrorNegocio e = catchThrowableOfType(ErrorNegocio.class, () -> politica.antesDeIntentar(cuenta, ORIGEN));
        assertThat(e).isNotNull();
        assertThat(e.mensaje()).isEqualTo(Mensaje.MSG_49);
        // El texto no revela si la cuenta existe: solo el tiempo restante.
        assertThat(e.getMessage()).doesNotContain(cuenta.trim());
        return Long.parseLong(e.getMessage().replaceAll("\\D+", " ").trim().split(" ")[0]);
    }

    static final class RelojManual extends Clock {
        private Instant ahora;

        RelojManual(Instant inicio) {
            this.ahora = inicio;
        }

        void avanzar(Duration d) {
            ahora = ahora.plus(d);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return ahora;
        }
    }
}
