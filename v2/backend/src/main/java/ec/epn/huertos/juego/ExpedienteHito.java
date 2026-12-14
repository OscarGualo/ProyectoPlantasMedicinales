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

/** Revisión de un hito sometida al MSP con los respaldos que incluye (RV2-17.3). */
@Entity
@Immutable
@Table(name = "expediente_hito")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExpedienteHito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hito_id", nullable = false)
    private Long hitoId;

    @Column(nullable = false)
    private int numero;

    @Column(name = "enviado_por", nullable = false)
    private Long enviadoPor;

    @Column(name = "enviado_en", nullable = false)
    private Instant enviadoEn;

    ExpedienteHito(Long hitoId, int numero, Long enviadoPor, Instant enviadoEn) {
        this.hitoId = hitoId;
        this.numero = numero;
        this.enviadoPor = enviadoPor;
        this.enviadoEn = enviadoEn;
    }
}
