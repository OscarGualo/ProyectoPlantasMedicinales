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

    record ClipValidado(byte[] contenido, int duracionMs, String sha256) {
    }

    String descripcionLimites() {
        return "Clip MP4 con video H.264 de hasta " + (maxDuracionMs / 1000) + " segundos y "
                + (maxBytes / (1024 * 1024)) + " MiB";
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

    /** Recorre las cajas de un nivel; {@code enVideo} indica que la pista actual es de video. */
    private void recorrer(ByteBuffer b, int inicio, int fin, Analisis a, boolean enVideo) {
        int p = inicio;
        while (p + 8 <= fin) {
            long tam = Integer.toUnsignedLong(b.getInt(p));
            int cabecera = 8;
            if (tam == 1 && p + 16 <= fin) {
                tam = b.getLong(p + 8);
                cabecera = 16;
            } else if (tam == 0) {
                tam = fin - p;
            }
            if (tam < cabecera || p + tam > fin) {
                return;
            }
            String tipo = tipo(b, p + 4);
            int cuerpo = p + cabecera;
            int finCaja = (int) (p + tam);
            switch (tipo) {
                case "mvhd" -> a.duracionMs = duracionMvhd(b, cuerpo, finCaja).orElse(null);
                case "trak" -> {
                    boolean video = esPistaVideo(b, cuerpo, finCaja);
                    recorrer(b, cuerpo, finCaja, a, video);
                }
                case "stsd" -> {
                    if (enVideo && cuerpo + 16 <= finCaja) {
                        String formato = tipo(b, cuerpo + 8 + 4);
                        if (formato.equals("avc1") || formato.equals("avc3")) {
                            a.h264 = true;
                        }
                    }
                }
                default -> {
                    if (CONTENEDORES.contains(tipo)) {
                        recorrer(b, cuerpo, finCaja, a, enVideo);
                    }
                }
            }
            p = finCaja;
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
