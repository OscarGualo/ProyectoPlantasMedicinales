package ec.epn.huertos.actividades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Identidad estable de un hecho del ciclo (RN-04). Sus datos viven en versiones de solo inserción (RN-07, AD-08)
 * y su complemento {@link DetalleEtapa}. La preparación es de zona y no tiene cultivo.
 */
@Entity
@Table(name = "actividad")
@Getter
@NoArgsConstructor
public class Actividad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "huerto_id", nullable = false, updatable = false)
    private Long huertoId;

    @Column(name = "cultivo_id", updatable = false)
    private Long cultivoId;

    @Column(nullable = false, updatable = false)
    private String tipo;

    /** Clave que la interfaz genera al abrir el formulario: un reenvío no crea otro hecho (HU-014 CA-02). */
    @Column(name = "clave_envio", nullable = false, updatable = false, unique = true)
    private UUID claveEnvio;

    @Column(name = "huella_envio", length = 64, updatable = false)
    private String huellaEnvio;

    @Column(name = "autor_id", nullable = false, updatable = false)
    private Long autorId;

    @Column(name = "registrada_en", nullable = false, updatable = false)
    private Instant registradaEn;

    static Actividad nueva(Etapa etapa, Long huertoId, Long cultivoId, UUID claveEnvio, String huellaEnvio,
                           Long autorId, Instant ahora) {
        Actividad a = new Actividad();
        a.huertoId = huertoId;
        a.cultivoId = cultivoId;
        a.tipo = etapa.name();
        a.claveEnvio = claveEnvio;
        a.huellaEnvio = huellaEnvio;
        a.autorId = autorId;
        a.registradaEn = ahora;
        return a;
    }

    public Etapa etapa() {
        return Etapa.valueOf(tipo);
    }
}
