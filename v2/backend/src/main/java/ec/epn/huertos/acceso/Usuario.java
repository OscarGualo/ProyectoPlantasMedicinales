package ec.epn.huertos.acceso;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuario")
@Getter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nombre de acceso de la cuenta (columna {@code usuario}). */
    @Column(name = "usuario", nullable = false, unique = true)
    private String nombreUsuario;

    @Column(name = "hash_contrasena", nullable = false)
    private String hashContrasena;

    private String nombre;

    @Column(nullable = false)
    private boolean activo;

    /** Cuenta nueva de participante: activa y sin facultades administrativas (HU-021 CA-01). */
    public Usuario(String usuario, String hashContrasena, String nombre) {
        this.nombreUsuario = usuario;
        this.hashContrasena = hashContrasena;
        this.nombre = nombre;
        this.activo = true;
    }
}
