package ec.epn.huertos.aprender;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Aprender y Fuentes, de consulta pública (M5; HU-028, HU-Q-17; RF-108, RF-109). Una lección se publica solo si
 * está disponible y su versión vigente cita al menos una fuente (RV2-06).
 */
@Service
@RequiredArgsConstructor
public class ServicioAprender {

    /** Usos fijos de las fuentes que no se registran como ficha ni lección: reglas lunares, cartografía y láminas. */
    private static final Map<String, List<String>> USOS_DEL_PRODUCTO = Map.of(
            "/fuentes/msp-lineamientos-2017.pdf",
            List.of("Reglas lunares del calendario y de la bitácora · anexo 4, página impresa 69"),
            "https://www.openstreetmap.org/copyright", List.of("Cartografía del mapa de huertos"),
            "https://commons.wikimedia.org/wiki/Category:K%C3%B6hler%27s_Medizinal-Pflanzen",
            List.of("Láminas botánicas de las fichas públicas"),
            "https://github.com/shred/commons-suncalc", List.of("Cálculo de la fase lunar"));

    private final LeccionRepositorio lecciones;
    private final LeccionVersionRepositorio versiones;
    private final LeccionVersionFuenteRepositorio citas;
    private final FuenteRepositorio fuentes;
    private final JdbcClient jdbc;

    public record FuenteCitada(Long id, String titulo, String institucion, Integer anio, String localizador,
                               String url) {
    }

    /**
     * {@code LeccionVista}: la versión vigente con sus pasos en el texto y las fuentes que la respaldan. {@code versionId}
     * permite reconocer la lección que referencia una misión (M10 solo guarda la versión, Figura 25).
     */
    public record LeccionVista(String codigo, Long versionId, String titulo, String contenido, int version,
                               List<FuenteCitada> fuentes) {
    }

    public record FuenteUso(Long id, String titulo, String institucion, Integer anio, String localizador,
                            String url, List<String> usos) {
    }

    /** RF-108: lecciones disponibles con fuente, sin iniciar sesión. */
    @Transactional(readOnly = true)
    public List<LeccionVista> lecciones() {
        List<Leccion> disponibles = lecciones.findByDisponibleTrueOrderById();
        if (disponibles.isEmpty()) {
            return List.of();
        }
        Map<Long, LeccionVersion> vigentes = versiones.vigentes(disponibles.stream().map(Leccion::getId).toList())
                .stream().collect(Collectors.toMap(LeccionVersion::getLeccionId, Function.identity()));
        Map<Long, List<LeccionVersionFuente>> porVersion = citas.findByLeccionVersionIdIn(
                        vigentes.values().stream().map(LeccionVersion::getId).toList()).stream()
                .collect(Collectors.groupingBy(LeccionVersionFuente::getLeccionVersionId));
        Map<Long, Fuente> porFuente = fuentes.findAll().stream()
                .collect(Collectors.toMap(Fuente::getId, Function.identity()));
        List<LeccionVista> lista = new ArrayList<>();
        for (Leccion l : disponibles) {
            LeccionVersion v = vigentes.get(l.getId());
            List<LeccionVersionFuente> cs = v == null ? List.of() : porVersion.getOrDefault(v.getId(), List.of());
            if (cs.isEmpty()) {
                continue; // una edición sin fuente no se publica
            }
            lista.add(new LeccionVista(l.getCodigo(), v.getId(), v.getTitulo(), v.getContenido(), v.getNumero(),
                    cs.stream().map(c -> citada(porFuente.get(c.getFuenteId()), c.getLocalizador())).toList()));
        }
        return lista;
    }

    /** RF-109: cada fuente usada en fichas, lecciones, reglas y cartografía, con su uso y su acceso. */
    @Transactional(readOnly = true)
    public List<FuenteUso> fuentes() {
        Map<Long, List<String>> usos = new LinkedHashMap<>();
        jdbc.sql("""
                        SELECT v.fuente_id AS fuente, 'Ficha del catálogo: ' || v.nombre_comun
                               || ' (versión ' || v.version_referencia || ')' AS uso
                          FROM ficha_catalogo_version v JOIN catalogo_planta_msp c ON c.codigo = v.catalogo_codigo
                         WHERE c.activo AND v.numero = (SELECT max(o.numero) FROM ficha_catalogo_version o
                                                         WHERE o.catalogo_codigo = v.catalogo_codigo)
                        UNION ALL
                        SELECT f.fuente_id, 'Lección: ' || v.titulo || coalesce(' · ' || f.localizador, '')
                          FROM leccion_version_fuente f
                          JOIN leccion_version v ON v.id = f.leccion_version_id
                          JOIN leccion l ON l.id = v.leccion_id
                         WHERE l.disponible AND v.numero = (SELECT max(o.numero) FROM leccion_version o
                                                             WHERE o.leccion_id = v.leccion_id)
                         ORDER BY 2""")
                .query((rs, i) -> Map.entry(rs.getLong("fuente"), rs.getString("uso")))
                .list()
                .forEach(e -> usos.computeIfAbsent(e.getKey(), k -> new ArrayList<>()).add(e.getValue()));
        List<FuenteUso> lista = new ArrayList<>();
        for (Fuente f : fuentes.findAllByOrderByTituloAsc()) {
            List<String> todos = new ArrayList<>(f.getUrl() == null ? List.of()
                    : USOS_DEL_PRODUCTO.getOrDefault(f.getUrl(), List.of()));
            todos.addAll(usos.getOrDefault(f.getId(), List.of()));
            if (!todos.isEmpty()) {
                lista.add(new FuenteUso(f.getId(), f.getTitulo(), f.getInstitucion(),
                        f.getAnio() == null ? null : f.getAnio().intValue(), f.getLocalizador(), f.getUrl(), todos));
            }
        }
        return lista;
    }

    private static FuenteCitada citada(Fuente f, String localizador) {
        return new FuenteCitada(f.getId(), f.getTitulo(), f.getInstitucion(),
                f.getAnio() == null ? null : f.getAnio().intValue(),
                localizador != null ? localizador : f.getLocalizador(), f.getUrl());
    }
}
