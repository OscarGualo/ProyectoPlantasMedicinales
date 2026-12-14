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

/** Período y versión de regla con que se acreditan las misiones (RV2-16.1). */
@Entity
@Immutable
@Table(name = "campana")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Campana {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "regla_version", nullable = false)
    private String reglaVersion;

    @Column(nullable = false)
    private Instant inicio;

    /** Extremo excluido. */
    @Column(nullable = false)
    private Instant fin;

    public boolean incluye(Instant t) {
        return !t.isBefore(inicio) && t.isBefore(fin);
    }
}
