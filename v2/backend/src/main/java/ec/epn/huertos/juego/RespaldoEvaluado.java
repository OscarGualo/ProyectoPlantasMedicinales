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

/** Versión exacta de un respaldo incluida en un expediente de hito. */
@Entity
@Immutable
@Table(name = "respaldo_evaluado")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RespaldoEvaluado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "expediente_hito_id", nullable = false)
    private Long expedienteHitoId;

    @Column(name = "respaldo_version_id", nullable = false)
    private Long respaldoVersionId;

    @Column(name = "hito_id", nullable = false)
    private Long hitoId;

    RespaldoEvaluado(Long expedienteHitoId, Long respaldoVersionId, Long hitoId) {
        this.expedienteHitoId = expedienteHitoId;
        this.respaldoVersionId = respaldoVersionId;
        this.hitoId = hitoId;
    }
}
