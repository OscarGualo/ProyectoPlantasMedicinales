package ec.epn.huertos.bodega;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Contratos de la API de bodega (diseño detallado, Parte IV §6.2, M9). */
public final class BodegaDtos {

    private BodegaDtos() {
    }

    /** {@code condiciones}: clave → declarada; solo las que corresponden a la finalidad. */
    public record NuevoEspacio(String codigo, String nombre, String finalidad, String ubicacion,
                               Map<String, Boolean> condiciones, List<String> categorias) {
    }

    public record CondicionVista(String clave, String enunciado, boolean declarada) {
    }

    public record EspacioVista(Long id, String codigo, String nombre, String finalidad, String finalidadEtiqueta,
                               String ubicacion, List<CondicionVista> condiciones, List<String> categorias,
                               List<RecursoVista> recursos) {
    }

    public record NuevoRecurso(String nombre, String categoria, String unidad, Long espacioId) {
    }

    public record Ubicacion(Long espacioId) {
    }

    public record RecursoVista(Long id, String nombre, String categoria, String categoriaEtiqueta, String unidad,
                               Long espacioId, String espacio, BigDecimal existencias, Long loteId,
                               Instant registradoEn) {
    }

    public record SolicitudMovimiento(Long recursoId, String tipo, BigDecimal cantidad, String unidad, String motivo,
                                      String claveEnvio) {
    }

    public record MovimientoVista(Long id, Long recursoId, String tipo, BigDecimal cantidad, String unidad,
                                  String motivo, String autor, Instant confirmadoEn) {
    }

    public record ResultadoMovimiento(MovimientoVista movimiento, BigDecimal existencias, boolean creado) {
    }

    /** {@code estadoCaducidad}: VIGENTE, VENCIDA o null (con MSG-48 en {@code avisoCaducidad}). */
    public record LoteVista(Long id, String referencia, Long recursoId, Long espacioId, String espacio,
                            BigDecimal pesoInicial, String unidad, BigDecimal existencias, LocalDate empaquetadoFecha,
                            LocalDate caducidadFecha, String estadoCaducidad, String avisoCaducidad,
                            ConsultaOrigenLote.OrigenVista origen, Long fichaVersionId) {
    }

    /** Etiqueta del lote: datos del lote y, de solo lectura, la versión de ficha que la respalda (RV2-14). */
    public record EtiquetaVista(LoteVista lote, String huerto, String fichaCodigo, int fichaVersion,
                                String fichaVersionReferencia, String nombreComun, String nombreCientifico,
                                String familia, String usos, String advertencias, String dosificacionEtiqueta,
                                String fuente, String fuenteInstitucion, Integer fuenteAnio, String fuenteUrl, boolean fichaActiva,
                                boolean fichaActualizada) {
    }
}
