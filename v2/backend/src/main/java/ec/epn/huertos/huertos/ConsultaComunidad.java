package ec.epn.huertos.huertos;

import java.util.Optional;

/**
 * Datos de la comunidad que muestra la ficha del huerto. La implementa M2 (comunidades), que sí puede depender
 * de M3; así M3 no depende de M2 y no se forma un ciclo (diseño detallado, Parte IV, Figura 3).
 */
public interface ConsultaComunidad {

    Optional<DatosComunidad> datos(Long comunidadId);

    /** {@code contactoResponsable} es privado (RN-02): solo para vistas de gestión. */
    record DatosComunidad(Long id, String nombre, String contactoResponsable) {
    }
}
