package ec.epn.huertos.acceso;

import java.time.Instant;
import java.util.List;

/**
 * Pertenencia vigente de una cuenta a una comunidad. La implementa M2 (comunidades), así
 * {@link AutorizacionAmbito} la consulta sin que M1 dependa de M2 (diseño detallado, Parte IV, Figura 3).
 */
public interface ConsultaPertenencia {

    boolean vigente(Long usuarioId, Long comunidadId, Instant t);

    /** Comunidades a las que la cuenta pertenece en {@code t}, con su nombre. */
    List<ComunidadVinculada> comunidadesDe(Long usuarioId, Instant t);

    /** Integrante vigente con que la cuenta pertenece a la comunidad (atribución de una contribución, RV2-18.1). */
    java.util.Optional<Long> integranteVigente(Long usuarioId, Long comunidadId, Instant t);

    /** Nombre de cada integrante pedido (atribución visible para el líder de su comunidad, HU-086). */
    java.util.Map<Long, String> nombresIntegrantes(java.util.Collection<Long> integranteIds);

    /** Nombre de cada comunidad pedida (comunidad autora de un aporte del foro, RF-076). */
    java.util.Map<Long, String> nombresComunidades(java.util.Collection<Long> comunidadIds);

    record ComunidadVinculada(Long id, String nombre) {
    }
}
