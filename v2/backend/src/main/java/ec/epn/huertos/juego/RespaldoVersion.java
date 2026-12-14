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

/** Conjunto determinante de un respaldo con su condición calculada; solo se inserta (RV2-17.1). */
@Entity
@Immutable
@Table(name = "respaldo_version")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RespaldoVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hito_id", nullable = false)
    private Long hitoId;

    @Column(name = "respaldo_id", nullable = false)
    private Long respaldoId;

    @Column(nullable = false)
    private int numero;

    @Column(name = "hecho_completitud_id", nullable = false)
    private Long hechoCompletitudId;

    @Column(name = "huella_determinante", nullable = false)
    private String huellaDeterminante;

    @Column(name = "condicion_calculada", nullable = false)
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private CondicionRespaldo condicionCalculada;

    @Column(name = "detalle_condicion")
    private String detalleCondicion;

    @Column(name = "creada_en", nullable = false)
    private Instant creadaEn;

    RespaldoVersion(Respaldo r, int numero, Long hechoCompletitudId, String huella, CondicionRespaldo condicion,
                    String detalle, Instant creadaEn) {
        this.hitoId = r.getHitoId();
        this.respaldoId = r.getId();
        this.numero = numero;
        this.hechoCompletitudId = hechoCompletitudId;
        this.huellaDeterminante = huella;
        this.condicionCalculada = condicion;
        this.detalleCondicion = detalle;
        this.creadaEn = creadaEn;
    }
}
