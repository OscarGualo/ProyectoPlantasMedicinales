package ec.epn.huertos.juego;

import java.time.Instant;
import java.util.List;

/** Contrato HTTP de M10: campaña, tablero del huerto, progreso personal y ranking público. */
public final class JuegoDtos {

    private JuegoDtos() {
    }

    // ---------------------------------------------------------------- campaña y misiones

    /** Período con extremos locales (Ecuador continental): el fin es el último día incluido. */
    public record CampanaVista(Long id, String codigo, String nombre, String reglaVersion, String inicio, String fin,
                               boolean vigente) {
    }

    public record PreguntaVista(String enunciado, List<String> opciones) {
    }

    /** {@code leccionVersionId}: versión de la lección de M5 que abre la misión (Aprender la sirve). */
    public record MisionVista(Long id, String codigo, String nombre, int orden, String etapa, String proposito,
                              List<String> requisitos, Long leccionVersionId, int puntosHuerto, int puntosPersonales,
                              String talento, PreguntaVista pregunta) {
    }

    public record CampanaPublica(CampanaVista campana, List<MisionVista> misiones) {
    }

    // ---------------------------------------------------------------- tablero del huerto (líder)

    public record RespaldoVista(Long id, int version, String condicion, String detalle, boolean confirmada,
                                String verificacion, String motivoMsp, Long actividadId, String etapa,
                                String fechaHecho, int versionHecho, boolean confirmable) {
    }

    public record HechoCandidato(Long actividadId, String fecha, String detalle, boolean usado) {
    }

    public record ContribucionVista(Long id, String persona, String estado, Instant solicitadaEn,
                                    boolean actividadCompletada, String motivo, boolean talentoVigente) {
    }

    public record MisionTablero(MisionVista mision, Long hitoId, String situacion, String situacionEtiqueta,
                                int puntosPrivados, int puntosPublicos, String mensaje, String siguientePaso,
                                List<RespaldoVista> respaldos, List<HechoCandidato> candidatos,
                                List<ContribucionVista> contribuciones) {
    }

    /**
     * Ajuste con el detalle privado (HU-087): solo para quien gestiona el huerto o para la propia persona.
     * {@code causaPublica} es el nombre de {@link CausaAjuste} o nulo.
     */
    public record AjusteVista(Long id, String mision, String ambito, String persona, int antes, int despues,
                              int variacion, String causaPublica, String motivoPrivado, String actor,
                              Instant registradoEn, Integer versionRespaldo) {
    }

    public record TableroVista(Long huertoId, CampanaVista campana, int puntosPrivados, int puntosPublicos,
                               boolean publicado, List<MisionTablero> misiones, List<AjusteVista> historial) {
    }

    public record NuevoRespaldo(Long misionId, Long actividadId) {
    }

    public record ResultadoConfirmacion(boolean creada, String mensaje, TableroVista tablero) {
    }

    public record DecisionContribucionSolicitud(String estado, String motivo) {
    }

    // ---------------------------------------------------------------- progreso personal

    public record HuertoOpcion(Long id, String nombre) {
    }

    /** {@code hitoId}: hito del huerto al que se puede pedir la atribución; nulo si aún no existe. */
    public record MisionProgreso(MisionVista mision, boolean iniciada, Instant iniciadaEn,
                                 boolean actividadCompletada, Long hitoId, String contribucion,
                                 String motivo, boolean acreditada, String siguientePaso) {
    }

    public record TalentoVista(String codigo, String nombre, String mision, String criterio, boolean vigente,
                               Instant reconocidoEn, Instant retiradoEn) {
    }

    public record RecompensaVista(String mision, int puntos, String criterio, boolean vigente, Instant desde,
                                  String motivoRetiro) {
    }

    public record ProgresoVista(List<HuertoOpcion> huertos, Long huertoId, CampanaVista campana, String nivel,
                                String nivelEtiqueta, String criterioNivel, int puntos, int tiposAcreditados,
                                List<MisionProgreso> misiones, List<RecompensaVista> recompensas,
                                List<TalentoVista> talentos, List<AjusteVista> historial) {
    }

    public record SolicitudHuerto(Long huertoId) {
    }

    /**
     * Respuesta a la pregunta de la lección (§4.13): las opciones elegidas, por su texto. {@code huertoId} identifica
     * el progreso, que es por persona, misión y huerto (HU-034 CA-02).
     */
    public record Respuesta(Long huertoId, List<String> opcionesElegidas) {
    }

    /** §4.13: {@code leccionId} identifica la lección de la misión por su versión, para volver a leerla. */
    public record Retroalimentacion(boolean correcta, String explicacion, Long leccionId) {
    }

    // ---------------------------------------------------------------- ranking público

    /** Resumen público de un ajuste (RV2-17.6): {@code causa} es el nombre de {@link CausaAjuste}. */
    public record AjustePublico(String mision, String causa, Instant instante, String regla, int antes, int despues,
                                int variacion) {
    }

    /** Fila del ranking de huertos (diseño detallado, Figura 17: posición, huerto y puntos). */
    public record FilaRanking(int posicion, Long huertoId, String huerto, String comunidad, int puntos,
                              List<AjustePublico> ajustes) {
    }

    public record FilaComunidad(int posicion, Long comunidadId, String nombre, int puntos, String mejorHuerto) {
    }

    public record RankingVista(CampanaVista campana, String criterio, String criterioComunidades,
                               List<FilaRanking> huertos, List<FilaComunidad> comunidades) {
    }
}
