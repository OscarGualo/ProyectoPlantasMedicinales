package ec.epn.huertos.actividades;

import ec.epn.huertos.actividades.ActividadDtos.HechoVista;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Lo que el juego necesita del ciclo para formar y revisar los respaldos de un hito: revisiones vigentes de los
 * hechos y resultado del checklist (diseño detallado, Figura 3: «ServicioPuntaje ..> ConsultaRespaldos : respaldos y
 * checklist»). Solo expone lecturas (principio de segregación de interfaces). La implementa
 * {@link ServicioActividades}.
 */
public interface ConsultaRespaldos {

    /** Revisión vigente de cada hecho del cultivo, de la más reciente a la más antigua. */
    List<ActividadVersion> revisionesVigentes(Long cultivoId);

    /** Datos de la revisión vigente del hecho que usa la regla de una misión, con su checklist. */
    Optional<HechoRespaldo> hechoParaRespaldo(Long actividadId);

    /** Revisiones pedidas con su hecho, etapa, instante y número. */
    Map<Long, RevisionHecho> revisiones(Collection<Long> actividadVersionIds);

    /** Todas las revisiones del hecho. */
    List<Long> revisionesDe(Long actividadId);

    /** Resultado (CUMPLE, NO_CUMPLE…) de cada resultado de control pedido. */
    Map<Long, String> resultadosControl(Collection<Long> resultadoItemIds);

    /** Hechos vigentes del huerto en el período (candidatos para completar un hito). */
    List<HechoVista> calendarioHechos(Long huertoId, LocalDate desde, LocalDate hasta);

    record RevisionHecho(Long versionId, Long actividadId, String etapa, Instant fechaHecho, int numero,
                         Long cultivoId, String planta, String zona) {
    }
}
