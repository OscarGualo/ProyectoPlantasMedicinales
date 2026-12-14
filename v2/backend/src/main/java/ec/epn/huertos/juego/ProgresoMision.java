package ec.epn.huertos.juego;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.util.UUID;

/** Participación de una cuenta en una misión para un huerto (HU-034, HU-064). */
@Entity
@Table(name = "progreso_mision")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProgresoMision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private Long usuarioId;

    @Column(name = "mision_campana_id", nullable = false, updatable = false)
    private Long misionCampanaId;

    @Column(name = "huerto_id", nullable = false, updatable = false)
    private Long huertoId;

    @Column(name = "iniciada_en", nullable = false, updatable = false)
    private Instant iniciadaEn;

    @Column(name = "actividad_educativa_completada_en")
    private Instant actividadEducativaCompletadaEn;

    ProgresoMision(Long usuarioId, Long misionCampanaId, Long huertoId, Instant iniciadaEn) {
        this.usuarioId = usuarioId;
        this.misionCampanaId = misionCampanaId;
        this.huertoId = huertoId;
        this.iniciadaEn = iniciadaEn;
    }

    void completarActividadEducativa(Instant t) {
        if (actividadEducativaCompletadaEn == null) {
            actividadEducativaCompletadaEn = t;
        }
    }
}
