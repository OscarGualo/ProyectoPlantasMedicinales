package ec.epn.huertos.institucional;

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

/** Foto de respaldo presentada con un expediente; habilita su consulta institucional en el ámbito del huerto. */
@Entity
@Table(name = "expediente_huerto_foto")
@IdClass(ExpedienteHuertoFoto.Clave.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class ExpedienteHuertoFoto {

    @Id
    @Column(name = "expediente_huerto_id")
    private Long expedienteHuertoId;

    @Id
    @Column(name = "foto_id")
    private Long fotoId;

    @Column(nullable = false)
    private String finalidad;

    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class Clave implements Serializable {
        private Long expedienteHuertoId;
        private Long fotoId;
    }
}
