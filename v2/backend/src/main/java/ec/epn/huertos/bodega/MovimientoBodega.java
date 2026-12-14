package ec.epn.huertos.bodega;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Entrada o salida confirmada; las existencias se derivan de estos registros (RV2-15). */
@Entity
@Immutable
@Table(name = "movimiento_bodega")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MovimientoBodega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recurso_id", nullable = false)
    private Long recursoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMovimiento tipo;

    @Column(nullable = false)
    private BigDecimal cantidad;

    @Column(nullable = false)
    private String unidad;

    @Column(nullable = false)
    private String motivo;

    @Column(name = "clave_envio", nullable = false)
    private UUID claveEnvio;

    @Column(name = "huella_envio", nullable = false)
    private String huellaEnvio;

    @Column(name = "autor_id", nullable = false)
    private Long autorId;

    @Column(name = "confirmado_en", nullable = false)
    private Instant confirmadoEn;

    MovimientoBodega(Long recursoId, TipoMovimiento tipo, BigDecimal cantidad, String unidad, String motivo,
                     UUID clave, String huella, Long autorId, Instant t) {
        this.recursoId = recursoId;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.unidad = unidad;
        this.motivo = motivo;
        this.claveEnvio = clave;
        this.huellaEnvio = huella;
        this.autorId = autorId;
        this.confirmadoEn = t;
    }

    public BigDecimal cantidadConSigno() {
        return tipo == TipoMovimiento.ENTRADA ? cantidad : cantidad.negate();
    }
}
