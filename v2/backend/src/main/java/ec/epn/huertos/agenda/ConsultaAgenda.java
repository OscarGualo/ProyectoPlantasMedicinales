package ec.epn.huertos.agenda;

import java.util.Collection;
import java.util.List;

/** Lectura de la agenda para los avisos: labores vigentes de los huertos indicados (diseño detallado, Figura 20). */
public interface ConsultaAgenda {

    /** Labores con fecha prevista igual o posterior al día local de su huerto. */
    List<LaborPlanificada> laboresVigentes(Collection<Long> huertoIds);
}
