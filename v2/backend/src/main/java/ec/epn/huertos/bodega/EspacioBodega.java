package ec.epn.huertos.bodega;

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
import org.hibernate.annotations.ColumnTransformer;

/** Lugar del huerto donde se almacenan recursos o se realiza un proceso declarado (HU-033). */
@Entity
@Table(name = "espacio_bodega")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EspacioBodega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "huerto_id", nullable = false)
    private Long huertoId;

    @Column(nullable = false)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FinalidadEspacio finalidad;

    @Column(nullable = false)
    private String ubicacion;

    @Column(name = "condiciones_declaradas", columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String condicionesDeclaradas;

    EspacioBodega(Long huertoId, String codigo, String nombre, FinalidadEspacio finalidad, String ubicacion,
                  String condiciones) {
        this.huertoId = huertoId;
        this.codigo = codigo;
        this.nombre = nombre;
        this.finalidad = finalidad;
        this.ubicacion = ubicacion;
        this.condicionesDeclaradas = condiciones;
    }
}
