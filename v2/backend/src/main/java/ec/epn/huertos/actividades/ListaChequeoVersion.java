package ec.epn.huertos.actividades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** Plantilla de checklist por etapa, práctica y versión (RV2-13.1). Las usadas se conservan para reproducirlas. */
@Entity
@Table(name = "lista_chequeo_version")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ListaChequeoVersion {

    @Id
    private Long id;

    @Column(nullable = false)
    private String etapa;

    @Column(name = "practica_codigo", nullable = false)
    private String practicaCodigo;

    @Column(nullable = false)
    private int numero;

    @Column(name = "vigente_desde", nullable = false)
    private Instant vigenteDesde;

    @Column(name = "vigente_hasta")
    private Instant vigenteHasta;

    boolean vigenteEn(Instant t) {
        return !vigenteDesde.isAfter(t) && (vigenteHasta == null || vigenteHasta.isAfter(t));
    }
}
