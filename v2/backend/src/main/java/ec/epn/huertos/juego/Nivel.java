package ec.epn.huertos.juego;

/** Nivel personal de RV2-18.2: se asigna el mayor cuyas condiciones se cumplen. */
public enum Nivel {
    APRENDIZ("Aprendiz", "Nivel inicial de toda persona participante."),
    OFICIAL("Oficial", "Al menos dos tipos de misión acreditados en la campaña."),
    MAESTRO("Maestro", "Los cuatro tipos de misión acreditados y un talento vigente.");

    private final String etiqueta;
    private final String criterio;

    Nivel(String etiqueta, String criterio) {
        this.etiqueta = etiqueta;
        this.criterio = criterio;
    }

    public String etiqueta() {
        return etiqueta;
    }

    public String criterio() {
        return criterio;
    }

    static Nivel de(int tiposAcreditados, boolean talentoVigente) {
        if (tiposAcreditados >= 4 && talentoVigente) {
            return MAESTRO;
        }
        return tiposAcreditados >= 2 ? OFICIAL : APRENDIZ;
    }
}
