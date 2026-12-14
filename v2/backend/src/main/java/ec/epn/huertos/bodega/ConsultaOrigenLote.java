package ec.epn.huertos.bodega;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Origen de un lote en el ciclo: lo implementa M7, así M9 no depende de M7 (inversión de dependencias, como
 * {@code ConsultaAmbitoHuerto}). Permite consultar el lote con su cosecha de origen (HU-062).
 */
public interface ConsultaOrigenLote {

    Optional<OrigenVista> origen(Long cosechaVersionId, Long empaquetadoVersionId);

    record OrigenVista(Long cosechaActividadId, LocalDate cosechaFecha, String planta, String parteCosechada,
                       Long empaquetadoActividadId) {
    }
}
