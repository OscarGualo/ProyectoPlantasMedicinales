package ec.epn.huertos.bodega;

/** Categorías de recursos de bodega (Definición del proyecto y RV2-15). */
public enum Categoria {
    HERRAMIENTA("Herramienta"), IMPLEMENTO("Implemento"), SEMILLA("Semilla"), ESTACA("Estaca"),
    ESQUEJE("Esqueje"), PLANTULA("Plántula"), ABONO("Abono"), LOTE_EMPACADO("Lote empacado");

    private final String etiqueta;

    Categoria(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }
}
