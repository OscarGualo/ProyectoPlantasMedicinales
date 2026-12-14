package ec.epn.huertos.acceso;

import ec.epn.huertos.acceso.ConsultaAmbitoHuerto.HuertoGestionado;
import ec.epn.huertos.acceso.ConsultaAmbitoHuerto.UbicacionHuerto;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Autorización por permiso, ámbito y vigencia (RF-032, RV2-01, AD-V2-03). Cada operación protegida vuelve a
 * leer las asignaciones de la cuenta: una revocación o un fin de vigencia surten efecto en la siguiente
 * operación aunque la sesión siga abierta (HU-022 CA-02, HU-089 CA-01). Amplía la {@code AutorizacionHuerto}
 * de V1, que ahora delega aquí.
 */
@Component
@RequiredArgsConstructor
public class AutorizacionAmbito {

    private final AsignacionRepositorio asignaciones;
    private final UsuarioRepositorio usuarios;
    private final ConsultaAmbitoHuerto huertos;
    private final ConsultaPertenencia pertenencias;
    private final Clock reloj;

    /** Cuenta de la sesión, activa; sin sesión o con la cuenta desactivada, MSG-02. */
    @Transactional(readOnly = true)
    public LiderSesion actor() {
        LiderSesion actor = UsuarioActual.requerido();
        if (!usuarios.findById(actor.id()).map(Usuario::isActivo).orElse(false)) {
            throw ErrorNegocio.de(Mensaje.MSG_02);
        }
        return actor;
    }

    /** Asignaciones vigentes de una cuenta en este instante. */
    @Transactional(readOnly = true)
    public List<Asignacion> vigentesDe(Long usuarioId) {
        Instant ahora = reloj.instant();
        return asignaciones.sinRevocarDe(usuarioId).stream().filter(a -> a.vigenteEn(ahora)).toList();
    }

    /** ¿La cuenta tiene un liderazgo vigente que cubre el huerto (por huerto o por su comunidad)? */
    @Transactional(readOnly = true)
    public boolean tieneLiderazgoHuerto(Long usuarioId, Long huertoId) {
        return liderazgoHuerto(usuarioId, huertoId).isPresent();
    }

    /** ¿La cuenta tiene el permiso territorial vigente sobre el territorio del huerto? */
    @Transactional(readOnly = true)
    public boolean tieneTerritorialHuerto(Long usuarioId, Permiso permiso, Long huertoId) {
        return huertos.ubicacion(huertoId)
                .flatMap(u -> buscar(usuarioId, a -> a.getPermiso() == permiso
                        && Territorio.cubre(a.getAmbitoTerritorial(), u.provincia(), u.parroquia())))
                .isPresent();
    }

    /**
     * Liderazgo vigente sobre el huerto. Si falta, {@code siFalta}: MSG-03 al modificar y MSG-47 al consultar
     * (HU-041 CA-02). Un huerto inexistente responde igual, para no revelar los de otros ámbitos.
     */
    @Transactional(readOnly = true)
    public Asignacion exigirLiderazgoHuerto(Long huertoId, Mensaje siFalta) {
        LiderSesion actor = actor();
        return liderazgoHuerto(actor.id(), huertoId).orElseThrow(() -> ErrorNegocio.de(siFalta));
    }

    /**
     * Liderazgo vigente sobre la comunidad: asignación de comunidad o de alguno de sus huertos (la matriz de §2.3
     * habilita al líder de un huerto a revisar los vínculos de su comunidad). Si falta, MSG-47.
     */
    @Transactional(readOnly = true)
    public Asignacion exigirLiderazgoComunidad(Long comunidadId) {
        LiderSesion actor = actor();
        return buscar(actor.id(), a -> a.getPermiso() == Permiso.LIDERAZGO && cubreComunidad(a, comunidadId))
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
    }

    /** Permiso territorial que cubre la provincia y parroquia dadas; si falta, MSG-47. */
    @Transactional(readOnly = true)
    public Asignacion exigirTerritorial(Permiso permiso, String provincia, String parroquia) {
        LiderSesion actor = actor();
        return buscar(actor.id(), a -> a.getPermiso() == permiso
                && Territorio.cubre(a.getAmbitoTerritorial(), provincia, parroquia))
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
    }

    /** Permiso territorial que cubre el territorio del huerto; si falta o el huerto no existe, MSG-47. */
    @Transactional(readOnly = true)
    public Asignacion exigirTerritorialHuerto(Permiso permiso, Long huertoId) {
        UbicacionHuerto u = huertos.ubicacion(huertoId).orElse(null);
        if (u == null) {
            actor();
            throw ErrorNegocio.de(Mensaje.MSG_47);
        }
        return exigirTerritorial(permiso, u.provincia(), u.parroquia());
    }

