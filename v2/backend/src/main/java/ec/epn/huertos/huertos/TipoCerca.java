package ec.epn.huertos.huertos;

/** Tipo de cerca registrada (RV2-04): las opciones que ya ofrecía la interfaz de V1. */
public enum TipoCerca {
    CERCA_VIVA("Cerca viva"),
    MALLA("Malla"),
    MADERA("Madera"),
    SIN_CERCA("Sin cerca");

    private final String etiqueta;

    TipoCerca(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }
}
