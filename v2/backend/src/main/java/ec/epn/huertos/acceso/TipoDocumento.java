package ec.epn.huertos.acceso;

/** Los tres textos que la persona acepta por separado al registrarse (RV2-02, RT-V2-02). */
public enum TipoDocumento {
    TERMINOS("los términos de uso"),
    DATOS_PERSONALES("el tratamiento de datos personales"),
    REGLAS_FORO("las reglas del foro");

    private final String nombre;

    TipoDocumento(String nombre) {
        this.nombre = nombre;
    }

    /** Nombre visible en MSG-30 y MSG-45. */
    public String nombre() {
        return nombre;
    }
}
