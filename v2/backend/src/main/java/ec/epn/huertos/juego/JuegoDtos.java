package ec.epn.huertos.juego;

import java.time.Instant;
import java.util.List;

/** Contrato HTTP de M10: campaña, tablero del huerto, progreso personal, ranking y bandeja de hitos del MSP. */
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

    public record MisionVista(Long id, String codigo, String nombre, int orden, String etapa, String proposito,
                              List<String> requisitos, String leccionCodigo, String leccionTitulo, int puntosHuerto,
                              int puntosPersonales, String talento, PreguntaVista pregunta) {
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

    /** Ajuste con el detalle privado (HU-087): solo para quien gestiona el huerto o para la propia persona. */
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

    public record MisionProgreso(MisionVista mision, boolean iniciada, Instant iniciadaEn,
                                 boolean actividadCompletada, boolean hitoDisponible, String contribucion,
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

    public record Respuesta(Long huertoId, Integer opcion) {
    }

    public record Retroalimentacion(boolean correcta, String explicacion, String referencia,
                                    boolean actividadCompletada) {
    }

    // ---------------------------------------------------------------- ranking público

    public record AjustePublico(String mision, String causa, Instant instante, String regla, int antes, int despues,
                                int variacion) {
    }

    public record FilaHuerto(int posicion, Long huertoId, String nombre, String comunidad, int puntos,
                             List<AjustePublico> ajustes) {
    }

    public record FilaComunidad(int posicion, Long comunidadId, String nombre, int puntos, String mejorHuerto) {
    }

    public record RankingVista(CampanaVista campana, String criterio, String criterioComunidades,
                               List<FilaHuerto> huertos, List<FilaComunidad> comunidades) {
    }

    // ---------------------------------------------------------------- revisión del MSP

    public record ReferenciaVista(int posicion, String finalidad, Long actividadVersionId, boolean conFoto,
                                  String resultado) {
    }

    public record RespaldoEvaluadoVista(Long respaldoId, int version, String condicion, String etapa,
                                        String fechaHecho, int versionHecho, List<ReferenciaVista> referencias) {
    }

    public record ExpedienteVista(Long id, int numero, Long hitoId, Long huertoId, String huerto, String mision,
                                  int puntos, String regla, String enviadoPor, Instant enviadoEn, boolean vigente,
                                  String estado, String motivo, String decididaPor, Instant decididaEn,
                                  List<RespaldoEvaluadoVista> respaldos) {
    }

    public record SolicitudDecisionHito(String tipo, String motivo) {
    }
}
