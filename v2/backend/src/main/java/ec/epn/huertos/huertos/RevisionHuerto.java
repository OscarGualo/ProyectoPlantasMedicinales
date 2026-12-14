package ec.epn.huertos.huertos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnTransformer;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Versión de la ficha del huerto que gestiona el líder y puede presentar al MSP (diccionario §3.2.2). Es una
 * instantánea inmutable: un cambio de datos crea la revisión siguiente. {@code croquis} y {@code caracteristicas}
 * guardan en JSONB los objetos de valor {@link HuertoDtos.Croquis} y {@link HuertoDtos.Caracteristicas}.
 */
@Entity
@Table(name = "revision_huerto")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RevisionHuerto {

    static final String ORIGEN_V2 = "V2";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "huerto_id", nullable = false)
    private Long huertoId;

    @Column(nullable = false)
    private int numero;

    private String nombre;
    private String descripcion;
    private String provincia;
    private String parroquia;
    private String direccion;
    private BigDecimal latitud;
    private BigDecimal longitud;

    @Column(name = "zona_horaria", nullable = false)
    private String zonaHoraria;

    @Column(name = "superficie_m2")
    private BigDecimal superficieM2;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_huerto")
    private TipoHuerto tipoHuerto;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cerca")
    private TipoCerca tipoCerca;

    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String croquis;

    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String caracteristicas;

    @Column(name = "creada_por")
    private Long creadaPor;

    @Column(name = "creada_en", nullable = false)
    private Instant creadaEn;

    @Column(nullable = false)
    private String origen;

    RevisionHuerto(Long huertoId, int numero, Datos d, Long creadaPor, Instant creadaEn) {
        this.huertoId = huertoId;
        this.numero = numero;
        this.nombre = d.nombre();
        this.descripcion = d.descripcion();
        this.provincia = d.provincia();
        this.parroquia = d.parroquia();
        this.direccion = d.direccion();
        this.latitud = d.latitud();
        this.longitud = d.longitud();
        this.zonaHoraria = d.zonaHoraria();
        this.superficieM2 = d.superficieM2();
        this.tipoHuerto = d.tipoHuerto();
        this.tipoCerca = d.tipoCerca();
        this.croquis = d.croquis();
        this.caracteristicas = d.caracteristicas();
        this.creadaPor = creadaPor;
        this.creadaEn = creadaEn;
        this.origen = ORIGEN_V2;
    }

    /** Datos de la ficha ya normalizados, con los objetos de valor serializados en JSON. */
    record Datos(String nombre, String descripcion, String provincia, String parroquia, String direccion,
                 BigDecimal latitud, BigDecimal longitud, String zonaHoraria, BigDecimal superficieM2,
                 TipoHuerto tipoHuerto, TipoCerca tipoCerca, String croquis, String caracteristicas) {
    }

    Datos datos() {
        return new Datos(nombre, descripcion, provincia, parroquia, direccion, latitud, longitud, zonaHoraria,
                superficieM2, tipoHuerto, tipoCerca, croquis, caracteristicas);
    }

    public boolean tieneCoordenadas() {
        return latitud != null && longitud != null;
    }

    /** Nombre, provincia y parroquia presentes: mínimo para presentar la ficha al MSP. */
    public boolean aptaParaPresentar() {
        return presente(nombre) && presente(provincia) && presente(parroquia);
    }

    private static boolean presente(String s) {
        return s != null && !s.isBlank();
    }
}
