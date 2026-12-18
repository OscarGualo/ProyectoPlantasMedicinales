package ec.epn.huertos.actividades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Control de una plantilla. {@code AUTOMATICO} lo calcula el servidor; {@code HUMANO} lo marca el líder. El prefijo
 * del código (FOTO_, LUNA_, FECHA_, DATOS_) indica de qué depende: una corrección deja pendiente el afectado.
 */
@Entity
@Table(name = "lista_chequeo_item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ListaChequeoItem {

    public static final String TIPO_AUTOMATICO = "AUTOMATICO";

    @Id
    private Long id;

    @Column(name = "lista_version_id", nullable = false)
    private Long listaVersionId;

    @Column(nullable = false)
    private String codigo;

    @Column(nullable = false)
    private String enunciado;

    @Column(name = "tipo_control", nullable = false)
    private String tipoControl;

    @Column(nullable = false)
    private int orden;

    public boolean automatico() {
        return TIPO_AUTOMATICO.equals(tipoControl);
    }
}
