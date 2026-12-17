package ec.epn.huertos.institucional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Lo que la revisión institucional necesita de los hitos del juego para decidir y para la bandeja del MSP. Se
 * declara en M4 y la implementa M10, de modo que M4 no depende de M10 (mismo patrón que
 * {@link ConsultaRevisionHuerto}; diseño detallado, Figura 2: M10 usa M4 y M4 solo publica el evento).
 */
public interface ConsultaHitos {

    /** Bloquea la fila del hito («bloquear hito y comprobar versión del respaldo», Figura 31). */
    Optional<HitoRevisable> bloquear(Long hitoId);

    /** Hito sin bloquear. */
    Optional<HitoRevisable> hito(Long hitoId);

    /** Versiones vigentes de los respaldos del hito: una decisión sobre otra versión es tardía (MSG-34). */
    Set<Long> versionesVigentes(Long hitoId);

    /** Hitos de la campaña vigente de los huertos dados. */
    List<HitoRevisable> hitosDe(Collection<Long> huertoIds);

    /** Contenido de las versiones de respaldo pedidas, por identificador de versión. */
    Map<Long, RespaldoRevisable> respaldos(Collection<Long> respaldoVersionIds);

    record HitoRevisable(Long hitoId, Long huertoId, String huerto, String mision, int puntos, String regla) {
    }

    record ReferenciaRevisable(int posicion, String finalidad, Long actividadVersionId, boolean conFoto,
                               String resultado, String fotoUrl, String clipUrl, String etapa,
                               String fechaHecho, Integer versionHecho, Long cultivoId, String planta, String zona) {
    }

    record RespaldoRevisable(Long versionId, Long respaldoId, int numero, String condicion, String etapa,
                             String fechaHecho, int versionHecho, List<ReferenciaRevisable> referencias) {
    }
}
