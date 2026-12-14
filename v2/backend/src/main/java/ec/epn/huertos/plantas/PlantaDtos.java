package ec.epn.huertos.plantas;

import ec.epn.huertos.plantas.CatalogoDtos.FuenteVista;

public final class PlantaDtos {

    private PlantaDtos() {
    }

    public record PlantaSolicitud(String catalogoCodigo) {
    }

    /**
     * Versión y fuente de la ficha vinculada (RV2-06, HU-Q-17). {@code versionVigente} y {@code fichaActiva}
     * permiten al líder saber si hay una versión institucional posterior.
     */
    public record Procedencia(Long fichaVersionId, int version, String versionReferencia, FuenteVista fuente,
                              String referenciaContenido, int versionVigente, boolean fichaActiva) {
    }

    public record PlantaVista(Long id, Long huertoId, String nombreComun, String nombreCientifico, String familia,
                              String fuente, String otrosNombres, String descripcion, String altitud,
                              String distribucion, String ciclo, Clasificacion clasificacion, String usos,
                              String advertencias, String fotoUrl, String catalogoCodigo, boolean institucional,
                              Procedencia procedencia) {

        static PlantaVista de(Planta p, FichaCatalogoVersion v, Procedencia procedencia) {
            return new PlantaVista(p.getId(), p.getHuertoId(), p.getNombreComun(), p.getNombreCientifico(),
                    p.getFamilia(), p.getFuente(), p.getOtrosNombres(), p.getDescripcion(), p.getAltitud(),
                    p.getDistribucion(), p.getCiclo(), p.getClasificacion(), p.getUsos(),
                    v == null ? null : v.getAdvertencias(),
                    p.getFotoId() == null ? null : "/api/fotos/" + p.getFotoId(), p.getCatalogoCodigo(),
                    p.conProcedencia(), procedencia);
        }
    }
}
