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

import java.time.Instant;

/** Recurso inventariable con su unidad estable (HU-060). */
@Entity
@Table(name = "recurso_bodega")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RecursoBodega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "huerto_id", nullable = false)
    private Long huertoId;

    @Column(name = "espacio_id")
    private Long espacioId;

    @Column(nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categoria categoria;

    @Column(nullable = false, updatable = false)
    private String unidad;

    @Column(name = "registrado_en", nullable = false)
    private Instant registradoEn;

    RecursoBodega(Long huertoId, Long espacioId, String nombre, Categoria categoria, String unidad, Instant t) {
        this.huertoId = huertoId;
        this.espacioId = espacioId;
        this.nombre = nombre;
        this.categoria = categoria;
        this.unidad = unidad;
        this.registradoEn = t;
    }

    public boolean aceptaUnidad(String u) {
        return unidad.equals(u);
    }

    void ubicarEn(Long espacioId) {
        this.espacioId = espacioId;
    }
}
