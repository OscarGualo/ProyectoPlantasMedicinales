package ec.epn.huertos.plantas;

import ec.epn.huertos.acceso.Asignacion;
import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.Permiso;
import ec.epn.huertos.aprender.Fuente;
import ec.epn.huertos.aprender.FuenteRepositorio;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.plantas.CatalogoDtos.Contenido;
import ec.epn.huertos.plantas.CatalogoDtos.FichaVista;
import ec.epn.huertos.plantas.CatalogoDtos.FuenteNueva;
import ec.epn.huertos.plantas.CatalogoDtos.NuevaFicha;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Catálogo institucional versionado (M5; HU-027, HU-084, HU-085; RF-105 a RF-107; RV2-06). Solo el perfil con
 * {@code CATALOGO_MSP} vigente escribe. Cada actualización crea una versión nueva; desactivar impide nuevas
 * selecciones y conserva los vínculos existentes.
 */
@Service
@RequiredArgsConstructor
public class ServicioCatalogo implements ConsultaCatalogo {

    private static final String CAMPO_FUENTE_ID = "fuenteId";

    private static final Pattern CODIGO = Pattern.compile("[A-Z0-9][A-Z0-9-]{2,39}");
    private static final Set<String> CICLOS = Set.of("CORTO", "LARGO");
    private static final Set<String> CLASIFICACIONES = Set.of("CALIENTE", "FRIA");

    private final CatalogoPlantaMspRepositorio raices;
    private final FichaCatalogoVersionRepositorio versiones;
    private final FuenteRepositorio fuentes;
    private final PlantaRepositorio plantas;
    private final AutorizacionAmbito autorizacion;
    private final Clock reloj;

    // ---------------------------------------------------------------- consulta

    /** Fichas activas con su versión vigente y fuente: lo que el líder puede seleccionar (RF-024). */
    @Transactional(readOnly = true)
    public List<FichaVista> seleccionables() {
        return vistas(false);
    }

