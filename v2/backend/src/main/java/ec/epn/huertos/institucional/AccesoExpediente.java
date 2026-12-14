package ec.epn.huertos.institucional;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** Consulta restringida de un expediente por un representante (RF-036, RC-I2-16). */
@Entity
@Table(name = "acceso_expediente")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccesoExpediente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "expediente_huerto_id", nullable = false)
    private Long expedienteHuertoId;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "asignacion_id", nullable = false)
    private Long asignacionId;

    @Column(name = "accedido_en", nullable = false)
    private Instant accedidoEn;

    AccesoExpediente(Long expedienteHuertoId, Long usuarioId, Long asignacionId, Instant accedidoEn) {
        this.expedienteHuertoId = expedienteHuertoId;
        this.usuarioId = usuarioId;
        this.asignacionId = asignacionId;
        this.accedidoEn = accedidoEn;
    }
}
