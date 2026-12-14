package ec.epn.huertos.actividades;

/**
 * Etapas del ciclo agrícola de la V2 (diseño detallado, Parte IV, M7; ERS §4.2). La etapa decide el ámbito del
 * hecho (la preparación es de zona; las demás, de un cultivo), los datos que se piden y la regla lunar.
 */
public enum Etapa {
    PREPARACION("preparación del suelo"),
    SIEMBRA("siembra"),
    CUIDADO("cuidado"),
    BANO_PREVIO("baño previo a la cosecha"),
    COSECHA("cosecha"),
    LIMPIEZA("limpieza"),
    SECADO("secado"),
    EMPAQUETADO("empaquetado");

    private final String etiqueta;

    Etapa(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }

    /** La preparación se registra sobre una zona; las demás etapas, sobre un cultivo. */
    public boolean deZona() {
        return this == PREPARACION;
    }

    /** Etapas posteriores a la cosecha: exigen la cosecha de origen (ERS §4.2). */
    public boolean exigeCosecha() {
        return this == LIMPIEZA || this == SECADO || this == EMPAQUETADO;
    }

    /** Acepta el nombre técnico; vacío o desconocido es MSG-04 sobre «Etapa». */
    public static Etapa desde(String valor) {
        if (valor != null) {
            for (Etapa e : values()) {
                if (e.name().equalsIgnoreCase(valor.trim())) {
                    return e;
                }
            }
        }
        throw ec.epn.huertos.comun.ErrorNegocio.campoObligatorio("Etapa", "etapa");
    }
}
