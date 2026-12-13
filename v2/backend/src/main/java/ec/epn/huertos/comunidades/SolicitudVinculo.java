package ec.epn.huertos.comunidades;

import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Solicitud de una cuenta para pertenecer a una comunidad (tabla {@code solicitud_vinculo}; HU-043). Mientras
 * está pendiente no concede las facultades de un vínculo activo.
 */
@Entity
@Table(name = "solicitud_vinculo")
@Getter
@NoArgsConstructor
public class SolicitudVinculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "comunidad_id", nullable = false)
    private Long comunidadId;

    @Column(name = "solicitada_en", nullable = false)
    private Instant solicitadaEn;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoSolicitud estado;

    @Column(name = "decidida_por")
    private Long decididaPor;

    @Column(name = "decidida_en")
    private Instant decididaEn;

    private String motivo;

    @Column(name = "integrante_id")
    private Long integranteId;

    SolicitudVinculo(Long usuarioId, Long comunidadId, Instant en) {
        this.usuarioId = usuarioId;
        this.comunidadId = comunidadId;
        this.solicitadaEn = en;
        this.estado = EstadoSolicitud.PENDIENTE;
    }

    void confirmar(Long actor, Instant en, Long integranteId) {
        exigirPendiente();
        this.estado = EstadoSolicitud.CONFIRMADA;
        this.decididaPor = actor;
        this.decididaEn = en;
        this.integranteId = integranteId;
    }

    void rechazar(Long actor, Instant en, String motivo) {
        exigirPendiente();
        this.estado = EstadoSolicitud.RECHAZADA;
        this.decididaPor = actor;
        this.decididaEn = en;
        this.motivo = motivo;
    }

    /** Una decisión tardía sobre una solicitud ya resuelta responde MSG-34 (§7.1). */
    private void exigirPendiente() {
        if (estado != EstadoSolicitud.PENDIENTE) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
    }
}
