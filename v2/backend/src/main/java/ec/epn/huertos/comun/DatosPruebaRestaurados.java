package ec.epn.huertos.comun;

/**
 * Evento del perfil e2e: los datos de prueba se restauraron y los estados en memoria deben olvidarse.
 *
 * @param guion recurso SQL que se ejecutó, para identificar qué conjunto de datos quedó vigente
 */
public record DatosPruebaRestaurados(String guion) {
}
