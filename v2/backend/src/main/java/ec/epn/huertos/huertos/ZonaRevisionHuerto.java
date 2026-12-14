package ec.epn.huertos.huertos;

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
import org.hibernate.annotations.ColumnTransformer;

import java.io.Serializable;

/**
 * Geometría y datos de una zona tal como se capturaron en una revisión (RV2-04). Una retirada posterior de la zona
 * conserva esta captura, y la escena pública se arma con las zonas de la revisión publicada.
 */
@Entity
@Table(name = "zona_revision_huerto")
@IdClass(ZonaRevisionHuerto.Clave.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ZonaRevisionHuerto {

    @Id
    @Column(name = "revision_huerto_id")
    private Long revisionHuertoId;

    @Id
    @Column(name = "zona_id")
    private Long zonaId;

    @Column(name = "huerto_id", nullable = false)
    private Long huertoId;

    @Column(nullable = false)
    private String codigo;

    private String nombre;

    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false, columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String geometria;

    ZonaRevisionHuerto(Long revisionHuertoId, Zona z) {
        this.revisionHuertoId = revisionHuertoId;
        this.zonaId = z.getId();
        this.huertoId = z.getHuertoId();
        this.codigo = z.getCodigo();
        this.nombre = z.getNombre();
        this.tipo = z.getTipo();
        this.geometria = z.getGeometria();
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class Clave implements Serializable {
        private Long revisionHuertoId;
        private Long zonaId;
    }
}
