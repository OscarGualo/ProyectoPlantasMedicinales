package ec.epn.huertos.juego;

/** Estado visible de un hito en el tablero del huerto (RV2-17.2 y RV2-17.5). */
public enum Situacion {
    SIN_RESPALDO("Sin respaldo"),
    PENDIENTE_REVISION("Pendiente de revisión del líder"),
    INCUMPLIDO("Condición incumplida"),
    REPORTADO("Reportado, pendiente de verificación del MSP"),
    VERIFICADO("Verificado por el MSP"),
    OBSERVADO("Observado por el MSP"),
    REVOCADO("Verificación revocada por el MSP");

    private final String etiqueta;

    Situacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }
}
