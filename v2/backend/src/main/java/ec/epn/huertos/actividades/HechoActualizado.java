package ec.epn.huertos.actividades;

/**
 * Se publica cuando una corrección crea otra versión del hecho o cuando cambia la revisión de su checklist. M10 lo
 * escucha dentro de la misma transacción para revisar los respaldos que dependen del hecho (RV2-17.4).
 */
public record HechoActualizado(Long actividadId, Long huertoId, Long actorId, String motivo) {
}
