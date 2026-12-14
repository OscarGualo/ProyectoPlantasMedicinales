package ec.epn.huertos.juego;

/**
 * Estado de una contribución personal (RV2-18.1; diseño detallado, §4.13). Se deriva: PENDIENTE si la contribución
 * no tiene decisión; si no, el estado resultante de su última decisión (que nunca es PENDIENTE).
 */
public enum EstadoContribucion {
    PENDIENTE, CONFIRMADA, RECHAZADA, RETIRADA;

    static EstadoContribucion de(DecisionContribucion ultima) {
        return ultima == null ? PENDIENTE : ultima.getEstadoResultante();
    }
}
