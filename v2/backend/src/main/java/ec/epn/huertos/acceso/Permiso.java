package ec.epn.huertos.acceso;

/**
 * Facultades que se conceden mediante una {@link Asignacion} (diseño detallado, Parte III §3.2.1; RV2-01).
 * Cada permiso admite un tipo de ámbito: territorial, comunidad o huerto.
 */
public enum Permiso {
    /** Registrar una comunidad y su primer huerto (HU-023). Ámbito territorial. */
    ALTA_COMUNIDAD,
    /** Gestionar la comunidad o el huerto, su ficha y sus envíos a revisión. Ámbito de comunidad o de huerto. */
    LIDERAZGO,
    /** Consultar expedientes, decidir sobre huertos e hitos y autorizar o revocar líderes. Ámbito territorial. */
    REVISION_MSP,
    /** Gestionar las fichas institucionales del catálogo (RV2-06). Ámbito territorial. */
    CATALOGO_MSP,
    /** Retirar aportes publicados del foro (RV2-20.4). Ámbito territorial o de comunidad. */
    MODERACION
}
