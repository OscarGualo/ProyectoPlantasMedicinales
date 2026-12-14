package ec.epn.huertos.comunidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Comunidad que gestiona uno o más huertos (M2; tabla {@code comunidad}). */
@Entity
@Table(name = "comunidad")
@Getter
@Setter
@NoArgsConstructor
public class Comunidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private String descripcion;

    /** Privado (RN-02): nunca se incluye en respuestas públicas. */
    @Column(name = "contacto_responsable")
    private String contactoResponsable;

    Comunidad(String nombre, String descripcion, String contactoResponsable) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.contactoResponsable = contactoResponsable;
    }
}
