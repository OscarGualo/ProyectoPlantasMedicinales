package ec.epn.huertos.juego;

/**
 * Causa que recibe {@link ServicioPuntaje#recalcular} (diseño detallado, §4.13). Las cuatro últimas son las causas
 * públicas de RV2-17.6 y su nombre se guarda en {@code ajuste_puntaje.causa_publica}; la interfaz muestra la
 * etiqueta. {@code RESPALDO_CONFIRMADO} solo cambia el tablero privado (RV2-17.2) y no se guarda como causa pública.
 */
public enum CausaAjuste {
    RESPALDO_CONFIRMADO(false),
    RESPALDO_VERIFICADO(true),
    EVIDENCIA_CORREGIDA(true),
    RESPALDO_OBSERVADO_MSP(true),
    VERIFICACION_REVOCADA_MSP(true);

    private final boolean publica;

    CausaAjuste(boolean publica) {
        this.publica = publica;
    }

    /** Valor de {@code causa_publica}: el nombre de la causa si es pública; si no, nulo. */
    public String causaPublica() {
        return publica ? name() : null;
    }

    /** Causa de una decisión del MSP sobre un expediente de hito. */
    static CausaAjuste deDecision(String tipoDecision) {
        return switch (tipoDecision) {
            case "VERIFICADA" -> RESPALDO_VERIFICADO;
            case "OBSERVADA" -> RESPALDO_OBSERVADO_MSP;
            case "REVOCADA" -> VERIFICACION_REVOCADA_MSP;
            default -> throw new IllegalArgumentException(tipoDecision);
        };
    }
}
