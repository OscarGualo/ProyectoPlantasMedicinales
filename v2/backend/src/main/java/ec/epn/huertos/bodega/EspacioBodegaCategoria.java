package ec.epn.huertos.bodega;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** Categoría que un espacio admite. */
@Entity
@Table(name = "espacio_bodega_categoria")
@IdClass(EspacioBodegaCategoria.Clave.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EspacioBodegaCategoria {

    @Id
    @Column(name = "espacio_id")
    private Long espacioId;

    @Id
    @Enumerated(EnumType.STRING)
    private Categoria categoria;

    EspacioBodegaCategoria(Long espacioId, Categoria categoria) {
        this.espacioId = espacioId;
        this.categoria = categoria;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class Clave implements Serializable {
        private Long espacioId;
        private Categoria categoria;
    }
}
