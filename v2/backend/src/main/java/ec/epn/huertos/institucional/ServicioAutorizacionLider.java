package ec.epn.huertos.institucional;

import ec.epn.huertos.acceso.Ambito;
import ec.epn.huertos.acceso.Asignacion;
import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.ConsultaAmbitoHuerto.UbicacionHuerto;
import ec.epn.huertos.acceso.Permiso;
import ec.epn.huertos.acceso.ServicioAsignaciones;
import ec.epn.huertos.acceso.ServicioAsignaciones.AsignacionVista;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Autorización y revocación del líder elegido por su comunidad (M4; HU-022, HU-089; RF-033, RF-034). El
 * representante actúa con {@code REVISION_MSP} vigente sobre el territorio del huerto o de la comunidad. La
 * revocación surte efecto en la siguiente operación del líder y conserva la autoría de lo ya registrado.
 */
@Service
@RequiredArgsConstructor
public class ServicioAutorizacionLider {

    private final AutorizacionAmbito autorizacion;
    private final ServicioAsignaciones asignaciones;

    public record SolicitudAutorizacion(String usuario, Long huertoId, Long comunidadId, String referencia,
                                        Instant desde, Instant hasta) {
    }

    public record SolicitudRevocacion(String motivo) {
    }

    public record HuertoTerritorio(Long id, String nombre, Long comunidadId, String provincia, String parroquia) {
    }

    public record PanelLiderazgos(List<HuertoTerritorio> huertos, List<AsignacionVista> liderazgos) {
    }

    /** Huertos del territorio del representante y los liderazgos registrados sobre ellos. */
    @Transactional(readOnly = true)
    public PanelLiderazgos panel() {
        List<UbicacionHuerto> enTerritorio = autorizacion.huertosEnTerritorio(Permiso.REVISION_MSP);
        List<Long> huertos = enTerritorio.stream().map(UbicacionHuerto::huertoId).toList();
        List<Long> comunidades = enTerritorio.stream().map(UbicacionHuerto::comunidadId).distinct().toList();
        return new PanelLiderazgos(
                enTerritorio.stream().map(u -> new HuertoTerritorio(u.huertoId(), u.nombre(), u.comunidadId(),
                        u.provincia(), u.parroquia())).toList(),
                asignaciones.liderazgosDe(huertos, comunidades));
    }

    /** HU-022 CA-01: la asignación identifica persona, ámbito, referencia, vigencia y actor. */
    @Transactional
    public AsignacionVista autorizar(SolicitudAutorizacion s) {
        boolean porHuerto = s.huertoId() != null;
        if (porHuerto == (s.comunidadId() != null)) {
            throw ErrorNegocio.campoObligatorio("Huerto o comunidad (uno de los dos)", "ambito");
        }
        if (porHuerto) {
            autorizacion.exigirTerritorialHuerto(Permiso.REVISION_MSP, s.huertoId());
        } else {
            autorizacion.exigirTerritorialComunidad(Permiso.REVISION_MSP, s.comunidadId());
        }
        Long persona = asignaciones.idDeCuenta(s.usuario())
                .orElseThrow(() -> ErrorNegocio.campoObligatorio("Cuenta de la persona autorizada", "usuario"));
        Ambito ambito = porHuerto ? Ambito.huerto(s.huertoId()) : Ambito.comunidad(s.comunidadId());
        Asignacion a = asignaciones.otorgar(persona, Permiso.LIDERAZGO, ambito, s.referencia(),
                autorizacion.actor().id(), s.desde(), s.hasta());
        return asignaciones.vista(a);
    }

    /** HU-089: revoca con motivo; una revocación repetida o tardía responde MSG-34. */
    @Transactional
    public AsignacionVista revocar(Long asignacionId, SolicitudRevocacion s) {
        Asignacion a = asignaciones.buscar(asignacionId)
                .filter(x -> x.getPermiso() == Permiso.LIDERAZGO)
                .orElseThrow(() -> {
                    autorizacion.actor();
                    return ErrorNegocio.de(Mensaje.MSG_47);
                });
        if (a.getHuertoId() != null) {
            autorizacion.exigirTerritorialHuerto(Permiso.REVISION_MSP, a.getHuertoId());
        } else {
            autorizacion.exigirTerritorialComunidad(Permiso.REVISION_MSP, Objects.requireNonNull(a.getComunidadId()));
        }
        Asignacion revocada = asignaciones.revocar(asignacionId, autorizacion.actor().id(),
                s == null ? null : s.motivo());
        return asignaciones.vista(revocada);
    }
}
