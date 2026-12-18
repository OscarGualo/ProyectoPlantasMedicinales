package ec.epn.huertos.huertos;

import ec.epn.huertos.institucional.ValidacionHuertoRevocada;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

/**
 * Único punto que abre o cierra la publicación de un huerto (RV2-03.1 y RV2-03.2), y condición común de toda vista
 * pública: mapa, ficha, 3D, galería y ranking (diseño detallado, Figura 6). La condición se lee de la vista
 * {@code huerto_publico}: publicación abierta de la revisión vigente con validación sin revocar.
 */
@Service
@RequiredArgsConstructor
public class ServicioVisibilidadPublica {

    private final PublicacionHuertoRepositorio publicaciones;
    private final JdbcClient jdbc;
    private final Clock reloj;

    /** Abre la publicación de la revisión validada; si ya está abierta para esa revisión, la devuelve. */
    @Transactional
    public PublicacionHuerto abrir(RevisionHuerto r, Long expedienteId, Long validacionId, Long liderId) {
        Optional<PublicacionHuerto> abierta = publicaciones.findByHuertoIdAndRetiradaEnIsNull(r.getHuertoId());
        if (abierta.isPresent() && abierta.get().getRevisionHuertoId().equals(r.getId())) {
            return abierta.get();
        }
        abierta.ifPresent(p -> p.retirar(CausaRetiro.CAMBIO_DATO_REVISADO, reloj.instant()));
        publicaciones.flush();
        return publicaciones.saveAndFlush(new PublicacionHuerto(r, expedienteId, validacionId, liderId,
                reloj.instant()));
    }

    /** Cierra la publicación abierta con su causa. Devuelve si había una (el huerto deja de ser público). */
    @Transactional
    public boolean cerrar(Long huertoId, CausaRetiro causa) {
        return cerrarAbierta(huertoId, causa);
    }

    private boolean cerrarAbierta(Long huertoId, CausaRetiro causa) {
        Optional<PublicacionHuerto> abierta = publicaciones.findByHuertoIdAndRetiradaEnIsNull(huertoId);
        abierta.ifPresent(p -> {
            p.retirar(causa, reloj.instant());
            publicaciones.flush();
        });
        return abierta.isPresent();
    }

    /**
     * RV2-03.2: la revocación del MSP retira el huerto en la misma transacción que la registra. MANDATORY exige esa
     * transacción: sin ella no se podría garantizar que revocación y retiro queden juntos (RC-I2-14).
     */
    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void alRevocarValidacion(ValidacionHuertoRevocada evento) {
        cerrarAbierta(evento.huertoId(), CausaRetiro.VALIDACION_REVOCADA);
    }

    /** Condición común de las vistas públicas (RF-093): se evalúa en cada lectura. */
    @Transactional(readOnly = true)
    public boolean esPublico(Long huertoId) {
        return revisionExpuesta(huertoId).isPresent();
    }

    /** Revisión expuesta del huerto, si es público. */
    @Transactional(readOnly = true)
    public Optional<Long> revisionPublicada(Long huertoId) {
        return revisionExpuesta(huertoId);
    }

    private Optional<Long> revisionExpuesta(Long huertoId) {
        return jdbc.sql("SELECT revision_huerto_id FROM huerto_publico WHERE huerto_id = :id")
                .param("id", huertoId)
                .query(Long.class)
                .optional();
    }

    /** Huertos públicos en este momento (elegibles para el ranking, RV2-17.3). */
    @Transactional(readOnly = true)
    public List<Long> huertosPublicos() {
        return jdbc.sql("SELECT huerto_id FROM huerto_publico ORDER BY huerto_id").query(Long.class).list();
    }
}
