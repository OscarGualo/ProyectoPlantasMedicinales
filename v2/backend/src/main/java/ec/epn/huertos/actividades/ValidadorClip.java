package ec.epn.huertos.actividades;

import ec.epn.huertos.comun.ErrorNegocio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;
import java.util.Set;

/**
 * Valida un clip a partir de su contenido real (diseño detallado §4.8): contenedor MP4 (caja {@code ftyp}), una
 * pista de video H.264 (entrada {@code avc1} o {@code avc3} de {@code stsd} en una pista {@code vide}) y su
 * duración en {@code mvhd}, dentro de los topes configurados. Un archivo no admitido es MSG-04 sobre {@code clip}.
 */
@Component
class ValidadorClip {

    static final String TIPO_MIME = "video/mp4";
    static final String CODEC = "H264";
    private static final Set<String> CONTENEDORES = Set.of("moov", "trak", "mdia", "minf", "stbl");

    private final long maxBytes;
    private final int maxDuracionMs;

    ValidadorClip(@Value("${huertos.clips.max-bytes:5242880}") long maxBytes,
                  @Value("${huertos.clips.max-duracion-ms:30000}") int maxDuracionMs) {
        this.maxBytes = Math.min(maxBytes, 5_242_880);
        this.maxDuracionMs = Math.min(maxDuracionMs, 30_000);
    }

    /** Clip aceptado. Igualdad por contenido; el texto de depuración no expone los bytes del archivo. */
    record ClipValidado(byte[] contenido, int duracionMs, String sha256) {

        @Override
        public boolean equals(Object o) {
            return o instanceof ClipValidado(byte[] otroContenido, int otraDuracion, String otroSha256)
                    && duracionMs == otraDuracion
                    && java.util.Objects.equals(sha256, otroSha256)
                    && java.util.Arrays.equals(contenido, otroContenido);
        }

        @Override
        public int hashCode() {
            return 31 * java.util.Objects.hash(duracionMs, sha256) + java.util.Arrays.hashCode(contenido);
        }

        @Override
        public String toString() {
            return "ClipValidado[bytes=" + (contenido == null ? 0 : contenido.length) + ", duracionMs="
                    + duracionMs + ", sha256=" + sha256 + "]";
        }
    }

    String descripcionLimites() {
        return ec.epn.huertos.comun.LimitesClip.descripcion(maxBytes, maxDuracionMs);
    }

    ClipValidado validar(byte[] datos) {
        if (datos == null || datos.length == 0 || datos.length > maxBytes) {
            throw rechazo();
        }
        ByteBuffer b = ByteBuffer.wrap(datos);
        if (!hayCaja(b, 0, datos.length, "ftyp")) {
            throw rechazo();
        }
        Analisis a = new Analisis();
        recorrer(b, 0, datos.length, a, false);
        if (a.duracionMs == null || a.duracionMs <= 0 || a.duracionMs > maxDuracionMs || !a.h264) {
            throw rechazo();
        }
        return new ClipValidado(datos, a.duracionMs.intValue(), sha256(datos));
    }

    private ErrorNegocio rechazo() {
        return ErrorNegocio.campoObligatorio(descripcionLimites(), "clip");
    }

    private static final class Analisis {
        Long duracionMs;
        boolean h264;
        boolean pistaVideo;
    }

    private static boolean hayCaja(ByteBuffer b, int inicio, int fin, String tipo) {
        int p = inicio;
        while (p + 8 <= fin) {
            long tam = Integer.toUnsignedLong(b.getInt(p));
            if (tipo(b, p + 4).equals(tipo)) {
                return true;
            }
            if (tam < 8 || p + tam > fin) {
                return false;
            }
            p += (int) tam;
        }
        return false;
    }

    /** Caja MP4 delimitada: su tipo, dónde empieza su contenido y dónde termina. */
    private record Caja(String tipo, int cuerpo, int fin) {
    }

