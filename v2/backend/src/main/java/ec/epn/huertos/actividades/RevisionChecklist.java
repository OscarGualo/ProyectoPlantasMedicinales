package ec.epn.huertos.actividades;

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

/** Revisión de los controles sobre una versión concreta del hecho (RV2-13.2). Solo se inserta. */
@Entity
@Immutable
@Table(name = "revision_checklist")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RevisionChecklist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "actividad_version_id", nullable = false)
    private Long actividadVersionId;

    @Column(name = "lista_version_id", nullable = false)
    private Long listaVersionId;

    @Column(nullable = false)
    private int numero;

    @Column(name = "revisada_por", nullable = false)
    private Long revisadaPor;

    @Column(name = "evidencia_previa_version_id")
    private Long evidenciaPreviaVersionId;

    @Column(name = "revisada_en", nullable = false)
    private Instant revisadaEn;

    RevisionChecklist(Long versionId, Long listaVersionId, int numero, Long revisadaPor, Instant t,
                      Long evidenciaPreviaVersionId) {
        this.actividadVersionId = versionId;
        this.listaVersionId = listaVersionId;
        this.numero = numero;
        this.revisadaPor = revisadaPor;
        this.revisadaEn = t;
        this.evidenciaPreviaVersionId = evidenciaPreviaVersionId;
    }
}
