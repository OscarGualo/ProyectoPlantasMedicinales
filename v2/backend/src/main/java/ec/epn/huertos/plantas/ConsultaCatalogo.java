package ec.epn.huertos.plantas;

import java.util.Optional;

/** Lectura del catálogo para otros módulos (bodega y etiquetas en F6): la versión vigente de una ficha activa. */
public interface ConsultaCatalogo {

    Optional<FichaCatalogoVersion> fichaVigente(String codigo);

    Optional<FichaCatalogoVersion> version(Long fichaVersionId);

    /** Versión de ficha a la que la planta del huerto está vinculada (vacía si la planta no tiene ficha). */
    Optional<Long> fichaVersionDePlanta(Long plantaId);

    /** Contenido de una versión histórica con su procedencia, para la etiqueta de un lote (RV2-14). */
    Optional<CatalogoDtos.FichaVista> vistaVersion(Long fichaVersionId);
}
