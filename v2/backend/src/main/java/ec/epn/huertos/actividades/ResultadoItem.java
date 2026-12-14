package ec.epn.huertos.actividades;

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

import java.time.Instant;

/** Resultado y motivo de un control en una revisión, con autor e instante (RV2-13.2). */
@Entity
@Immutable
@Table(name = "resultado_item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ResultadoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "revision_checklist_id", nullable = false)
    private Long revisionChecklistId;

    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @Column(name = "lista_version_id", nullable = false)
    private Long listaVersionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResultadoControl resultado;

    private String motivo;

    @Column(name = "actor_id", nullable = false)
    private Long actorId;

    @Column(name = "registrado_en", nullable = false)
    private Instant registradoEn;

    ResultadoItem(RevisionChecklist r, ListaChequeoItem item, ResultadoControl resultado, String motivo, Long actor,
                  Instant t) {
        this.revisionChecklistId = r.getId();
        this.itemId = item.getId();
        this.listaVersionId = r.getListaVersionId();
        this.resultado = resultado;
        this.motivo = motivo;
        this.actorId = actor;
        this.registradoEn = t;
    }
}
