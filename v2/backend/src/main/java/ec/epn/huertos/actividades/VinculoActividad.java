package ec.epn.huertos.actividades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** Relación entre la versión de un hecho y la versión exacta de su antecedente en el mismo huerto. */
@Entity
@Table(name = "vinculo_actividad")
@IdClass(VinculoActividad.Clave.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class VinculoActividad {

    /** Preparación usada en una siembra, baño previo de una cosecha y cosecha de origen de una poscosecha. */
    public static final String PREPARACION_DE_SIEMBRA = "PREPARACION_DE_SIEMBRA";
    public static final String BANO_DE_COSECHA = "BANO_DE_COSECHA";
    public static final String COSECHA_DE_ORIGEN = "COSECHA_DE_ORIGEN";

    @Id
    @Column(name = "version_origen_id")
    private Long versionOrigenId;

    @Id
    @Column(name = "version_antecedente_id")
    private Long versionAntecedenteId;

    @Column(name = "huerto_id", nullable = false)
    private Long huertoId;

    @Id
    private String tipo;

    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class Clave implements Serializable {
        private Long versionOrigenId;
        private Long versionAntecedenteId;
        private String tipo;
    }
}