    /**
     * Permiso territorial que cubre todos los huertos de la comunidad; si falta o la comunidad no tiene huertos,
     * MSG-47.
     */
    @Transactional(readOnly = true)
    public Asignacion exigirTerritorialComunidad(Permiso permiso, Long comunidadId) {
        LiderSesion actor = actor();
        List<UbicacionHuerto> deComunidad = huertos.ubicaciones().stream()
                .filter(u -> comunidadId.equals(u.comunidadId())).toList();
        if (deComunidad.isEmpty()) {
            throw ErrorNegocio.de(Mensaje.MSG_47);
        }
        return buscar(actor.id(), a -> a.getPermiso() == permiso && deComunidad.stream()
                .allMatch(u -> Territorio.cubre(a.getAmbitoTerritorial(), u.provincia(), u.parroquia())))
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
    }

    /** Huertos cubiertos por alguna asignación vigente del permiso territorial de la cuenta de la sesión. */
    @Transactional(readOnly = true)
    public List<UbicacionHuerto> huertosEnTerritorio(Permiso permiso) {
        List<Asignacion> propias = vigentesDe(exigirPermiso(permiso).getUsuarioId()).stream()
                .filter(a -> a.getPermiso() == permiso && a.getAmbitoTerritorial() != null).toList();
        return huertos.ubicaciones().stream()
                .filter(u -> propias.stream()
                        .anyMatch(a -> Territorio.cubre(a.getAmbitoTerritorial(), u.provincia(), u.parroquia())))
                .toList();
    }

    /** Alguna asignación vigente del permiso, en cualquier ámbito (por ejemplo, abrir la bandeja del MSP). */
    @Transactional(readOnly = true)
    public Asignacion exigirPermiso(Permiso permiso) {
        LiderSesion actor = actor();
        return buscar(actor.id(), a -> a.getPermiso() == permiso).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
    }

    /** Pertenencia vigente de la cuenta de la sesión a la comunidad; si falta, MSG-47. */
    @Transactional(readOnly = true)
    public LiderSesion exigirPertenencia(Long comunidadId) {
        LiderSesion actor = actor();
        if (!pertenencias.vigente(actor.id(), comunidadId, reloj.instant())) {
            throw ErrorNegocio.de(Mensaje.MSG_47);
        }
        return actor;
    }

    /** Zona horaria del huerto (la usan los módulos que no dependen de M3, como la bodega). */
    public java.time.ZoneId zonaHorariaHuerto(Long huertoId) {
        return huertos.zonaHoraria(huertoId).orElse(java.time.ZoneId.of("America/Guayaquil"));
    }

    /** Huertos que la cuenta puede gestionar ahora (selector de HU-041). */
    @Transactional(readOnly = true)
    public List<HuertoGestionado> huertosGestionados(Long usuarioId) {
        List<Asignacion> liderazgos = vigentesDe(usuarioId).stream()
                .filter(a -> a.getPermiso() == Permiso.LIDERAZGO).toList();
        if (liderazgos.isEmpty()) {
            return List.of();
        }
        return huertos.huertosDe(
                liderazgos.stream().map(Asignacion::getHuertoId).filter(java.util.Objects::nonNull).toList(),
                liderazgos.stream().map(Asignacion::getComunidadId).filter(java.util.Objects::nonNull).toList());
    }

    private Optional<Asignacion> liderazgoHuerto(Long usuarioId, Long huertoId) {
        Optional<UbicacionHuerto> u = huertos.ubicacion(huertoId);
        if (u.isEmpty()) {
            return Optional.empty();
        }
        Long comunidadId = u.get().comunidadId();
        return buscar(usuarioId, a -> a.getPermiso() == Permiso.LIDERAZGO
                && (huertoId.equals(a.getHuertoId()) || comunidadId.equals(a.getComunidadId())));
    }

    private boolean cubreComunidad(Asignacion a, Long comunidadId) {
        if (comunidadId.equals(a.getComunidadId())) {
            return true;
        }
        return a.getHuertoId() != null && huertos.ubicacion(a.getHuertoId())
                .map(u -> comunidadId.equals(u.comunidadId())).orElse(false);
    }

    private Optional<Asignacion> buscar(Long usuarioId, Predicate<Asignacion> condicion) {
        Instant ahora = reloj.instant();
        return asignaciones.sinRevocarDe(usuarioId).stream()
                .filter(a -> a.vigenteEn(ahora))
                .filter(condicion)
                .findFirst();
    }
}
