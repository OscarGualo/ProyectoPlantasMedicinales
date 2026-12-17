package ec.epn.huertos.plantas;

import ec.epn.huertos.aprender.Fuente;

import java.time.Instant;

/** Solicitudes y vistas del catálogo institucional (M5; HU-027, HU-084, HU-085). */
public final class CatalogoDtos {

    private CatalogoDtos() {
    }

    /** Fuente que se registra junto con la ficha cuando aún no existe en el producto. */
    public record FuenteNueva(String titulo, String institucion, Integer anio, String localizador, String url) {
    }

    /**
     * {@code NuevaFicha}: contenido autorizado de una versión. {@code codigo} solo se usa al incorporar. La fuente
     * es una existente ({@code fuenteId}) o una nueva ({@code fuenteNueva}).
     */
    public record NuevaFicha(String codigo, String nombreComun, String nombreCientifico, String familia,
                             String otrosNombres, String altitud, String distribucion, String ciclo,
                             String clasificacion, String descripcion, String usos, String advertencias,
                             String dosificacionEtiqueta, Long fuenteId, FuenteNueva fuenteNueva,
                             String versionReferencia, String referenciaContenido) {
    }

    /** Contenido ya validado y normalizado de una versión. */
    record Contenido(String versionReferencia, String nombreComun, String nombreCientifico, String familia,
                     String otrosNombres, String altitud, String distribucion, String ciclo, String clasificacion,
                     String descripcion, String usos, String advertencias, String dosificacionEtiqueta,
                     String referenciaContenido) {
    }

    public record FuenteVista(Long id, String titulo, String institucion, Integer anio, String localizador,
                              String url) {

        public static FuenteVista de(Fuente f) {
            if (f == null) {
                return null;
            }
            Integer anio = f.getAnio() == null ? null : f.getAnio().intValue();
            return new FuenteVista(f.getId(), f.getTitulo(), f.getInstitucion(), anio, f.getLocalizador(), f.getUrl());
        }
    }

    /**
     * Ficha con su versión vigente y su procedencia. {@code plantasVinculadas} solo se informa en la vista del MSP.
     */
    public record FichaVista(String codigo, boolean activo, Long versionId, int version, String versionReferencia,
                             Instant creadaEn, String nombreComun, String nombreCientifico, String familia,
                             String otrosNombres, String altitud, String distribucion, String ciclo,
                             String clasificacion, String descripcion, String usos, String advertencias,
                             String dosificacionEtiqueta, String referenciaContenido, FuenteVista fuente,
                             Long plantasVinculadas) {

        static FichaVista de(CatalogoPlantaMsp raiz, FichaCatalogoVersion v, Fuente f, Long plantas) {
            return new FichaVista(raiz.getCodigo(), raiz.isActivo(), v.getId(), v.getNumero(),
                    v.getVersionReferencia(), v.getCreadaEn(), v.getNombreComun(), v.getNombreCientifico(),
                    v.getFamilia(), v.getOtrosNombres(), v.getAltitud(), v.getDistribucion(), v.getCiclo(),
                    v.getClasificacion(), v.getDescripcion(), v.getUsos(), v.getAdvertencias(),
                    v.getDosificacionEtiqueta(), v.getReferenciaContenido(), FuenteVista.de(f), plantas);
        }
    }
}
