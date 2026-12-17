package ec.epn.huertos.actividades;

/**
 * Se publica al registrar o corregir un hecho, revisar su checklist o adjuntarle un clip. M10 lo
 * escucha dentro de la misma transacción para revisar los respaldos que dependen del hecho (RV2-17.4).
 */
public record HechoActualizado(Long actividadId, Long huertoId, Long cultivoId, Long actorId, String motivo) {
}
