package ec.epn.huertos.huertos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Formula;

import java.math.BigDecimal;
import java.time.ZoneId;

/**
 * Identidad estable del huerto. Los datos que revisa el MSP viven en {@link RevisionHuerto}; aquí se conserva solo
 * la copia de la revisión vigente que leen otros módulos (nombre, territorio y hora local), escrita por
 * {@link ServicioFichaHuerto} en la misma transacción que crea la revisión.
 */
@Entity
@Table(name = "huerto")
@Getter
@Setter(AccessLevel.PACKAGE)
@NoArgsConstructor
public class Huerto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Comunidad dueña (M2). Solo el identificador: M3 no depende de M2. */
    @Column(name = "comunidad_id", nullable = false)
    private Long comunidadId;

    /** Identidad histórica del líder de V1; la facultad vigente se lee de las asignaciones (RV2-01). */
    @Column(name = "lider_id", nullable = false)
    private Long liderId;

    private String nombre;
    private String provincia;
    private String parroquia;
    private BigDecimal latitud;
    private BigDecimal longitud;

    @Column(name = "zona_horaria", nullable = false)
    private String zonaHoraria = "America/Guayaquil";

    /** Condición común de las vistas públicas (RV2-03.1), leída de la vista {@code huerto_publico}. */
    @Formula("(EXISTS (SELECT 1 FROM huerto_publico hp WHERE hp.huerto_id = id))")
    private boolean publicado;

    public boolean tieneCoordenadas() {
        return latitud != null && longitud != null;
    }

    public ZoneId zona() {
        return ZoneId.of(zonaHoraria);
    }

    /** Copia los datos de la revisión que pasa a ser vigente. */
    void aplicar(RevisionHuerto r) {
        nombre = r.getNombre();
        provincia = r.getProvincia();
        parroquia = r.getParroquia();
        latitud = r.getLatitud();
        longitud = r.getLongitud();
        zonaHoraria = r.getZonaHoraria();
    }
}
