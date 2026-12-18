package ec.epn.huertos.plantas;

import ec.epn.huertos.acceso.AutorizacionHuerto;
import ec.epn.huertos.aprender.Fuente;
import ec.epn.huertos.aprender.FuenteRepositorio;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.fotos.ServicioFotos;
import ec.epn.huertos.plantas.CatalogoDtos.FuenteVista;
import ec.epn.huertos.plantas.PlantaDtos.PlantaSolicitud;
import ec.epn.huertos.plantas.PlantaDtos.PlantaVista;
import ec.epn.huertos.plantas.PlantaDtos.Procedencia;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * El líder vincula fichas del catálogo a su huerto y gestiona la foto propia de cada especie (HU-006, HU-007;
 * RF-021 a RF-023, RF-118, RF-129, RF-130). El contenido institucional es de lectura (MSG-28).
 */
@Service
@RequiredArgsConstructor
public class ServicioPlantas {

    private static final String CAMPO_CATALOGO_CODIGO = "catalogoCodigo";

    private final PlantaRepositorio plantas;
    private final FichaCatalogoVersionRepositorio versiones;
    private final CatalogoPlantaMspRepositorio raices;
    private final FuenteRepositorio fuentes;
    private final ServicioFotos fotos;
    private final AutorizacionHuerto autorizacion;
    private final ServicioCatalogo catalogo;

    @Transactional(readOnly = true)
    public List<PlantaVista> paraGestion(Long huertoId) {
        autorizacion.verificarLider(huertoId);
        return vistas(plantas.findByHuertoIdOrderByNombreComunAscIdAsc(huertoId));
    }

    /** Plantas publicables del huerto: solo las que tienen procedencia institucional (HU-006 CA-04). */
    @Transactional(readOnly = true)
    public List<PlantaVista> deHuerto(Long huertoId) {
        return vistas(plantas.findByHuertoIdOrderByNombreComunAscIdAsc(huertoId).stream()
                .filter(Planta::conProcedencia).toList());
    }

    /**
     * HU-006 CA-01 y CA-02: vincula la versión vigente de una ficha activa; la foto propia es opcional. Sin
     * selección, MSG-04; ficha inexistente o inactiva, MSG-36.
     */
    @Transactional
    public PlantaVista registrar(Long huertoId, PlantaSolicitud s, MultipartFile foto) {
        autorizacion.verificarLider(huertoId);
        String codigo = s == null ? null : s.catalogoCodigo();
        if (codigo == null || codigo.isBlank()) {
            throw ErrorNegocio.campoObligatorio("Ficha del catálogo MSP", CAMPO_CATALOGO_CODIGO);
        }
        FichaCatalogoVersion v = catalogo.fichaVigente(codigo)
                .orElseThrow(() -> ErrorNegocio.enCampo(Mensaje.MSG_36, CAMPO_CATALOGO_CODIGO));
        Planta p = new Planta();
        p.setHuertoId(huertoId);
        aplicar(p, v);
        if (ServicioFotos.presente(foto)) {
            p.setFotoId(fotos.guardar(foto).getId());
        }
        return vista(plantas.save(p));
    }

    /**
     * Actualiza el vínculo a la versión vigente de la misma ficha si sigue activa, y opcionalmente la foto. Cambiar
     * la ficha o un dato educativo es MSG-28 (HU-006 CA-03); un registro heredado sin procedencia, también.
     */
    @Transactional
    public PlantaVista modificar(Long plantaId, PlantaSolicitud s, MultipartFile foto) {
        Planta p = propia(plantaId);
        if (!p.conProcedencia() || (s != null && s.catalogoCodigo() != null
                && !s.catalogoCodigo().equals(p.getCatalogoCodigo()))) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_28, CAMPO_CATALOGO_CODIGO);
        }
        catalogo.fichaVigente(p.getCatalogoCodigo()).ifPresent(v -> aplicar(p, v));
        if (ServicioFotos.presente(foto)) {
            p.setFotoId(fotos.guardar(foto).getId());
        }
        return vista(p);
    }

    /**
     * HU-007: sustituye solo la foto propia de la especie en este huerto. La ficha institucional y los demás
     * huertos no cambian. Una imagen no admitida es MSG-07; una planta ajena, MSG-03.
     */
    @Transactional
    public PlantaVista cambiarFoto(Long plantaId, MultipartFile foto) {
        Planta p = propia(plantaId);
        p.setFotoId(fotos.guardar(foto).getId());
        return vista(p);
    }

    private Planta propia(Long plantaId) {
        Planta p = plantas.findById(plantaId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        autorizacion.verificarLider(p.getHuertoId());
        return p;
    }

    /** Copia el contenido de la versión: la planta la conserva aunque el catálogo publique otra (HU-084). */
    private static void aplicar(Planta p, FichaCatalogoVersion v) {
        p.setCatalogoCodigo(v.getCatalogoCodigo());
        p.setFichaVersionId(v.getId());
        p.setNombreComun(v.getNombreComun());
        p.setNombreCientifico(v.getNombreCientifico());
        p.setFamilia(v.getFamilia());
        String cita = v.getReferenciaContenido() == null ? "Versión " + v.getVersionReferencia()
                : v.getReferenciaContenido() + " Versión " + v.getVersionReferencia();
        p.setFuente(cita.length() > 300 ? cita.substring(0, 300) : cita);
        p.setOtrosNombres(v.getOtrosNombres());
        p.setDescripcion(v.getDescripcion());
        p.setAltitud(v.getAltitud());
        p.setDistribucion(v.getDistribucion());
        p.setCiclo(v.getCiclo());
        p.setClasificacion(Clasificacion.desde(v.getClasificacion()));
        p.setUsos(v.getUsos());
    }

    private PlantaVista vista(Planta p) {
        return vistas(List.of(p)).getFirst();
    }

    private List<PlantaVista> vistas(List<Planta> lista) {
        List<Long> ids = lista.stream().map(Planta::getFichaVersionId).filter(Objects::nonNull).toList();
        Map<Long, FichaCatalogoVersion> porId = ids.isEmpty() ? Map.of() : versiones.findByIdIn(ids).stream()
                .collect(Collectors.toMap(FichaCatalogoVersion::getId, Function.identity()));
        Map<String, Integer> vigentes = versiones.vigentes().stream()
                .collect(Collectors.toMap(FichaCatalogoVersion::getCatalogoCodigo, FichaCatalogoVersion::getNumero,
                        Math::max));
        Map<Long, Fuente> porFuente = fuentes.findAll().stream()
                .collect(Collectors.toMap(Fuente::getId, Function.identity()));
        return lista.stream().map(p -> {
            FichaCatalogoVersion v = porId.get(p.getFichaVersionId());
            Procedencia procedencia = v == null ? null : new Procedencia(v.getId(), v.getNumero(),
                    v.getVersionReferencia(), FuenteVista.de(porFuente.get(v.getFuenteId())),
                    v.getReferenciaContenido(), vigentes.getOrDefault(v.getCatalogoCodigo(), v.getNumero()),
                    raices.findById(v.getCatalogoCodigo()).map(CatalogoPlantaMsp::isActivo).orElse(false));
            return PlantaVista.de(p, v, procedencia);
        }).toList();
    }
}
