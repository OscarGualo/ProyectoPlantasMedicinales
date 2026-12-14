package ec.epn.huertos.huertos;

import com.fasterxml.jackson.annotation.JsonRawValue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Solicitudes y respuestas del módulo huertos. Las públicas nunca incluyen datos privados (RN-02). */
public final class HuertoDtos {

    private HuertoDtos() {
    }

    /** Objeto de valor guardado en {@code revision_huerto.caracteristicas} (diseño detallado §4.13). */
    public record Caracteristicas(String tipoSuelo, String fuenteAgua, String tecnicaRiego, String tipoAbono) {
    }

    /**
     * Objeto de valor guardado en {@code revision_huerto.croquis}: la plantilla del croquis de referencia (por
     * ejemplo «en tierra: camellones»). Las partes se capturan normalizadas en {@code zona_revision_huerto}.
     */
    public record Croquis(String plantilla) {
    }

    /**
     * Parte ubicable del croquis (HU-025). {@code codigo} identifica la zona dentro del huerto; (x, y) es el centro
     * en metros sobre el plano del croquis, {@code ancho} se mide en x y {@code largo} en y.
     */
    public record ParteSolicitud(String codigo, String nombre, String tipo, BigDecimal x, BigDecimal y,
                                 BigDecimal ancho, BigDecimal largo, BigDecimal alto) {
    }

    /**
     * {@code DatosFicha}: cambio de la ficha sobre la revisión {@code revisionEsperada}. Si {@code partes} es nulo
     * la distribución no cambia; si viene, reemplaza la configuración de zonas.
     */
    public record DatosFicha(Integer revisionEsperada, String nombre, String descripcion, String provincia,
                             String parroquia, String direccion, BigDecimal latitud, BigDecimal longitud,
                             BigDecimal superficieM2, String tipoHuerto, String tipoCerca, String plantilla,
                             String tipoSuelo, String fuenteAgua, String tecnicaRiego, String tipoAbono,
                             List<ParteSolicitud> partes) {
    }

    public record FotoExpediente(Long fotoId, String finalidad) {
    }

    /** {@code EnvioFicha}: envío de la revisión vigente con sus respaldos (HU-047, HU-050). */
    public record EnvioFicha(Integer revisionEsperada, List<FotoExpediente> fotos, Long subsanaExpedienteId,
                             UUID claveOperacion) {
    }

    public record SolicitudPublicacion(Integer revisionEsperada) {
    }

    public record ExpedienteEnviado(Long expedienteId, int revision, int numeroEnvio, Instant enviadoEn,
                                    Long subsanaExpedienteId, EstadoFicha estado) {
    }

    /**
     * Vista de gestión para el líder: la revisión vigente, su estado derivado y la observación del MSP por
     * subsanar (MSG-33). Incluye el contacto del responsable (privado). {@code publicacionRetirada} avisa que la
     * operación que la devuelve retiró el huerto de las vistas públicas (RV2-03.2).
     */
    public record HuertoGestion(Long id, int revision, EstadoFicha estado, boolean publicado,
                                boolean publicacionRetirada, String observacion, Long expedienteObservadoId,
                                String nombre, String descripcion, String provincia, String parroquia,
                                String direccion, BigDecimal latitud, BigDecimal longitud, String zonaHoraria,
                                BigDecimal superficieM2, TipoHuerto tipoHuerto, TipoCerca tipoCerca,
                                String plantilla, String tipoSuelo, String fuenteAgua, String tecnicaRiego,
                                String tipoAbono, Long comunidadId, String comunidad, String contactoResponsable) {
    }

    /** Zona con su geometría para la escena 3D y los formularios de cultivo. */
    public record ZonaVista(Long id, String codigo, String nombre, String tipo,
                            @JsonRawValue String geometria) {

        public static ZonaVista de(Zona z) {
            return new ZonaVista(z.getId(), z.getCodigo(), z.getNombre(), z.getTipo(), z.getGeometria());
        }

        public static ZonaVista de(ZonaRevisionHuerto z) {
            return new ZonaVista(z.getZonaId(), z.getCodigo(), z.getNombre(), z.getTipo(), z.getGeometria());
        }
    }

    /**
     * Revisión publicada de un huerto, para las vistas públicas (M6). Los tipos llegan con su etiqueta legible.
     * Nunca incluye el contacto del responsable.
     */
    public record RevisionPublicada(Long huertoId, Long comunidadId, int revision, String nombre, String descripcion,
                                    String provincia, String parroquia, String direccion, BigDecimal latitud,
                                    BigDecimal longitud, String zonaHoraria, BigDecimal superficieM2,
                                    String tipoHuerto, String plantilla, String tipoCerca, String tipoSuelo,
                                    String fuenteAgua, String tecnicaRiego, String tipoAbono,
                                    List<ZonaVista> zonas) {
    }
}
