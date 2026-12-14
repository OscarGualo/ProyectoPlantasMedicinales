package ec.epn.huertos.bodega;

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

import java.math.BigDecimal;
import java.time.LocalDate;

/** Lote empacado: su origen y la versión de ficha que respalda la etiqueta quedan fijos (HU-081, RV2-14). */
@Entity
@Immutable
@Table(name = "lote")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Lote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "huerto_id", nullable = false)
    private Long huertoId;

    @Column(name = "recurso_id", nullable = false)
    private Long recursoId;

    @Column(nullable = false)
    private String referencia;

    @Column(name = "empaquetado_version_id", nullable = false)
    private Long empaquetadoVersionId;

    @Column(name = "cosecha_version_id", nullable = false)
    private Long cosechaVersionId;

    @Column(name = "ficha_version_id", nullable = false)
    private Long fichaVersionId;

    @Column(name = "peso_inicial", nullable = false)
    private BigDecimal pesoInicial;

    @Column(name = "empaquetado_fecha", nullable = false)
    private LocalDate empaquetadoFecha;

    @Column(name = "caducidad_fecha")
    private LocalDate caducidadFecha;

    Lote(Long huertoId, Long recursoId, String referencia, Long empaquetadoVersionId, Long cosechaVersionId,
         Long fichaVersionId, BigDecimal pesoInicial, LocalDate empaquetadoFecha, LocalDate caducidadFecha) {
        this.huertoId = huertoId;
        this.recursoId = recursoId;
        this.referencia = referencia;
        this.empaquetadoVersionId = empaquetadoVersionId;
        this.cosechaVersionId = cosechaVersionId;
        this.fichaVersionId = fichaVersionId;
        this.pesoInicial = pesoInicial;
        this.empaquetadoFecha = empaquetadoFecha;
        this.caducidadFecha = caducidadFecha;
    }
}
