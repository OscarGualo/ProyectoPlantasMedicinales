package ec.epn.huertos.huertos;

/** Tipo de huerto de la configuración (RV2-04; diseño detallado §4.13). */
public enum TipoHuerto {
    TIERRA("En tierra"),
    VERTICAL("Vertical"),
    COLGANTE("Colgante"),
    RECIPIENTES("En recipientes");

    private final String etiqueta;

    TipoHuerto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }
}
