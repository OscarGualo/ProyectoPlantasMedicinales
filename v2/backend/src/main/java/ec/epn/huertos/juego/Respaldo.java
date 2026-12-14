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

/** Alternativa de evidencia de un hito; sus versiones forman el historial (RV2-17.1). */
@Entity
@Immutable
@Table(name = "respaldo")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Respaldo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hito_id", nullable = false)
    private Long hitoId;

    @Column(name = "creado_por", nullable = false)
    private Long creadoPor;

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    Respaldo(Long hitoId, Long creadoPor, Instant creadoEn) {
        this.hitoId = hitoId;
        this.creadoPor = creadoPor;
        this.creadoEn = creadoEn;
    }
}
