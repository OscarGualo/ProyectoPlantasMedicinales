package ec.epn.huertos.acceso;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Datos de un huerto que necesita la autorización por ámbito: su comunidad y su territorio. La implementa M3
 * (huertos), así M1 no depende de M3 (inversión de dependencias, diseño detallado, Parte IV §3.1).
 */
public interface ConsultaAmbitoHuerto {

    Optional<UbicacionHuerto> ubicacion(Long huertoId);

    /** Huertos con los identificadores dados o de las comunidades dadas, ordenados por identificador. */
    List<HuertoGestionado> huertosDe(Collection<Long> huertoIds, Collection<Long> comunidadIds);

    /** Todos los huertos con su ubicación administrativa (para filtrar por territorio). */
    List<UbicacionHuerto> ubicaciones();

    /** Zona horaria vigente del huerto, para comparar fechas locales (caducidad de un lote, RV2-14). */
    Optional<java.time.ZoneId> zonaHoraria(Long huertoId);

    record UbicacionHuerto(Long huertoId, String nombre, Long comunidadId, String provincia, String parroquia) {
    }

    record HuertoGestionado(Long id, String nombre) {
    }
}
