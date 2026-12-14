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

import java.time.Instant;

/**
 * Confirmación del líder que hace pública una revisión validada (RV2-03.1). Las FK compuestas aseguran que la
 * validación pertenece a un expediente de esa misma revisión. Solo {@link ServicioVisibilidadPublica} la abre o la
 * cierra.
 */
@Entity
@Table(name = "publicacion_huerto")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PublicacionHuerto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "huerto_id", nullable = false)
    private Long huertoId;

    @Column(name = "revision_huerto_id", nullable = false)
    private Long revisionHuertoId;

    @Column(name = "expediente_huerto_id", nullable = false)
    private Long expedienteHuertoId;

    @Column(name = "validacion_id", nullable = false)
    private Long validacionId;

    @Column(name = "confirmada_por", nullable = false)
    private Long confirmadaPor;

    @Column(name = "confirmada_en", nullable = false)
    private Instant confirmadaEn;

    @Column(name = "retirada_en")
    private Instant retiradaEn;

    @Enumerated(EnumType.STRING)
    @Column(name = "causa_retiro")
    private CausaRetiro causaRetiro;

    PublicacionHuerto(RevisionHuerto r, Long expedienteId, Long validacionId, Long liderId, Instant t) {
        this.huertoId = r.getHuertoId();
        this.revisionHuertoId = r.getId();
        this.expedienteHuertoId = expedienteId;
        this.validacionId = validacionId;
        this.confirmadaPor = liderId;
        this.confirmadaEn = t;
    }

    public boolean estaAbierta() {
        return retiradaEn == null;
    }

    void retirar(CausaRetiro causa, Instant t) {
        this.retiradaEn = t;
        this.causaRetiro = causa;
    }
}
