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

/** Solicitud de reconocimiento de la práctica personal de un integrante en un hito (HU-065). */
@Entity
@Immutable
@Table(name = "contribucion")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Contribucion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "progreso_mision_id", nullable = false)
    private Long progresoMisionId;

    @Column(name = "hito_id", nullable = false)
    private Long hitoId;

    @Column(name = "integrante_id", nullable = false)
    private Long integranteId;

    @Column(name = "solicitada_en", nullable = false)
    private Instant solicitadaEn;

    Contribucion(Long progresoMisionId, Long hitoId, Long integranteId, Instant solicitadaEn) {
        this.progresoMisionId = progresoMisionId;
        this.hitoId = hitoId;
        this.integranteId = integranteId;
        this.solicitadaEn = solicitadaEn;
    }
}
