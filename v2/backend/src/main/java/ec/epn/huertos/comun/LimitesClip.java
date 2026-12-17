package ec.epn.huertos.comun;

/** Mensaje compartido entre el límite del servidor HTTP y el validador de clips. */
public final class LimitesClip {

    private LimitesClip() {
    }

    public static String descripcion(long maxBytes, int maxDuracionMs) {
        return "Clip MP4 con video H.264 de hasta " + (Math.min(maxDuracionMs, 30_000) / 1000)
                + " segundos y " + (Math.min(maxBytes, 5_242_880) / (1024 * 1024)) + " MiB";
    }
}
