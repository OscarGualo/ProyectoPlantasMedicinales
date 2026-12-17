package ec.epn.huertos.actividades;

import com.fasterxml.jackson.annotation.JsonRawValue;

import java.time.Instant;
import java.util.List;

/** Solicitudes y vistas del ciclo agrícola por etapas (M7; HU-014 a HU-017, HU-029 a HU-032, HU-055 a HU-082). */
public final class ActividadDtos {

    private ActividadDtos() {
    }

    /**
     * {@code RegistroActividad} (multipart). {@code fechaHecho} es la hora local del huerto ({@code yyyy-MM-ddTHH:mm});
     * {@code datos} es el JSON de la etapa; los antecedentes se indican por actividad y se fijan a su versión vigente.
     */
    public record RegistroActividad(String etapa, Long cultivoId, Long zonaId, String fechaHecho, String descripcion,
                                    String datos, String parteCosechada, Long preparacionId, Long banoId,
                                    Long cosechaId, String claveEnvio) {
    }

    /** Los campos ausentes conservan su valor. Indicar el ID del antecedente fija su versión vigente. */
    public record CorreccionActividad(String fechaHecho, String motivo, Integer versionBase, String descripcion,
                                      String datos, String parteCosechada, String claveEnvio, Long preparacionId,
                                      Long banoId, Long cosechaId) {
        public CorreccionActividad {
        }

        public CorreccionActividad(String fechaHecho, String motivo, Integer versionBase, String descripcion,
                                   String datos, String parteCosechada, String claveEnvio) {
            this(fechaHecho, motivo, versionBase, descripcion, datos, parteCosechada, claveEnvio, null, null, null);
        }
    }

    /**
     * Condición de un hecho con su origen (HU-031 CA-01): {@code CALCULADA} por regla con su versión, o
     * {@code DECLARADA}/{@code OBSERVADA} a partir de los datos del líder.
     */
    public record CondicionVista(String nombre, String resultado, String fase, String codigo, String mensaje,
                                 String origen, String regla, Integer reglaVersion, String criterio, Long fuenteId) {
    }

    public record VinculoVista(Long actividadId, String etapa, String etapaEtiqueta, String fechaHechoLocal,
                               String tipo, int version, boolean vigente) {
    }

    /** Versión vigente de un hecho del ciclo, con su ámbito, datos de etapa, evidencia y condiciones. */
    public record ActividadVista(Long id, Etapa etapa, String etapaEtiqueta, Long huertoId, Long cultivoId,
                                 String planta, Long zonaId, String zona, int version, boolean corregida,
                                 Instant fechaHecho, String fechaHechoLocal, Instant registradaEn, String autor,
                                 String descripcion, @JsonRawValue String datos, String tecnica,
                                 String parteCosechada, Long fotoId, String fotoUrl, boolean fotoPublica,
                                 Long clipId, String clipUrl, Long loteId,
                                 Long listaVersionId, CondicionVista condicionLunar, List<CondicionVista> condiciones,
                                 List<VinculoVista> vinculos) {
    }

    /** Una revisión del historial (HU-017 CA-02): actor, fecha, motivo y respaldo de cada versión. */
    public record RevisionVista(int numero, String fechaHechoLocal, String descripcion, @JsonRawValue String datos,
                                String fotoUrl, String autor, Instant creadaEn, String motivo,
                                CondicionVista condicionLunar) {
    }

    /** Historial de un hecho: la vigente primero. Sin correcciones, {@code mensaje} lleva MSG-23. */
    public record HistorialActividad(ActividadVista actividad, List<RevisionVista> revisiones, String mensaje) {
    }

    /** Hecho en el calendario del huerto (HU-032): fecha local del hecho y fecha de registro diferenciadas. */
    public record HechoVista(Long actividadId, Etapa etapa, String etapaEtiqueta, String fecha,
                             String fechaHechoLocal, Instant registradaEn, Long cultivoId, String planta, Long zonaId,
                             String zona, String condicion) {
    }

    /** Foto de una evidencia (HU-082, HU-055) con su etapa y fecha. */
    public record ComparacionVista(Long actividadId, Long versionId, String etapa, String fechaHechoLocal, String fotoUrl) {
    }

    public record FotoEvidencia(Long actividadId, int version, Etapa etapa, String etapaEtiqueta,
                                String fechaHechoLocal, String planta, String zona, Long fotoId, String fotoUrl,
                                boolean publica) {
    }

    public record SolicitudPublicacionFoto(Boolean publicar) {
    }

    /** Control del checklist con su resultado vigente; {@code origen} distingue cálculo y revisión humana. */
    public record ItemVista(Long itemId, String codigo, String enunciado, String tipoControl, ResultadoControl resultado,
                            String resultadoEtiqueta, String motivo) {
    }

    /** Nota de seguimiento independiente de las versiones del hecho (HU-066 CA-05). */
    public record NotaVista(Long id, String contenido, String autor, Instant creadaEn) {
    }

    public record NuevaNota(String contenido) {
    }

    public record ChecklistVista(Long actividadId, int version, Long listaVersionId, String practica, int listaNumero,
                                 Integer revision, String revisadaPor, Instant revisadaEn, List<ItemVista> items) {
    }

    public record ResultadoSolicitado(String codigo, String resultado, String motivo) {
    }

    /** Revisión del checklist sobre la versión esperada del hecho (RV2-13.2). */
    public record SolicitudChecklist(Integer versionEsperada, List<ResultadoSolicitado> resultados,
                                     Long evidenciaPreviaVersionId) {
        public SolicitudChecklist(Integer versionEsperada, List<ResultadoSolicitado> resultados) {
            this(versionEsperada, resultados, null);
        }
    }
}
