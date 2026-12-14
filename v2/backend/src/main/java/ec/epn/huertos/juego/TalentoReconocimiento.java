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

/** Talento interno sustentado por una contribución acreditada; se retira si pierde sustento (HU-069). */
@Entity
@Table(name = "talento_reconocimiento")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TalentoReconocimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private Long usuarioId;

    @Column(name = "campana_id", nullable = false, updatable = false)
    private Long campanaId;

    @Column(name = "codigo_talento", nullable = false, updatable = false)
    private String codigoTalento;

    @Column(name = "decision_contribucion_id", nullable = false, updatable = false)
    private Long decisionContribucionId;

    @Column(name = "reconocido_en", nullable = false, updatable = false)
    private Instant reconocidoEn;

    @Column(name = "retirado_en")
    private Instant retiradoEn;

    TalentoReconocimiento(Long usuarioId, Long campanaId, String codigoTalento, Long decisionContribucionId,
                          Instant reconocidoEn) {
        this.usuarioId = usuarioId;
        this.campanaId = campanaId;
        this.codigoTalento = codigoTalento;
        this.decisionContribucionId = decisionContribucionId;
        this.reconocidoEn = reconocidoEn;
    }

    public boolean vigente() {
        return retiradoEn == null;
    }

    void retirar(Instant t) {
        if (retiradoEn == null) {
            retiradoEn = t.isAfter(reconocidoEn) ? t : reconocidoEn.plusMillis(1);
        }
    }
}