    /**
     * Lee la caja que empieza en {@code p}. Admite tamaño extendido (64 bits) y tamaño 0 (hasta el final del nivel).
     * Un tamaño menor que su cabecera o que excede el nivel deja de recorrerlo, sin desbordar los índices.
     */
    private static Optional<Caja> caja(ByteBuffer b, int p, int fin) {
        long tam = Integer.toUnsignedLong(b.getInt(p));
        int cabecera = 8;
        if (tam == 1 && p + 16 <= fin) {
            tam = b.getLong(p + 8);
            cabecera = 16;
        } else if (tam == 0) {
            tam = (long) fin - p;
        }
        if (tam < cabecera || p + tam > fin) {
            return Optional.empty();
        }
        return Optional.of(new Caja(tipo(b, p + 4), p + cabecera, (int) (p + tam)));
    }

    /** Recorre las cajas de un nivel; {@code enVideo} indica que la pista actual es de video. */
    private void recorrer(ByteBuffer b, int inicio, int fin, Analisis a, boolean enVideo) {
        int p = inicio;
        while (p + 8 <= fin) {
            Optional<Caja> leida = caja(b, p, fin);
            if (leida.isEmpty()) {
                return;
            }
            Caja c = leida.get();
            analizar(b, c, a, enVideo);
            p = c.fin();
        }
    }

    private void analizar(ByteBuffer b, Caja c, Analisis a, boolean enVideo) {
        switch (c.tipo()) {
            case "mvhd" -> a.duracionMs = duracionMvhd(b, c.cuerpo(), c.fin()).orElse(null);
            case "trak" -> recorrer(b, c.cuerpo(), c.fin(), a, esPistaVideo(b, c.cuerpo(), c.fin()));
            case String tipo when tipo.equals("stsd") && enVideo && c.cuerpo() + 16 <= c.fin() -> {
                String formato = tipo(b, c.cuerpo() + 8 + 4);
                if (formato.equals("avc1") || formato.equals("avc3")) {
                    a.h264 = true;
                }
            }
            case String tipo when CONTENEDORES.contains(tipo) -> recorrer(b, c.cuerpo(), c.fin(), a, enVideo);
            default -> {
                // Cajas que no aportan a la validación (por ejemplo, mdat o free): se omiten.
            }
        }
    }

    /** ¿La pista ({@code trak}) declara un manejador {@code vide} en {@code mdia/hdlr}? */
    private boolean esPistaVideo(ByteBuffer b, int inicio, int fin) {
        int p = inicio;
        while (p + 8 <= fin) {
            long tam = Integer.toUnsignedLong(b.getInt(p));
            if (tam < 8 || p + tam > fin) {
                return false;
            }
            String tipo = tipo(b, p + 4);
            if (tipo.equals("mdia") && esPistaVideo(b, p + 8, (int) (p + tam))) {
                return true;
            }
            if (tipo.equals("hdlr") && p + 20 <= fin && tipo(b, p + 16).equals("vide")) {
                return true;
            }
            p += (int) tam;
        }
        return false;
    }

    private static Optional<Long> duracionMvhd(ByteBuffer b, int cuerpo, int fin) {
        if (cuerpo + 4 > fin) {
            return Optional.empty();
        }
        int version = b.get(cuerpo) & 0xff;
        long escala;
        long duracion;
        if (version == 1 && cuerpo + 32 <= fin) {
            escala = Integer.toUnsignedLong(b.getInt(cuerpo + 20));
            duracion = b.getLong(cuerpo + 24);
        } else if (cuerpo + 20 <= fin) {
            escala = Integer.toUnsignedLong(b.getInt(cuerpo + 12));
            duracion = Integer.toUnsignedLong(b.getInt(cuerpo + 16));
        } else {
            return Optional.empty();
        }
        return escala == 0 ? Optional.empty() : Optional.of(duracion * 1000 / escala);
    }

    private static String tipo(ByteBuffer b, int p) {
        byte[] t = new byte[4];
        for (int i = 0; i < 4; i++) {
            t[i] = b.get(p + i);
        }
        return new String(t, StandardCharsets.ISO_8859_1);
    }

    private static String sha256(byte[] datos) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(datos));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
