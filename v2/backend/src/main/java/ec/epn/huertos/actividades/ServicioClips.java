package ec.epn.huertos.actividades;

import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.LiderSesion;
import ec.epn.huertos.acceso.UsuarioActual;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.BloqueoHuerto;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.fotos.ServicioFotos;
import ec.epn.huertos.huertos.ServicioHuertos;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Clock;

/**
 * Clips de las actividades (M7; HU-057, RF-058; diseño detallado §4.8). Un clip por versión del hecho; se adjunta a la
 * versión vigente y su lectura se autoriza en cada solicitud con la misma visibilidad que la foto de esa versión.
 */
@Service
@RequiredArgsConstructor
public class ServicioClips {

    private final ActividadRepositorio actividades;
    private final ActividadVersionRepositorio versiones;
    private final ClipRepositorio clips;
    private final FotoPublicacionRepositorio publicaciones;
    private final AutorizacionAmbito acceso;
    private final ServicioHuertos huertos;
    private final ValidadorClip validador;
    private final Clock reloj;
    private final ServicioFotos fotos;
    private final BloqueoHuerto bloqueo;
    private final ApplicationEventPublisher eventos;

    public record ClipVista(Long id, Long actividadId, int version, int duracionMs, int tamanoBytes, String url) {
    }

    /** HU-057: adjunta un clip admitido a la versión vigente de un hecho propio. Fuera de ámbito, MSG-03. */
    @Transactional
    public ClipVista adjuntar(Long actividadId, MultipartFile archivo) {
        LiderSesion lider = acceso.actor();
        Actividad a = actividades.findById(actividadId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        acceso.exigirLiderazgoHuerto(a.getHuertoId(), Mensaje.MSG_03);
        if (archivo == null || archivo.isEmpty()) {
            throw ErrorNegocio.campoObligatorio(validador.descripcionLimites(), "clip");
        }
        // Se rechaza por tamaño antes de leer el contenido completo.
        if (archivo.getSize() > 5_242_880) {
            throw ErrorNegocio.campoObligatorio(validador.descripcionLimites(), "clip");
        }
        ValidadorClip.ClipValidado c;
        try {
            c = validador.validar(archivo.getBytes());
        } catch (IOException e) {
            throw ErrorNegocio.campoObligatorio(validador.descripcionLimites(), "clip");
        }
        bloqueo.ciclo(a.getHuertoId());
        actividades.bloquear(actividadId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        ActividadVersion v = versiones.vigente(actividadId);
        if (clips.existsByActividadVersionId(v.getId())) {
            throw ErrorNegocio.campoObligatorio("Clip nuevo en una corrección (esta versión ya tiene uno)", "clip");
        }
        Clip guardado = clips.saveAndFlush(new Clip(v.getId(), c, lider.id(), reloj.instant()));
        eventos.publishEvent(new HechoActualizado(actividadId, a.getHuertoId(), a.getCultivoId(), lider.id(), "Clip adjuntado al hecho"));
        return new ClipVista(guardado.getId(), actividadId, v.getNumero(), guardado.getDuracionMs(),
                guardado.getTamanoBytes(), "/api/clips/" + guardado.getId());
    }

    /**
     * Clip visible para quien lo pide: el líder del huerto, o cualquiera si su versión es la vigente, su foto está
     * autorizada para la galería y el huerto es público. Los demás responden como no encontrados (MSG-14).
     */
    @Transactional(readOnly = true)
    public Clip entregar(Long clipId) {
        Clip c = clips.findById(clipId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_14));
        ActividadVersion v = versiones.findById(c.getActividadVersionId()).orElseThrow();
        Actividad a = actividades.findById(v.getActividadId()).orElseThrow();
        boolean lider = UsuarioActual.opcional()
                .map(cuenta -> acceso.tieneLiderazgoHuerto(cuenta.id(), a.getHuertoId())).orElse(false);
        boolean publico = v.getNumero() == versiones.vigente(a.getId()).getNumero()
                && publicaciones.findByActividadVersionIdAndRetiradaEnIsNull(v.getId()).isPresent()
                && huertos.esPublico(a.getHuertoId());
        boolean msp = UsuarioActual.opcional().map(cuenta -> fotos.evidenciaHitoVisible(cuenta.id(), clipId, true))
                .orElse(false);
        if (!lider && !publico && !msp) {
            throw ErrorNegocio.de(Mensaje.MSG_14);
        }
        c.getContenido(); // carga el contenido perezoso dentro de la transacción
        return c;
    }
}
