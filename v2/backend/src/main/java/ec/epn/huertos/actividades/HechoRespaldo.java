package ec.epn.huertos.actividades;

import java.time.Instant;
import java.util.List;

/**
 * Datos de la versión vigente de un hecho que usa la regla de una misión (M10, RV2-17.1): la etapa, el instante, la
 * foto, el resultado lunar, los controles del checklist y los antecedentes. M10 lo lee para formar el respaldo de un
 * hito sin depender de las entidades del ciclo.
 */
public record HechoRespaldo(Long actividadId, Long huertoId, Long cultivoId, Long zonaId, String etapa,
                            Long versionId, int versionNumero, Instant fechaHecho, Long fotoId, Long clipId,
                            String lunar, List<Control> controles, List<Antecedente> antecedentes, Long loteId,
                            Evidencia evidenciaPrevia) {

    /** Control del checklist con su resultado vigente; {@code resultadoItemId} es nulo si nadie lo revisó aún. */
    public record Control(String codigo, String enunciado, String resultado, Long resultadoItemId) {
    }

    /** Vínculo con un hecho anterior (preparación de la siembra, cosecha de origen…) y si sigue vigente. */
    public record Antecedente(String tipo, Long actividadId, Long versionId, boolean vigente) {
    }

    /** Otra evidencia con foto del mismo cultivo, anterior al hecho (comparación de avance). */
    public record Evidencia(Long actividadId, Long versionId, Long fotoId, Instant fechaHecho) {
    }
}
