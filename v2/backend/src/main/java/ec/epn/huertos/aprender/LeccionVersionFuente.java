package ec.epn.huertos.aprender;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** Fuente acreditada en una edición de lección, con el pasaje pertinente. */
@Entity
@Table(name = "leccion_version_fuente")
@IdClass(LeccionVersionFuente.Clave.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LeccionVersionFuente {

    @Id
    @Column(name = "leccion_version_id")
    private Long leccionVersionId;

    @Id
    @Column(name = "fuente_id")
    private Long fuenteId;

    private String localizador;

    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class Clave implements Serializable {
        private Long leccionVersionId;
        private Long fuenteId;
    }
}
