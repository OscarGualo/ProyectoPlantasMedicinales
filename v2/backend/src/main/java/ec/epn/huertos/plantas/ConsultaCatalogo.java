package ec.epn.huertos.plantas;

import java.util.Optional;

/** Lectura del catálogo para otros módulos (bodega y etiquetas en F6): la versión vigente de una ficha activa. */
public interface ConsultaCatalogo {

    Optional<FichaCatalogoVersion> fichaVigente(String codigo);

    Optional<FichaCatalogoVersion> version(Long fichaVersionId);
}
