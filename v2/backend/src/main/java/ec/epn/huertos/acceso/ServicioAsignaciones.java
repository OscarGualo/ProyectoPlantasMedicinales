package ec.epn.huertos.acceso;

import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Escritura de las asignaciones de permiso, propiedad de M1. La usan M2 (liderazgo al dar de alta una
 * comunidad) y M4 (autorización y revocación del líder por el MSP); cada módulo comprueba antes su propia
 * facultad con {@link AutorizacionAmbito}.
 */
@Service
@RequiredArgsConstructor
public class ServicioAsignaciones {

    private final AsignacionRepositorio asignaciones;
    private final UsuarioRepositorio usuarios;
    private final Clock reloj;

    public record AsignacionVista(Long id, Long usuarioId, String usuario, String nombre, Permiso permiso,
                                  Long huertoId, Long comunidadId, String ambitoTerritorial, String referencia,
                                  Long registradaPor, Instant desde, Instant hasta, Instant revocadaEn,
                                  Long revocadaPor, String motivoRevocacion, boolean vigente) {
    }

    @Transactional
    public Asignacion otorgar(Long usuarioId, Permiso permiso, Ambito ambito, String referencia, Long registradaPor,
                              Instant desde, Instant hasta) {
        if (referencia == null || referencia.isBlank()) {
            throw ErrorNegocio.campoObligatorio("Referencia de autorización", "referencia");
        }
        if (usuarioId == null || usuarios.findById(usuarioId).isEmpty()) {
            throw ErrorNegocio.campoObligatorio("Cuenta de la persona autorizada", "usuario");
        }
        Instant inicio = desde == null ? reloj.instant() : desde;
        if (hasta != null && !hasta.isAfter(inicio)) {
            throw ErrorNegocio.campoObligatorio("Fin de vigencia posterior al inicio", "hasta");
        }
        return asignaciones.save(new Asignacion(usuarioId, permiso, ambito, referencia.trim(), registradaPor, inicio,
                hasta));
    }

    /** Revoca con motivo y autor; las acciones anteriores conservan su autoría (HU-089). */
    @Transactional
    public Asignacion revocar(Long asignacionId, Long actor, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw ErrorNegocio.campoObligatorio("Motivo de la revocación", "motivo");
        }
        Asignacion a = asignaciones.paraActualizar(asignacionId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        if (a.revocada()) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        a.revocar(actor, motivo.trim(), reloj.instant());
        return a;
    }

    @Transactional(readOnly = true)
    public Optional<Asignacion> buscar(Long asignacionId) {
        return asignaciones.findById(asignacionId);
    }

    @Transactional(readOnly = true)
    public Optional<Long> idDeCuenta(String usuario) {
        return usuario == null ? Optional.empty()
                : usuarios.findByNombreUsuario(usuario.trim().toLowerCase(java.util.Locale.ROOT)).map(Usuario::getId);
    }

    /** Nombre de presentación de una cuenta (bandejas de solicitudes y asignaciones). */
    @Transactional(readOnly = true)
    public String nombreDeCuenta(Long usuarioId) {
        return usuarios.findById(usuarioId).map(Usuario::getNombre).orElse(null);
    }

    /** Liderazgos (vigentes y pasados) sobre los huertos o comunidades dados, para el panel del MSP. */
    @Transactional(readOnly = true)
    public List<AsignacionVista> liderazgosDe(List<Long> huertos, List<Long> comunidades) {
        List<Long> h = huertos.isEmpty() ? List.of(-1L) : huertos;
        List<Long> c = comunidades.isEmpty() ? List.of(-1L) : comunidades;
        return asignaciones.liderazgosDe(h, c).stream().map(this::vista).toList();
    }

    public AsignacionVista vista(Asignacion a) {
        Usuario u = usuarios.findById(a.getUsuarioId()).orElseThrow();
        return new AsignacionVista(a.getId(), a.getUsuarioId(), u.getNombreUsuario(), u.getNombre(), a.getPermiso(),
                a.getHuertoId(), a.getComunidadId(), a.getAmbitoTerritorial(), a.getReferencia(),
                a.getRegistradaPor(), a.getDesde(), a.getHasta(), a.getRevocadaEn(), a.getRevocadaPor(),
                a.getMotivoRevocacion(), a.vigenteEn(reloj.instant()));
    }
}
