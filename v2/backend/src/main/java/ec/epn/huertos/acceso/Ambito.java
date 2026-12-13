package ec.epn.huertos.acceso;

/**
 * Ámbito de una facultad: exactamente uno entre huerto, comunidad y código territorial (diseño detallado,
 * Parte IV §4.13). El código territorial tiene la forma {@code EC}, {@code EC/<provincia>} o
 * {@code EC/<provincia>/<parroquia>}.
 */
public record Ambito(Long huertoId, Long comunidadId, String ambitoTerritorial) {

    public Ambito {
        int definidos = (huertoId != null ? 1 : 0) + (comunidadId != null ? 1 : 0)
                + (ambitoTerritorial != null ? 1 : 0);
        if (definidos != 1) {
            throw new IllegalArgumentException("Un ámbito identifica exactamente un huerto, comunidad o territorio");
        }
    }

    public static Ambito huerto(Long id) {
        return new Ambito(id, null, null);
    }

    public static Ambito comunidad(Long id) {
        return new Ambito(null, id, null);
    }

    public static Ambito territorio(String codigo) {
        return new Ambito(null, null, codigo);
    }
}
