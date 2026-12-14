package ec.epn.huertos.huertos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnTransformer;

/**
 * Parte identificable de la estructura del huerto; sus zonas forman la escena 3D (AD-04). En V2 el líder las
 * configura (HU-025): cada cambio queda capturado en {@link ZonaRevisionHuerto} y una zona retirada conserva su
 * identidad para las referencias históricas de cultivos y actividades.
 */
@Entity
@Table(name = "zona")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Zona {

    public static final String CULTIVO = "CULTIVO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "huerto_id", nullable = false)
    private Long huertoId;

    @Column(nullable = false)
    private String codigo;

    private String nombre;

    /** CULTIVO, CAMINO, CERCA o BODEGA. */
    @Column(nullable = false)
    private String tipo;

    /** JSON {x, z, ancho, largo, alto} en metros, tal como está en la base. */
    @Column(nullable = false, columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String geometria;

    @Column(nullable = false)
    private boolean activa = true;

    Zona(Long huertoId, String codigo) {
        this.huertoId = huertoId;
        this.codigo = codigo;
    }

    public boolean admiteCultivo() {
        return activa && CULTIVO.equals(tipo);
    }

    void configurar(String nombre, String tipo, String geometria) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.geometria = geometria;
        this.activa = true;
    }

    void retirar() {
        this.activa = false;
    }
}
