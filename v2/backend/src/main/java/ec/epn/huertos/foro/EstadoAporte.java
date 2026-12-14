package ec.epn.huertos.foro;

/**
 * Estado de una versión del foro (diseño detallado, Parte IV §4.13). Se deriva de la última {@code decision_foro}
 * de la versión; no se guarda. Lo consulta el autor (RF-152).
 */
public enum EstadoAporte {
    PENDIENTE,
    PUBLICADA,
    RECHAZADA,
    RETIRADA;

    static EstadoAporte de(DecisionForo ultima) {
        if (ultima == null) {
            return PENDIENTE;
        }
        return switch (ultima.getTipo()) {
            case APROBADA -> PUBLICADA;
            case RECHAZADA -> RECHAZADA;
            case RETIRADA -> RETIRADA;
        };
    }
}