    /** Todas las fichas, activas o no, con su versión vigente y las plantas que las usan (MSP con catálogo). */
    @Transactional(readOnly = true)
    public List<FichaVista> paraMsp() {
        autorizacion.exigirPermiso(Permiso.CATALOGO_MSP);
        return vistas(true);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FichaCatalogoVersion> fichaVigente(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        return raices.findById(codigo.trim()).filter(CatalogoPlantaMsp::isActivo)
                .flatMap(r -> versiones.findFirstByCatalogoCodigoOrderByNumeroDesc(r.getCodigo()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FichaCatalogoVersion> version(Long fichaVersionId) {
        return versionDe(fichaVersionId);
    }

    private Optional<FichaCatalogoVersion> versionDe(Long fichaVersionId) {
        return fichaVersionId == null ? Optional.empty() : versiones.findById(fichaVersionId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Long> fichaVersionDePlanta(Long plantaId) {
        return plantaId == null ? Optional.empty()
                : plantas.findById(plantaId).map(Planta::getFichaVersionId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FichaVista> vistaVersion(Long fichaVersionId) {
        return versionDe(fichaVersionId).map(v -> FichaVista.de(raices.findById(v.getCatalogoCodigo()).orElseThrow(), v,
                fuentes.findById(v.getFuenteId()).orElse(null), null));
    }

    // ---------------------------------------------------------------- escritura institucional

    /** HU-027: alta de una ficha activa con su versión 1, su fuente y la referencia de su contenido. */
    @Transactional
    public FichaVista incorporar(NuevaFicha f) {
        Asignacion a = autorizacion.exigirPermiso(Permiso.CATALOGO_MSP);
        String codigo = limpio(f == null ? null : f.codigo());
        if (codigo == null || !CODIGO.matcher(codigo).matches()) {
            throw ErrorNegocio.campoObligatorio("Código (mayúsculas, números y guiones; de 3 a 40)", "codigo");
        }
        if (raices.existsById(codigo)) {
            throw ErrorNegocio.campoObligatorio("Código que no exista en el catálogo", "codigo");
        }
        Contenido c = validar(f);
        Fuente fuente = fuenteDe(f);
        CatalogoPlantaMsp raiz = raices.save(new CatalogoPlantaMsp(codigo, c.nombreComun(),
                citaDe(fuente, c), c.versionReferencia()));
        FichaCatalogoVersion v = versiones.save(new FichaCatalogoVersion(codigo, 1, fuente.getId(), c,
                a.getUsuarioId(), reloj.instant()));
        return FichaVista.de(raiz, v, fuente, 0L);
    }

    /**
     * HU-084: versión posterior de una ficha existente. Las plantas y lotes que usaron la anterior la conservan.
     * Una ficha inexistente es MSG-36.
     */
    @Transactional
    public FichaVista versionar(String codigo, NuevaFicha f) {
        Asignacion a = autorizacion.exigirPermiso(Permiso.CATALOGO_MSP);
        CatalogoPlantaMsp raiz = raices.paraActualizar(codigo).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_36));
        Contenido c = validar(f);
        Fuente fuente = fuenteDe(f);
        int numero = versiones.findFirstByCatalogoCodigoOrderByNumeroDesc(codigo)
                .map(FichaCatalogoVersion::getNumero).orElse(0) + 1;
        FichaCatalogoVersion v = versiones.save(new FichaCatalogoVersion(codigo, numero, fuente.getId(), c,
                a.getUsuarioId(), reloj.instant()));
        return FichaVista.de(raiz, v, fuente, plantas.countByCatalogoCodigo(codigo));
    }

    /** HU-085: la ficha deja de admitir nuevas selecciones. Inexistente o ya desactivada: MSG-36. */
    @Transactional
    public FichaVista desactivar(String codigo) {
        autorizacion.exigirPermiso(Permiso.CATALOGO_MSP);
        CatalogoPlantaMsp raiz = raices.paraActualizar(codigo).filter(CatalogoPlantaMsp::isActivo)
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_36));
        raiz.desactivar();
        FichaCatalogoVersion v = versiones.findFirstByCatalogoCodigoOrderByNumeroDesc(codigo).orElseThrow();
        return FichaVista.de(raiz, v, fuentes.findById(v.getFuenteId()).orElse(null),
                plantas.countByCatalogoCodigo(codigo));
    }

    // ---------------------------------------------------------------- apoyo

    private List<FichaVista> vistas(boolean todas) {
        Map<String, CatalogoPlantaMsp> porCodigo = raices.findAll().stream()
                .collect(Collectors.toMap(CatalogoPlantaMsp::getCodigo, Function.identity()));
        Map<Long, Fuente> porFuente = fuentes.findAll().stream()
                .collect(Collectors.toMap(Fuente::getId, Function.identity()));
        Map<String, Long> usos = todas ? plantas.contarPorCodigo().stream()
                .collect(Collectors.toMap(r -> (String) r[0], r -> (Long) r[1])) : Map.of();
        return versiones.vigentes().stream()
                .filter(v -> porCodigo.containsKey(v.getCatalogoCodigo()))
                .filter(v -> todas || porCodigo.get(v.getCatalogoCodigo()).isActivo())
                .map(v -> FichaVista.de(porCodigo.get(v.getCatalogoCodigo()), v, porFuente.get(v.getFuenteId()),
                        todas ? usos.getOrDefault(v.getCatalogoCodigo(), 0L) : null))
                .toList();
    }

    private Contenido validar(NuevaFicha f) {
        if (f == null) {
            throw ErrorNegocio.campoObligatorio("Nombre común", "nombreComun");
        }
        String nombre = texto(f.nombreComun(), 120, "Nombre común", "nombreComun", true);
        String referencia = texto(f.versionReferencia(), 60, "Versión de la referencia institucional",
                "versionReferencia", true);
        String ciclo = limpio(f.ciclo());
        if (ciclo != null && !CICLOS.contains(ciclo)) {
            throw ErrorNegocio.campoObligatorio("Ciclo (corto o largo)", "ciclo");
        }
        String clasificacion = limpio(f.clasificacion());
        if (clasificacion != null && !CLASIFICACIONES.contains(clasificacion)) {
            throw ErrorNegocio.campoObligatorio("Clasificación (caliente o fría)", "clasificacion");
        }
        String usos = limpio(f.usos());
        String advertencias = limpio(f.advertencias());
        String dosificacion = limpio(f.dosificacionEtiqueta());
        String localizador = limpio(f.referenciaContenido());
        // El contenido medicinal se publica solo con el pasaje de la fuente que lo respalda (RV2-06).
        if ((usos != null || advertencias != null || dosificacion != null) && localizador == null) {
            throw ErrorNegocio.campoObligatorio("Referencia del contenido en la fuente", "referenciaContenido");
        }
        return new Contenido(referencia, nombre,
                texto(f.nombreCientifico(), 150, "Nombre científico", "nombreCientifico", false),
                texto(f.familia(), 120, "Familia", "familia", false),
                texto(f.otrosNombres(), 300, "Otros nombres", "otrosNombres", false),
                texto(f.altitud(), 120, "Altitud", "altitud", false),
                texto(f.distribucion(), 500, "Distribución", "distribucion", false),
                ciclo, clasificacion, limpio(f.descripcion()), usos, advertencias, dosificacion, localizador);
    }

    /** Fuente existente o nueva; sin fuente, MSG-04. */
    private Fuente fuenteDe(NuevaFicha f) {
        if (f.fuenteId() != null) {
            return fuentes.findById(f.fuenteId())
                    .orElseThrow(() -> ErrorNegocio.campoObligatorio("Fuente registrada", CAMPO_FUENTE_ID));
        }
        FuenteNueva n = f.fuenteNueva();
        String titulo = n == null ? null : texto(n.titulo(), 300, "Título de la fuente", CAMPO_FUENTE_ID, false);
        if (titulo == null) {
            throw ErrorNegocio.campoObligatorio("Fuente", CAMPO_FUENTE_ID);
        }
        String url = limpio(n.url());
        if (url != null && !(url.startsWith("https://") || url.startsWith("http://") || url.startsWith("/"))) {
            throw ErrorNegocio.campoObligatorio("Enlace de la fuente (http o https)", "fuenteUrl");
        }
        if (n.anio() != null && (n.anio() < 1 || n.anio() > 9999)) {
            throw ErrorNegocio.campoObligatorio("Año de la fuente", "fuenteAnio");
        }
        return fuentes.save(new Fuente(titulo, texto(n.institucion(), 150, "Institución", CAMPO_FUENTE_ID, false),
                n.anio() == null ? null : n.anio().shortValue(),
                texto(n.localizador(), 250, "Localizador de la fuente", CAMPO_FUENTE_ID, false), url));
    }

    private static String citaDe(Fuente f, Contenido c) {
        return f.getTitulo() + (c.referenciaContenido() == null ? "" : "; " + c.referenciaContenido());
    }

    private static String texto(String valor, int maximo, String etiqueta, String campo, boolean obligatorio) {
        String v = limpio(valor);
        if (v == null && obligatorio) {
            throw ErrorNegocio.campoObligatorio(etiqueta, campo);
        }
        if (v != null && v.length() > maximo) {
            throw ErrorNegocio.campoObligatorio(etiqueta + " (hasta " + maximo + " caracteres)", campo);
        }
        return v;
    }

    private static String limpio(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
