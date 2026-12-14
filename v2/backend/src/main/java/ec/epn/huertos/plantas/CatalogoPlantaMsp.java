package ec.epn.huertos.plantas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Raíz de una ficha del catálogo del MSP: el código y el estado de selección. El contenido vive en
 * {@link FichaCatalogoVersion}; las columnas de V4 se conservan como origen de la migración (diccionario §3.1).
 */
@Entity
@Table(name = "catalogo_planta_msp")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CatalogoPlantaMsp {

    @Id
    private String codigo;

    @Column(name = "nombre_comun", nullable = false)
    private String nombreComun;

    @Column(nullable = false)
    private String fuente;

    @Column(nullable = false)
    private String version;

    @Column(nullable = false)
    private boolean activo;

    CatalogoPlantaMsp(String codigo, String nombreComun, String fuente, String version) {
        this.codigo = codigo;
        this.nombreComun = nombreComun;
        this.fuente = fuente.length() > 300 ? fuente.substring(0, 300) : fuente;
        this.version = version;
        this.activo = true;
    }

    /** RF-107: deja de admitir nuevas selecciones; los vínculos existentes se conservan. */
    void desactivar() {
        this.activo = false;
    }
}
