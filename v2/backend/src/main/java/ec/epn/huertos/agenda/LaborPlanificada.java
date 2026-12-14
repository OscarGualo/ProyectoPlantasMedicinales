package ec.epn.huertos.agenda;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Labor futura de un huerto (HU-059, RF-144). No es un hecho: lo que ocurre se registra en M7 con su fecha real y su
 * foto. El aviso corresponde desde el día anterior a la fecha prevista, en la zona horaria del huerto (RF-083).
 */
@Entity
@Table(name = "labor_planificada")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LaborPlanificada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "huerto_id", nullable = false)
    private Long huertoId;

    @Column(nullable = false)
    private String labor;

    @Column(name = "fecha_prevista", nullable = false)
    private LocalDate fechaPrevista;

    @Column(name = "fecha_aviso", nullable = false)
    private LocalDate fechaAviso;

    @Column(name = "zona_horaria", nullable = false)
    private String zonaHoraria;

    @Column(name = "creada_por", nullable = false)
    private Long creadaPor;

    @Column(name = "creada_en", nullable = false)
    private Instant creadaEn;

    @Column(name = "actualizada_en", nullable = false)
    private Instant actualizadaEn;

    LaborPlanificada(Long huertoId, String labor, LocalDate fechaPrevista, String zonaHoraria, Long creadaPor,
                     Instant t) {
        this.huertoId = huertoId;
        this.creadaPor = creadaPor;
        this.creadaEn = t;
        programar(labor, fechaPrevista, zonaHoraria, t);
    }

    void programar(String labor, LocalDate fechaPrevista, String zonaHoraria, Instant t) {
        this.labor = labor;
        this.fechaPrevista = fechaPrevista;
        this.fechaAviso = fechaPrevista.minusDays(1);
        this.zonaHoraria = zonaHoraria;
        this.actualizadaEn = t;
    }

    /** Corresponde avisar desde la fecha de aviso hasta la fecha prevista, ambas en la hora local del huerto. */
    public boolean correspondeAviso(LocalDate hoyLocal) {
        return !hoyLocal.isBefore(fechaAviso) && !hoyLocal.isAfter(fechaPrevista);
    }
}
