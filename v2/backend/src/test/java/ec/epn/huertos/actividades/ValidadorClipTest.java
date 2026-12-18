package ec.epn.huertos.actividades;

import ec.epn.huertos.comun.ErrorNegocio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Validación del contenido real de un clip MP4/H.264 (diseño detallado §4.8, MSG-04 sobre {@code clip}). */
class ValidadorClipTest {

    private final ValidadorClip validador = new ValidadorClip(5_242_880, 30_000);

    @Test
    @DisplayName("Acepta un MP4 con pista de video H.264 y conserva duración y huella")
    void aceptaClipValido() {
        byte[] datos = mp4(caja("moov", mvhd(1000, 5000), pistaVideo()));

        ValidadorClip.ClipValidado clip = validador.validar(datos);

        assertThat(clip.duracionMs()).isEqualTo(5000);
        assertThat(clip.sha256()).hasSize(64);
    }

    @Test
    @DisplayName("Dos clips con el mismo contenido son iguales y su texto no expone los bytes")
    void igualdadPorContenido() {
        byte[] datos = mp4(caja("moov", mvhd(1000, 5000), pistaVideo()));

        ValidadorClip.ClipValidado a = validador.validar(datos);
        ValidadorClip.ClipValidado b = validador.validar(datos.clone());

        assertThat(a).isEqualTo(b).hasSameHashCodeAs(b);
        assertThat(a.toString()).contains("bytes=" + datos.length).doesNotContain("[B@");
    }

    @Test
    @DisplayName("Una caja con tamaño 0 se extiende hasta el final del archivo")
    void cajaHastaElFinal() {
        byte[] datos = concatenar(mp4(caja("moov", mvhd(1000, 5000), pistaVideo())),
                cabecera(0, "mdat"), new byte[32]);

        assertThat(validador.validar(datos).duracionMs()).isEqualTo(5000);
    }

    @Test
    @DisplayName("Tamaños de caja inválidos se rechazan con MSG-04, sin errores inesperados")
    void rechazaTamanosInvalidos() {
        // Caja que declara más bytes que el archivo, antes de moov: no se puede leer la duración.
        byte[] excedida = concatenar(caja("ftyp", "isom".getBytes(StandardCharsets.ISO_8859_1)),
                cabecera(1_000_000, "free"), caja("moov", mvhd(1000, 5000), pistaVideo()));
        assertThatThrownBy(() -> validador.validar(excedida)).isInstanceOf(ErrorNegocio.class);

        // Tamaño extendido (64 bits) negativo.
        ByteBuffer extendida = ByteBuffer.allocate(16).putInt(1).put(ascii("moov")).putLong(-8);
        byte[] negativa = concatenar(caja("ftyp", "isom".getBytes(StandardCharsets.ISO_8859_1)),
                extendida.array());
        assertThatThrownBy(() -> validador.validar(negativa)).isInstanceOf(ErrorNegocio.class);
    }

    @Test
    @DisplayName("Sin pista de video H.264 o con duración fuera del tope, se rechaza")
    void rechazaSinVideoOMuyLargo() {
        byte[] sinVideo = mp4(caja("moov", mvhd(1000, 5000)));
        byte[] largo = mp4(caja("moov", mvhd(1000, 31_000), pistaVideo()));

        assertThatThrownBy(() -> validador.validar(sinVideo)).isInstanceOf(ErrorNegocio.class);
        assertThatThrownBy(() -> validador.validar(largo)).isInstanceOf(ErrorNegocio.class);
    }

    // ------------------------------------------------------------------ construcción de cajas MP4

    private static byte[] mp4(byte[] moov) {
        return concatenar(caja("ftyp", "isom".getBytes(StandardCharsets.ISO_8859_1)), moov);
    }

    private static byte[] mvhd(int escala, int duracion) {
        // versión 0: versión+banderas, creación, modificación, escala y duración.
        return caja("mvhd", ByteBuffer.allocate(20).putInt(0).putInt(0).putInt(0).putInt(escala).putInt(duracion)
                .array());
    }

    private static byte[] pistaVideo() {
        byte[] hdlr = caja("hdlr", ByteBuffer.allocate(12).putInt(0).putInt(0).put(ascii("vide")).array());
        byte[] avc1 = concatenar(cabecera(16, "avc1"), new byte[8]);
        byte[] stsd = caja("stsd", concatenar(ByteBuffer.allocate(8).putInt(0).putInt(1).array(), avc1));
        return caja("trak", caja("mdia", hdlr, caja("minf", caja("stbl", stsd))));
    }

    private static byte[] caja(String tipo, byte[]... contenido) {
        byte[] cuerpo = concatenar(contenido);
        return concatenar(cabecera(8 + cuerpo.length, tipo), cuerpo);
    }

    private static byte[] cabecera(int tamano, String tipo) {
        return ByteBuffer.allocate(8).putInt(tamano).put(ascii(tipo)).array();
    }

    private static byte[] ascii(String s) {
        return s.getBytes(StandardCharsets.ISO_8859_1);
    }

    private static byte[] concatenar(byte[]... partes) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        for (byte[] p : partes) {
            salida.writeBytes(p);
        }
        return salida.toByteArray();
    }
}
