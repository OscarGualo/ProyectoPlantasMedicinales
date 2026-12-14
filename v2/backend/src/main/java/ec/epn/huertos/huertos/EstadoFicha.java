package ec.epn.huertos.huertos;

/**
 * Estado de la ficha para su líder (ERS §4.1). No se guarda: se deriva de la revisión vigente, de su último
 * expediente y decisión, y de la publicación abierta.
 */
public enum EstadoFicha {
    BORRADOR,
    EN_REVISION,
    OBSERVADO,
    VALIDADO,
    PUBLICADO,
    REVOCADO
}
