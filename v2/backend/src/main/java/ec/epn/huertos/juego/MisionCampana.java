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

/** Misión de una campaña con su lección, criterios versionados y recompensas (D-06). */
@Entity
@Immutable
@Table(name = "mision_campana")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MisionCampana {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campana_id", nullable = false)
    private Long campanaId;

    @Column(nullable = false)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "leccion_version_id", nullable = false)
    private Long leccionVersionId;

    @Column(nullable = false, columnDefinition = "jsonb")
    @org.hibernate.annotations.ColumnTransformer(write = "?::jsonb")
    private String criterios;

    @Column(name = "puntos_huerto", nullable = false)
    private int puntosHuerto;

    @Column(name = "puntos_personales", nullable = false)
    private int puntosPersonales;
}
