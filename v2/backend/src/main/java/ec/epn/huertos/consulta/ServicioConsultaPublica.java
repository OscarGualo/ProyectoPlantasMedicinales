package ec.epn.huertos.consulta;

import ec.epn.huertos.cultivos.ServicioCultivos;
import ec.epn.huertos.huertos.HuertoDtos.RevisionPublicada;
import ec.epn.huertos.huertos.ServicioHuertos;
import ec.epn.huertos.plantas.ServicioPlantas;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Consulta pública sin cuenta. Compone huertos, plantas y cultivos sin que esos módulos dependan entre sí
 * en sentido contrario (doc 06 §6: sin ciclos).
 */
@Service
@RequiredArgsConstructor
public class ServicioConsultaPublica {

    private final ServicioHuertos huertos;
    private final ServicioPlantas plantas;
    private final ServicioCultivos cultivos;
    private final JdbcClient jdbc;
    private final ec.epn.huertos.actividades.ServicioActividades actividades;

    /**
     * HU-010: huertos públicos según RV2-03.1 (publicación abierta de la revisión vigente con validación sin
     * revocar), con los datos de la revisión publicada y sus conteos de plantas y cultivos.
     */
    @Transactional(readOnly = true)
    public List<ResumenHuerto> huertosPublicados() {
        return jdbc.sql("""
                        SELECT h.id, r.nombre, c.nombre AS comunidad, r.provincia, r.parroquia, r.latitud, r.longitud,
                               (SELECT count(*) FROM planta p WHERE p.huerto_id = h.id AND p.ficha_version_id IS NOT NULL) AS plantas,
                               (SELECT count(*) FROM cultivo k JOIN planta p ON p.id=k.planta_id
                                 WHERE k.huerto_id=h.id AND p.ficha_version_id IS NOT NULL) AS cultivos
                          FROM huerto_publico hp
                          JOIN huerto h ON h.id = hp.huerto_id
                          JOIN revision_huerto r ON r.id = hp.revision_huerto_id
                          JOIN comunidad c ON c.id = h.comunidad_id
                         WHERE r.latitud IS NOT NULL AND r.longitud IS NOT NULL
                         ORDER BY h.id""")
                .query(ResumenHuerto.class)
                .list();
    }

    /** HU-011 y HU-012: ficha de la revisión publicada o MSG-14 (CA-02), con las zonas de esa revisión. */
    @Transactional(readOnly = true)
    public FichaPublica ficha(Long huertoId) {
        RevisionPublicada r = huertos.revisionPublicada(huertoId);
        var fichas = plantas.deHuerto(huertoId);
        var ids = fichas.stream().map(p -> p.id()).collect(java.util.stream.Collectors.toSet());
        var zonas = r.zonas().stream().map(z -> z.id()).collect(java.util.stream.Collectors.toSet());
        return new FichaPublica(huertoId, r.nombre(), r.descripcion(), huertos.nombreComunidad(r.comunidadId()),
                r.provincia(), r.parroquia(), r.direccion(), r.latitud(), r.longitud(), r.zonaHoraria(),
                r.superficieM2(), r.tipoHuerto(), r.plantilla(), r.tipoCerca(), r.tipoSuelo(), r.fuenteAgua(),
                r.tecnicaRiego(), r.tipoAbono(), fichas,
                cultivos.deHuerto(huertoId).stream()
                        .filter(c -> ids.contains(c.plantaId()) && zonas.contains(c.zonaId())).toList(),
                r.zonas());
    }

    /** HU-055: galería de la revisión publicada; un huerto privado responde MSG-14 (RV2-03.1). */
    @Transactional(readOnly = true)
    public List<ec.epn.huertos.actividades.ActividadDtos.FotoEvidencia> galeria(Long huertoId) {
        return actividades.galeria(huertoId);
    }
}
