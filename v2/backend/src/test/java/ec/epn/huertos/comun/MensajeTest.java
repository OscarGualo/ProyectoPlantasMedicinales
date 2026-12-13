package ec.epn.huertos.comun;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class MensajeTest {

    @Test
    void elCatalogoTieneLos55MensajesDeLaErsV2EnOrden() {
        assertThat(Mensaje.values()).hasSize(55);
        assertThat(Arrays.stream(Mensaje.values()).map(Mensaje::codigo))
                .containsExactlyElementsOf(IntStream.rangeClosed(1, 55)
                        .mapToObj(n -> String.format("MSG-%02d", n))
                        .toList());
    }

    @Test
    void conservaLosTextosAjustadosEnLaV2() {
        assertThat(Mensaje.MSG_07.texto())
                .isEqualTo("La imagen debe estar en formato JPEG o PNG y pesar como máximo 5 MiB.");
        assertThat(Mensaje.MSG_54.texto("No aplica", "Retiro de maleza"))
                .isEqualTo("Indica por qué marcaste «No aplica» en «Retiro de maleza» antes de guardar la revisión.");
        assertThat(Mensaje.MSG_55.texto("kg", "abono orgánico"))
                .isEqualTo("Registra el movimiento en kg, que es la unidad de abono orgánico.");
    }

    @Test
    void reemplazaLosMarcadoresEnOrden() {
        assertThat(Mensaje.MSG_04.texto("Nombre"))
                .isEqualTo("Completa el campo obligatorio: Nombre.");

        assertThat(Mensaje.MSG_20.texto("31/10/2025", "31/10/2027"))
                .isEqualTo(
                        "El calendario lunar está disponible desde 31/10/2025 hasta 31/10/2027."
                );

        assertThat(Mensaje.MSG_15.texto("luna llena"))
                .isEqualTo(
                        "Conforme con la condición lunar: la siembra se realizó en luna llena."
                );
    }

    @Test
    void sinArgumentosConservaElTextoLiteral() {
        assertThat(Mensaje.MSG_01.texto())
                .isEqualTo("Usuario o contraseña incorrectos.");
    }
}