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

/** Referencia exacta a la revisión de un hecho, su foto, su clip o un control que sustenta el respaldo. */
@Entity
@Immutable
@Table(name = "referencia_evidencia")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReferenciaEvidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "respaldo_version_id", nullable = false)
    private Long respaldoVersionId;

    @Column(nullable = false)
    private int posicion;

    @Column(name = "actividad_version_id", nullable = false)
    private Long actividadVersionId;

    @Column(name = "foto_id")
    private Long fotoId;

    @Column(name = "clip_id")
    private Long clipId;

    @Column(name = "resultado_item_id")
    private Long resultadoItemId;

    @Column(nullable = false)
    private String finalidad;

    ReferenciaEvidencia(Long respaldoVersionId, int posicion, Long actividadVersionId, Long fotoId, Long clipId,
                        Long resultadoItemId, String finalidad) {
        this.respaldoVersionId = respaldoVersionId;
        this.posicion = posicion;
        this.actividadVersionId = actividadVersionId;
        this.fotoId = fotoId;
        this.clipId = clipId;
        this.resultadoItemId = resultadoItemId;
        this.finalidad = finalidad;
    }
}
