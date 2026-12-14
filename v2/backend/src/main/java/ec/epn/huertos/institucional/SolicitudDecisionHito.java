package ec.epn.huertos.institucional;

/**
 * Decisión del MSP sobre un expediente de hito (diseño detallado, §4.13). {@code decisionPreviaId} es la última
 * decisión del expediente que vio el representante (nula si no tenía ninguna): si ya cambió, MSG-34.
 */
public record SolicitudDecisionHito(Long expedienteHitoId, TipoDecisionHito tipo, String motivo,
                                    Long decisionPreviaId) {
}
