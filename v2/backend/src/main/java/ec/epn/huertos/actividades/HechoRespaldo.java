package ec.epn.huertos.actividades;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/** Datos del ciclo que usa la regla de una misión, con las revisiones exactas de los hechos relacionados. */
public record HechoRespaldo(Long actividadId, Long huertoId, Long cultivoId, Long zonaId, String etapa,
                            Long versionId, int versionNumero, Instant fechaHecho, Long fotoId, Long clipId,
                            String lunar, List<Control> controles, List<Antecedente> antecedentes, Long loteId,
                            Evidencia evidenciaPrevia, Map<String, Object> datos, String parteCosechada,
                            List<HechoRelacionado> relacionados) {

    /** Control del checklist con su resultado vigente; el identificador es nulo si todavía no se revisó. */
    public record Control(String codigo, String enunciado, String resultado, Long resultadoItemId) {
    }

    public record Antecedente(String tipo, Long actividadId, Long versionId, boolean vigente) {
    }

    public record Evidencia(Long actividadId, Long versionId, Long fotoId, Long clipId, Instant fechaHecho) {
    }

    public record HechoRelacionado(Long actividadId, Long versionId, String etapa, Instant fechaHecho, Long fotoId,
                                   Long clipId, String lunar, List<Control> controles, List<Antecedente> antecedentes,
                                   Map<String, Object> datos, String parteCosechada) {
    }
}
