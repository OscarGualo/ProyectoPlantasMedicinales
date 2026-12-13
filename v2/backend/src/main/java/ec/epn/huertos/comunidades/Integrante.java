package ec.epn.huertos.comunidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Persona de una comunidad, con o sin cuenta (tabla {@code integrante}; HU-024). Su identificador es la
 * identidad persistente a la que se atribuyen actividades y reconocimientos: corregir la ficha no la cambia
 * (HU-045) y la baja cierra la vigencia sin borrar el historial (HU-046).
 */
@Entity
@Table(name = "integrante")
@Getter
@NoArgsConstructor
public class Integrante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "comunidad_id", nullable = false)
    private Long comunidadId;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String relacion;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    private String genero;

    @Column(name = "inicio_vigencia", nullable = false)
    private Instant inicioVigencia;

    @Column(name = "fin_vigencia")
    private Instant finVigencia;

    @Column(name = "actualizado_por")
    private Long actualizadoPor;

    @Column(name = "actualizado_en")
    private Instant actualizadoEn;

    Integrante(Long comunidadId, Long usuarioId, String nombre, String relacion, LocalDate fechaNacimiento,
               String genero, Instant inicio, Long actor) {
        this.comunidadId = comunidadId;
        this.usuarioId = usuarioId;
        this.nombre = nombre;
        this.relacion = relacion;
        this.fechaNacimiento = fechaNacimiento;
        this.genero = genero;
        this.inicioVigencia = inicio;
        this.actualizadoPor = actor;
        this.actualizadoEn = inicio;
    }

    public boolean vigenteEn(Instant t) {
        return !inicioVigencia.isAfter(t) && (finVigencia == null || t.isBefore(finVigencia));
    }

    void corregir(String nombre, String relacion, LocalDate fechaNacimiento, String genero, Long actor, Instant en) {
        this.nombre = nombre;
        this.relacion = relacion;
        this.fechaNacimiento = fechaNacimiento;
        this.genero = genero;
        this.actualizadoPor = actor;
        this.actualizadoEn = en;
    }

    void vincularCuenta(Long usuarioId, Long actor, Instant en) {
        this.usuarioId = usuarioId;
        this.actualizadoPor = actor;
        this.actualizadoEn = en;
    }

    void darDeBaja(Long actor, Instant en) {
        this.finVigencia = en;
        this.actualizadoPor = actor;
        this.actualizadoEn = en;
    }
}
