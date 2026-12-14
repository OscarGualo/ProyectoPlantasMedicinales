package ec.epn.huertos.foro;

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
 * Identidad estable de un tema o una respuesta del foro, con su versión publicada (diccionario, §3.2.7). La
 * comunidad es la de la persona autora: su líder decide la publicación (Parte III, Figura 7).
 */
@Entity
@Table(name = "aporte")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Aporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "comunidad_id", nullable = false, updatable = false)
    private Long comunidadId;

    @Column(name = "autor_id", nullable = false, updatable = false)
    private Long autorId;

    @Column(name = "tema_id", updatable = false)
    private Long temaId;

    @Column(name = "version_publicada_id")
    private Long versionPublicadaId;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @Column(name = "retirado_en")
    private Instant retiradoEn;

    Aporte(Long comunidadId, Long autorId, Long temaId, Instant creadoEn) {
        this.comunidadId = comunidadId;
        this.autorId = autorId;
        this.temaId = temaId;
        this.creadoEn = creadoEn;
    }

    public boolean esRespuesta() {
        return temaId != null;
    }

    /** Publicado y sin retiro vigente. Una respuesta además depende de que su tema siga visible. */
    boolean visible() {
        return versionPublicadaId != null && retiradoEn == null;
    }

    void publicar(Long versionId) {
        this.versionPublicadaId = versionId;
    }

    void retirar(Instant instante) {
        this.retiradoEn = instante;
    }
}
