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
import java.util.UUID;

/**
 * Envío digital de una revisión exacta del huerto con sus respaldos (HU-047, HU-050). Una subsanación referencia
 * el expediente observado; {@code claveOperacion} permite recuperar el envío ante una respuesta incierta (RV2-09).
 */
@Entity
@Table(name = "expediente_huerto")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExpedienteHuerto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "huerto_id", nullable = false)
    private Long huertoId;

    @Column(name = "revision_huerto_id", nullable = false)
    private Long revisionHuertoId;

    @Column(name = "numero_envio", nullable = false)
    private int numeroEnvio;

    @Column(name = "subsana_expediente_id")
    private Long subsanaExpedienteId;

    @Column(name = "clave_operacion", nullable = false)
    private UUID claveOperacion;

    @Column(name = "enviado_por", nullable = false)
    private Long enviadoPor;

    @Column(name = "asignacion_id", nullable = false)
    private Long asignacionId;

    @Column(name = "enviado_en", nullable = false)
    private Instant enviadoEn;

    ExpedienteHuerto(Long huertoId, Long revisionHuertoId, int numeroEnvio, Long subsanaExpedienteId,
                     UUID claveOperacion, Long enviadoPor, Long asignacionId, Instant enviadoEn) {
        this.huertoId = huertoId;
        this.revisionHuertoId = revisionHuertoId;
        this.numeroEnvio = numeroEnvio;
        this.subsanaExpedienteId = subsanaExpedienteId;
        this.claveOperacion = claveOperacion;
        this.enviadoPor = enviadoPor;
        this.asignacionId = asignacionId;
        this.enviadoEn = enviadoEn;
    }
}
