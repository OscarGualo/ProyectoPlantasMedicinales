package ec.epn.huertos.huertos;

import ec.epn.huertos.acceso.AutorizacionHuerto;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.huertos.HuertoDtos.Caracteristicas;
import ec.epn.huertos.huertos.HuertoDtos.Croquis;
import ec.epn.huertos.huertos.HuertoDtos.RevisionPublicada;
import ec.epn.huertos.huertos.HuertoDtos.ZonaVista;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

/**
 * Lecturas del huerto para otros módulos y para las vistas públicas. La ficha versionada y su publicación se
 * gestionan en {@link ServicioFichaHuerto}; la condición pública, en {@link ServicioVisibilidadPublica}.
 */
@Service
@RequiredArgsConstructor
public class ServicioHuertos {

    private final HuertoRepositorio huertos;
    private final ZonaRepositorio zonas;
    private final RevisionHuertoRepositorio revisiones;
    private final ZonaRevisionHuertoRepositorio capturas;
    private final ServicioVisibilidadPublica visibilidad;
    private final AutorizacionHuerto autorizacion;
    private final ConsultaComunidad comunidades;
    private final JsonMapper json;

    /** Zonas vigentes de la configuración, para los formularios de cultivo y el configurador del líder. */
    @Transactional(readOnly = true)
    public List<ZonaVista> zonasParaGestion(Long huertoId) {
        autorizacion.verificarLider(huertoId);
        return zonas.findByHuertoIdAndActivaTrueOrderByCodigo(huertoId).stream().map(ZonaVista::de).toList();
    }

    /** Huerto publicado o MSG-14, sin distinguir entre inexistente y no publicado (doc 06 §9). */
    @Transactional(readOnly = true)
    public Huerto publicado(Long huertoId) {
        return huertos.publicado(huertoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_14));
    }

    /**
     * Revisión publicada con las zonas que se capturaron en ella (ficha y escena públicas, RV2-03.1). Si el huerto
     * no es público, MSG-14.
     */
    @Transactional(readOnly = true)
    public RevisionPublicada revisionPublicada(Long huertoId) {
        Long revisionId = visibilidad.revisionPublicada(huertoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_14));
        RevisionHuerto r = revisiones.findById(revisionId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_14));
        Huerto h = huertos.findById(huertoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_14));
        Croquis croquis = r.getCroquis() == null ? new Croquis(null) : json.readValue(r.getCroquis(), Croquis.class);
        Caracteristicas k = r.getCaracteristicas() == null ? new Caracteristicas(null, null, null, null)
                : json.readValue(r.getCaracteristicas(), Caracteristicas.class);
        return new RevisionPublicada(huertoId, h.getComunidadId(), r.getNumero(), r.getNombre(), r.getDescripcion(),
                r.getProvincia(), r.getParroquia(), r.getDireccion(), r.getLatitud(), r.getLongitud(),
                r.getZonaHoraria(), r.getSuperficieM2(),
                r.getTipoHuerto() == null ? null : r.getTipoHuerto().etiqueta(), croquis.plantilla(),
                r.getTipoCerca() == null ? null : r.getTipoCerca().etiqueta(), k.tipoSuelo(), k.fuenteAgua(),
                k.tecnicaRiego(), k.tipoAbono(),
                capturas.findByRevisionHuertoIdOrderByCodigo(r.getId()).stream().map(ZonaVista::de).toList());
    }

    /** Zona horaria del huerto: la fase lunar y la fecha local de sus hechos se calculan en ella (AD-10). */
    @Transactional(readOnly = true)
    public java.time.ZoneId zonaHoraria(Long huertoId) {
        return huertos.findById(huertoId).map(Huerto::zona).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
    }

    /** Zona vigente del huerto, si existe (ámbito de la preparación del suelo). */
    @Transactional(readOnly = true)
    public java.util.Optional<ZonaVista> zonaVigente(Long zonaId, Long huertoId) {
        return zonaId == null ? java.util.Optional.empty() : zonas.findById(zonaId)
                .filter(z -> z.getHuertoId().equals(huertoId) && z.isActiva()).map(ZonaVista::de);
    }

    /** Zona de cualquier estado (las retiradas conservan su identidad para el historial). */
    @Transactional(readOnly = true)
    public java.util.Optional<ZonaVista> zona(Long zonaId) {
        return zonaId == null ? java.util.Optional.empty() : zonas.findById(zonaId).map(ZonaVista::de);
    }

    /** ¿El huerto cumple hoy la condición pública (RV2-03.1)? */
    @Transactional(readOnly = true)
    public boolean esPublico(Long huertoId) {
        return visibilidad.esPublico(huertoId);
    }

    /** Nombre de la comunidad del huerto, para las vistas públicas (sin el contacto privado). */
    @Transactional(readOnly = true)
    public String nombreComunidad(Long comunidadId) {
        return nombreDe(comunidadId);
    }

    @Transactional(readOnly = true)
    public String nombreComunidad(Huerto h) {
        return nombreDe(h.getComunidadId());
    }

    private String nombreDe(Long comunidadId) {
        return comunidades.datos(comunidadId).map(ConsultaComunidad.DatosComunidad::nombre).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Long> idsDeComunidad(Long comunidadId) {
        return huertos.findByComunidadIdOrderById(comunidadId).stream().map(Huerto::getId).toList();
    }
}
