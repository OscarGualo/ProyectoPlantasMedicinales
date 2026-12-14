package ec.epn.huertos.aprender;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** Edición de una lección; la misión de campaña fija la versión que utilizó (F7). */
@Entity
@Table(name = "leccion_version")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LeccionVersion {

    @Id
    private Long id;

    @Column(name = "leccion_id", nullable = false)
    private Long leccionId;

    @Column(nullable = false)
    private int numero;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String contenido;

    @Column(name = "creada_por", nullable = false)
    private Long creadaPor;

    @Column(name = "creada_en", nullable = false)
    private Instant creadaEn;
}
