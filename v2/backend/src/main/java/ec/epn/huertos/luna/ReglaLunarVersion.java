package ec.epn.huertos.luna;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** Convención documentada de una regla lunar con su fuente y versión (RV2-12.4). */
@Entity
@Table(name = "regla_lunar_version")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReglaLunarVersion {

    @Id
    private Long id;

    @Column(nullable = false)
    private String codigo;

    @Column(nullable = false)
    private int version;

    @Column(nullable = false)
    private String etapa;

    @Column(name = "fuente_id", nullable = false)
    private Long fuenteId;

    @Column(nullable = false)
    private String criterio;

    @Column(name = "vigente_desde", nullable = false)
    private Instant vigenteDesde;
}
