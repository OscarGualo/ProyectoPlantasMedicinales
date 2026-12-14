package ec.epn.huertos.actividades;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/** Video complementario de una versión exacta del hecho (HU-057, RF-058; diseño detallado §4.8). */
@Entity
@Immutable
@Table(name = "clip")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Clip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "actividad_version_id", nullable = false)
    private Long actividadVersionId;

    @Basic(fetch = FetchType.LAZY)
    @Column(nullable = false)
    private byte[] contenido;

    @Column(name = "tipo_mime", nullable = false)
    private String tipoMime;

    @Column(name = "codec_video", nullable = false)
    private String codecVideo;

    @Column(name = "tamano_bytes", nullable = false)
    private int tamanoBytes;

    @Column(name = "duracion_ms", nullable = false)
    private int duracionMs;

    @Column(nullable = false, length = 64)
    private String sha256;

    @Column(name = "subido_por", nullable = false)
    private Long subidoPor;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    Clip(Long versionId, ValidadorClip.ClipValidado c, Long subidoPor, Instant t) {
        this.actividadVersionId = versionId;
        this.contenido = c.contenido();
        this.tipoMime = ValidadorClip.TIPO_MIME;
        this.codecVideo = ValidadorClip.CODEC;
        this.tamanoBytes = c.contenido().length;
        this.duracionMs = c.duracionMs();
        this.sha256 = c.sha256();
        this.subidoPor = subidoPor;
        this.creadoEn = t;
    }
}
