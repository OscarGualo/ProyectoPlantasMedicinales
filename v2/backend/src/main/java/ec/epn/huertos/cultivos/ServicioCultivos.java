package ec.epn.huertos.cultivos;

import ec.epn.huertos.acceso.AutorizacionHuerto;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.huertos.Zona;
import ec.epn.huertos.huertos.ZonaRepositorio;
import ec.epn.huertos.plantas.Planta;
import ec.epn.huertos.plantas.PlantaRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

/** Cultivos por zona con su estado (HU-008, HU-009; RN-03). */
@Service
@RequiredArgsConstructor
public class ServicioCultivos {

    private static final String CAMPO_ZONA_ID = "zonaId";
    private static final String CAMPO_PLANTA_ID = "plantaId";

    private final CultivoRepositorio cultivos;
    private final PlantaRepositorio plantas;
    private final ZonaRepositorio zonas;
    private final AutorizacionHuerto autorizacion;
    private final Clock reloj;

    public record CultivoSolicitud(Long plantaId, Long zonaId) {
    }

    public record EstadoSolicitud(String estado) {
    }

    public record ZonaSolicitud(Long zonaId) {
    }

    @Transactional(readOnly = true)
    public List<CultivoVista> paraGestion(Long huertoId) {
        autorizacion.verificarLider(huertoId);
        return cultivos.vistasDeHuerto(huertoId);
    }

    @Transactional(readOnly = true)
    public List<CultivoVista> deHuerto(Long huertoId) {
        return cultivos.vistasDeHuerto(huertoId);
    }

    /** Huerto del cultivo, para que el ciclo (M7) compruebe el ámbito sin leer el repositorio de M3. */
    @Transactional(readOnly = true)
    public java.util.Optional<Long> huertoDe(Long cultivoId) {
        return cultivoId == null ? java.util.Optional.empty() : cultivos.findById(cultivoId).map(Cultivo::getHuertoId);
    }

    /** Vista del cultivo (planta, zona y estado). */
    @Transactional(readOnly = true)
    public CultivoVista vista(Long cultivoId) {
        return cultivos.vista(cultivoId);
    }

    /** HU-008: la planta y la zona deben ser del mismo huerto; una zona ajena es MSG-09. */
    @Transactional
    public CultivoVista registrar(Long huertoId, CultivoSolicitud s) {
        autorizacion.verificarLider(huertoId);
        if (s == null || s.plantaId() == null) {
            throw ErrorNegocio.campoObligatorio("Planta", CAMPO_PLANTA_ID);
        }
        if (s.zonaId() == null) {
            throw ErrorNegocio.campoObligatorio("Zona", CAMPO_ZONA_ID);
        }
        Zona zona = zonaCultivable(huertoId, s.zonaId());
        Planta planta = plantas.findById(s.plantaId())
                .filter(p -> Objects.equals(p.getHuertoId(), huertoId))
                .orElseThrow(() -> ErrorNegocio.enCampo(Mensaje.MSG_03, CAMPO_PLANTA_ID));
        if (!planta.conProcedencia()) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_28, CAMPO_PLANTA_ID);
        }
        Cultivo c = cultivos.save(new Cultivo(huertoId, planta.getId(), zona.getId(), reloj.instant()));
        return cultivos.vista(c.getId());
    }

    /**
     * HU-025 CA-02: reasigna el cultivo a otra zona cultivable vigente del mismo huerto, para poder retirar la zona
     * anterior. Una zona ajena o retirada es MSG-09; una zona que no es de cultivo, MSG-29.
     */
    @Transactional
    public CultivoVista reubicar(Long cultivoId, ZonaSolicitud s) {
        Cultivo c = cultivos.findById(cultivoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        autorizacion.verificarLider(c.getHuertoId());
        if (s == null || s.zonaId() == null) {
            throw ErrorNegocio.campoObligatorio("Zona", CAMPO_ZONA_ID);
        }
        Zona zona = zonaCultivable(c.getHuertoId(), s.zonaId());
        c.reubicar(zona.getId(), reloj.instant());
        cultivos.flush();
        return cultivos.vista(c.getId());
    }

    private Zona zonaCultivable(Long huertoId, Long zonaId) {
        Zona zona = zonas.findById(zonaId)
                .filter(z -> Objects.equals(z.getHuertoId(), huertoId) && z.isActiva())
                .orElseThrow(() -> ErrorNegocio.enCampo(Mensaje.MSG_09, CAMPO_ZONA_ID));
        if (!zona.admiteCultivo()) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_29, CAMPO_ZONA_ID);
        }
        return zona;
    }

    /** HU-009: cambia solo este cultivo; la ficha de la planta y los otros cultivos no cambian. */
    @Transactional
    public CultivoVista cambiarEstado(Long cultivoId, EstadoSolicitud s) {
        Cultivo c = cultivos.findById(cultivoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        autorizacion.verificarLider(c.getHuertoId());
        EstadoCultivo nuevo = EstadoCultivo.desde(s == null ? null : s.estado());
        c.cambiarEstado(nuevo, reloj.instant());
        cultivos.flush();
        return cultivos.vista(c.getId());
    }
}
