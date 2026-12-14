package ec.epn.huertos.institucional;

/**
 * Evento de dominio: el MSP revocó la validación vigente de un huerto. M3 lo escucha de forma síncrona y cierra la
 * publicación en la misma transacción (RV2-03.2), sin que M4 dependa de M3.
 */
public record ValidacionHuertoRevocada(Long huertoId, Long revocacionId) {
}
