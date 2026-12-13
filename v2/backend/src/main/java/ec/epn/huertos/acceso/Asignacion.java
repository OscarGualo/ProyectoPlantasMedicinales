package ec.epn.huertos.acceso;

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
import java.util.Objects;

/**
 * Permiso concedido a una cuenta para un ámbito y una vigencia (tabla {@code asignacion}; RV2-01). La
 * revocación conserva autoría y motivo; las acciones pasadas mantienen su autor.
 */
@Entity
@Table(name = "asignacion")
@Getter
@NoArgsConstructor
public class Asignacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Permiso permiso;

    @Column(name = "huerto_id")
    private Long huertoId;

    @Column(name = "comunidad_id")
    private Long comunidadId;

    @Column(name = "ambito_territorial")
    private String ambitoTerritorial;

    @Column(nullable = false)
    private String referencia;

    @Column(name = "registrada_por", nullable = false)
    private Long registradaPor;

    @Column(nullable = false)
    private Instant desde;

    private Instant hasta;

    @Column(name = "revocada_en")
    private Instant revocadaEn;

    @Column(name = "revocada_por")
    private Long revocadaPor;

    @Column(name = "motivo_revocacion")
    private String motivoRevocacion;

    public Asignacion(Long usuarioId, Permiso permiso, Ambito ambito, String referencia, Long registradaPor,
                      Instant desde, Instant hasta) {
        this.usuarioId = Objects.requireNonNull(usuarioId);
        this.permiso = Objects.requireNonNull(permiso);
        this.huertoId = ambito.huertoId();
        this.comunidadId = ambito.comunidadId();
        this.ambitoTerritorial = ambito.ambitoTerritorial();
        this.referencia = referencia;
        this.registradaPor = Objects.requireNonNull(registradaPor);
        this.desde = Objects.requireNonNull(desde);
        this.hasta = hasta;
    }

    /** Vigente si ya empezó, no terminó y no fue revocada antes de {@code t}. */
    public boolean vigenteEn(Instant t) {
        return !desde.isAfter(t) && (hasta == null || t.isBefore(hasta))
                && (revocadaEn == null || t.isBefore(revocadaEn));
    }

    public boolean revocada() {
        return revocadaEn != null;
    }

    public Ambito ambito() {
        return new Ambito(huertoId, comunidadId, ambitoTerritorial);
    }

    void revocar(Long actor, String motivo, Instant en) {
        this.revocadaPor = actor;
        this.motivoRevocacion = motivo;
        this.revocadaEn = en;
    }
}
