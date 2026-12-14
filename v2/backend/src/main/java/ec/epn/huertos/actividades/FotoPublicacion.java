package ec.epn.huertos.actividades;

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

/** Permiso del líder para mostrar en la galería pública la foto de una versión vigente (HU-056, RV2-07.1). */
@Entity
@Table(name = "foto_publicacion")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FotoPublicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "actividad_version_id", nullable = false)
    private Long actividadVersionId;

    @Column(name = "foto_id", nullable = false)
    private Long fotoId;

    @Column(name = "autorizada_por", nullable = false)
    private Long autorizadaPor;

    @Column(name = "autorizada_en", nullable = false)
    private Instant autorizadaEn;

    @Column(name = "retirada_en")
    private Instant retiradaEn;

    FotoPublicacion(Long versionId, Long fotoId, Long liderId, Instant t) {
        this.actividadVersionId = versionId;
        this.fotoId = fotoId;
        this.autorizadaPor = liderId;
        this.autorizadaEn = t;
    }

    void retirar(Instant t) {
        this.retiradaEn = t;
    }
}
