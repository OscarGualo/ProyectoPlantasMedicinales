package ec.epn.huertos.aprender;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Referencia institucional o bibliográfica consultable desde el producto (diccionario §3.2.3, RV2-06). */
@Entity
@Table(name = "fuente")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Fuente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    private String institucion;
    private Short anio;
    private String localizador;
    private String url;

    public Fuente(String titulo, String institucion, Short anio, String localizador, String url) {
        this.titulo = titulo;
        this.institucion = institucion;
        this.anio = anio;
        this.localizador = localizador;
        this.url = url;
    }
}
