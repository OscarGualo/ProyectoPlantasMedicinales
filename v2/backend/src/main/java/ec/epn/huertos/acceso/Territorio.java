package ec.epn.huertos.acceso;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Comprueba si un código territorial cubre una provincia y parroquia (diseño detallado, Parte III §3.2.1). Se
 * compara sin tildes ni mayúsculas. Si el piloto adopta un criterio geográfico más preciso (D-09), solo cambia
 * esta clase.
 */
public final class Territorio {

    public static final String ECUADOR = "EC";

    private Territorio() {
    }

    public static boolean cubre(String codigo, String provincia, String parroquia) {
        if (codigo == null) {
            return false;
        }
        String[] partes = codigo.split("/");
        if (!ECUADOR.equals(partes[0])) {
            return false;
        }
        if (partes.length >= 2 && !igual(partes[1], provincia)) {
            return false;
        }
        return partes.length < 3 || igual(partes[2], parroquia);
    }

    /** Código de la provincia, por ejemplo {@code EC/Pichincha}. */
    public static String deProvincia(String provincia) {
        return ECUADOR + "/" + provincia.trim();
    }

    private static boolean igual(String a, String b) {
        return b != null && normalizar(a).equals(normalizar(b));
    }

    private static String normalizar(String s) {
        return Normalizer.normalize(s.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
