package ec.epn.huertos.actividades;

/**
 * Etapas del ciclo agrícola de la V2 (diseño detallado, Parte IV, M7). Cada hecho del ciclo pertenece a una
 * etapa: la etapa decide qué datos se piden al registrarlo y qué regla lunar se le aplica.
 */
public enum Etapa {
    PREPARACION,
    SIEMBRA,
    CUIDADO,
    BANO_PREVIO,
    COSECHA,
    LIMPIEZA,
    SECADO,
    EMPAQUETADO
}
