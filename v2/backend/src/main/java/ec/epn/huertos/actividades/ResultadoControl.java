package ec.epn.huertos.actividades;

/** Resultado de un control del checklist (RV2-13.2): no cumple y no aplica exigen motivo (MSG-54). */
public enum ResultadoControl {
    CUMPLE("cumple"),
    NO_CUMPLE("no cumple"),
    PENDIENTE("pendiente"),
    NO_APLICA("no aplica");

    private final String etiqueta;

    ResultadoControl(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }

    public boolean exigeMotivo() {
        return this == NO_CUMPLE || this == NO_APLICA;
    }
}
