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

/** Explica una variación de puntaje de un ámbito; no es el saldo del ranking (RV2-17.6). */
@Entity
@Immutable
@Table(name = "ajuste_puntaje")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AjustePuntaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hito_id", nullable = false)
    private Long hitoId;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(nullable = false)
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private AmbitoPuntaje ambito;

    @Column(name = "puntos_antes", nullable = false)
    private int puntosAntes;

    @Column(name = "puntos_despues", nullable = false)
    private int puntosDespues;

    @Column(name = "respaldo_version_id")
    private Long respaldoVersionId;

    @Column(name = "decision_hito_id")
    private Long decisionHitoId;

    @Column(name = "causa_publica")
    private String causaPublica;

    @Column(name = "motivo_privado")
    private String motivoPrivado;

    @Column(name = "actor_id", nullable = false)
    private Long actorId;

    @Column(name = "operacion_id", nullable = false)
    private UUID operacionId;

    @Column(name = "registrado_en", nullable = false)
    private Instant registradoEn;

    AjustePuntaje(Long hitoId, Long usuarioId, AmbitoPuntaje ambito, int antes, int despues, Long respaldoVersionId,
                  Long decisionHitoId, String causaPublica, String motivoPrivado, Long actorId, UUID operacionId,
                  Instant registradoEn) {
        this.hitoId = hitoId;
        this.usuarioId = usuarioId;
        this.ambito = ambito;
        this.puntosAntes = antes;
        this.puntosDespues = despues;
        this.respaldoVersionId = respaldoVersionId;
        this.decisionHitoId = decisionHitoId;
        this.causaPublica = causaPublica;
        this.motivoPrivado = motivoPrivado;
        this.actorId = actorId;
        this.operacionId = operacionId;
        this.registradoEn = registradoEn;
    }
}
