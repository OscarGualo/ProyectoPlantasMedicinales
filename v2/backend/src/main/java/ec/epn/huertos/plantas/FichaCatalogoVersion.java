package ec.epn.huertos.plantas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Contenido autorizado de una ficha en una versión (RV2-06). Inmutable: una actualización institucional crea la
 * versión siguiente y las plantas y lotes conservan la que usaron (HU-084).
 */
@Entity
@Table(name = "ficha_catalogo_version")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FichaCatalogoVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "catalogo_codigo", nullable = false)
    private String catalogoCodigo;

    @Column(nullable = false)
    private int numero;

    @Column(name = "version_referencia", nullable = false)
    private String versionReferencia;

    @Column(name = "fuente_id", nullable = false)
    private Long fuenteId;

    @Column(name = "nombre_comun", nullable = false)
    private String nombreComun;

    @Column(name = "nombre_cientifico")
    private String nombreCientifico;

    private String familia;

    @Column(name = "otros_nombres")
    private String otrosNombres;

    private String altitud;
    private String distribucion;
    private String ciclo;
    private String clasificacion;
    private String descripcion;
    private String usos;
    private String advertencias;

    @Column(name = "dosificacion_etiqueta")
    private String dosificacionEtiqueta;

    @Column(name = "referencia_contenido")
    private String referenciaContenido;

    @Column(name = "creada_por")
    private Long creadaPor;

    @Column(name = "creada_en", nullable = false)
    private Instant creadaEn;

    FichaCatalogoVersion(String codigo, int numero, Long fuenteId, CatalogoDtos.Contenido c, Long creadaPor,
                         Instant creadaEn) {
        this.catalogoCodigo = codigo;
        this.numero = numero;
        this.fuenteId = fuenteId;
        this.versionReferencia = c.versionReferencia();
        this.nombreComun = c.nombreComun();
        this.nombreCientifico = c.nombreCientifico();
        this.familia = c.familia();
        this.otrosNombres = c.otrosNombres();
        this.altitud = c.altitud();
        this.distribucion = c.distribucion();
        this.ciclo = c.ciclo();
        this.clasificacion = c.clasificacion();
        this.descripcion = c.descripcion();
        this.usos = c.usos();
        this.advertencias = c.advertencias();
        this.dosificacionEtiqueta = c.dosificacionEtiqueta();
        this.referenciaContenido = c.referenciaContenido();
        this.creadaPor = creadaPor;
        this.creadaEn = creadaEn;
    }

    /** La etiqueta de un lote solo usa advertencias y dosificación con su localizador en la fuente (F6). */
    public boolean tieneProcedenciaParaEtiqueta() {
        return referenciaContenido != null && !referenciaContenido.isBlank();
    }
}
