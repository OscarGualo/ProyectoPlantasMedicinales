package ec.epn.huertos.aprender;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Identidad estable de una lección a través de sus versiones; {@code disponible} controla su publicación. */
@Entity
@Table(name = "leccion")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Leccion {

    @Id
    private Long id;

    @Column(nullable = false)
    private String codigo;

    @Column(nullable = false)
    private boolean disponible;
}
