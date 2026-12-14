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

/** Resultado único de un huerto para una misión de campaña (RV2-16.2). */
@Entity
@Table(name = "hito_huerto")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HitoHuerto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "huerto_id", nullable = false, updatable = false)
    private Long huertoId;

    @Column(name = "mision_campana_id", nullable = false, updatable = false)
    private Long misionCampanaId;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    HitoHuerto(Long huertoId, Long misionCampanaId, Instant creadoEn) {
        this.huertoId = huertoId;
        this.misionCampanaId = misionCampanaId;
        this.creadoEn = creadoEn;
    }
}
