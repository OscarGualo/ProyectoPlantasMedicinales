package ec.epn.huertos.institucional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Lo que la revisión institucional necesita de la ficha del huerto. Se declara en M4 y la implementa M3, de modo
 * que M4 no depende de M3 (inversión de dependencia; M3 sí puede usar M4).
 */
public interface ConsultaRevisionHuerto {

    /** Bloquea la fila del huerto y devuelve su revisión vigente; vacío si el huerto no existe. */
    Optional<RevisionVigente> bloquearVigente(Long huertoId);

    /** Ficha capturada en una revisión, en campos legibles para el expediente. */
    Optional<FichaRevision> ficha(Long revisionId);

    /** Número de cada revisión pedida. */
    Map<Long, Integer> numeros(Collection<Long> revisionIds);

    /** Revisión vigente de cada huerto pedido, por identificador de huerto. */
    Map<Long, RevisionVigente> vigentes(Collection<Long> huertoIds);

    record RevisionVigente(Long huertoId, Long revisionId, int numero) {
    }

    record CampoFicha(String clave, String etiqueta, String valor) {
    }

    record ZonaFicha(String codigo, String nombre, String tipo, String geometria) {
    }

    record FichaRevision(Long revisionId, Long huertoId, int numero, String nombre, List<CampoFicha> campos,
                         List<ZonaFicha> zonas) {
    }
}
