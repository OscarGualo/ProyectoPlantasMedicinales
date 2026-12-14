package ec.epn.huertos.actividades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.Immutable;

/**
 * Complemento de una versión de actividad (tabla {@code actividad_detalle_version}): ámbito exacto, zona horaria,
 * lista de chequeo asignada, parte cosechada y datos propios de la etapa en JSONB. Se inserta con la versión.
 */
@Entity
@Immutable
@Table(name = "actividad_detalle_version")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DetalleEtapa {

    static final String ORIGEN_V2 = "V2";

    @Id
    @Column(name = "actividad_version_id")
    private Long actividadVersionId;

    @Column(name = "huerto_id", nullable = false)
    private Long huertoId;

    @Column(name = "cultivo_id")
    private Long cultivoId;

    @Column(name = "zona_id")
    private Long zonaId;

    @Column(name = "zona_horaria", nullable = false)
    private String zonaHoraria;

    @Column(name = "lista_version_id")
    private Long listaVersionId;

    @Column(name = "parte_cosechada")
    private String parteCosechada;

    @Column(name = "datos_etapa", nullable = false, columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String datosEtapa;

    @Column(nullable = false)
    private String origen;

    DetalleEtapa(Long versionId, Long huertoId, Long cultivoId, Long zonaId, String zonaHoraria, Long listaVersionId,
                 String parteCosechada, String datosEtapa) {
        this.actividadVersionId = versionId;
        this.huertoId = huertoId;
        this.cultivoId = cultivoId;
        this.zonaId = zonaId;
        this.zonaHoraria = zonaHoraria;
        this.listaVersionId = listaVersionId;
        this.parteCosechada = parteCosechada;
        this.datosEtapa = datosEtapa;
        this.origen = ORIGEN_V2;
    }
}
