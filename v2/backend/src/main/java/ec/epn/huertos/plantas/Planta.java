package ec.epn.huertos.plantas;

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
import lombok.Setter;

/**
 * Especie del catálogo vinculada a un huerto (D-10, RV2-06). Copia el contenido de la versión seleccionada para
 * conservarla aunque el catálogo cambie; el líder solo gestiona su foto. No tiene estado de crecimiento: el estado
 * pertenece a cada cultivo (RN-03).
 */
@Entity
@Table(name = "planta")
@Getter
@Setter
@NoArgsConstructor
public class Planta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "huerto_id", nullable = false, updatable = false)
    private Long huertoId;

    @Column(name = "catalogo_codigo")
    private String catalogoCodigo;

    /** Versión de la ficha del catálogo que seleccionó el líder; sin ella, registro heredado sin procedencia. */
    @Column(name = "ficha_version_id")
    private Long fichaVersionId;

    @Column(name = "nombre_comun", nullable = false)
    private String nombreComun;

    @Column(name = "nombre_cientifico")
    private String nombreCientifico;

    @Column
    private String familia;

    @Column(nullable = false)
    private String fuente;

    @Column(name = "otros_nombres")
    private String otrosNombres;

    private String descripcion;
    private String altitud;
    private String distribucion;
    private String ciclo;

    @Enumerated(EnumType.STRING)
    private Clasificacion clasificacion;

    private String usos;

    /** Vínculo con procedencia institucional: se publica y admite cultivos nuevos (HU-006 CA-04). */
    public boolean conProcedencia() {
        return fichaVersionId != null;
    }

    @Column(name = "foto_id")
    private Long fotoId;
}
