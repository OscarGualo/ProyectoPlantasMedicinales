package ec.epn.huertos.institucional;

import java.time.Instant;

/**
 * Evento que publica {@link ServicioRevisionInstitucional#decidirHito} al registrar una decisión sobre un expediente
 * de hito (diseño detallado, Figura 3 y Figura 31). M10 lo escucha y recalcula el hito, sin que M4 dependa de M10.
 * {@code resultado} es el nombre de {@link TipoDecisionHito}.
 */
public record DecisionHitoRegistrada(Long hitoId, Long expedienteId, String resultado, Instant decididaEn) {
}
