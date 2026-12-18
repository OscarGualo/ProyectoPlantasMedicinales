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
        if (!cuentaActiva(actor.id())) {
            throw ErrorNegocio.de(Mensaje.MSG_02);
        }
        return actor;
    }

    @Transactional(readOnly = true)
    public boolean cuentaActiva(Long usuarioId) {
        return usuarios.findById(usuarioId).map(Usuario::isActivo).orElse(false);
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
        LiderSesion actor = actorActivo();
        return liderazgoHuerto(actor.id(), huertoId).orElseThrow(() -> ErrorNegocio.de(siFalta));
    }

    /**
     * Liderazgo vigente sobre la comunidad: asignación de comunidad o de alguno de sus huertos (la matriz de §2.3
     * habilita al líder de un huerto a revisar los vínculos de su comunidad). Si falta, MSG-47.
     */
    @Transactional(readOnly = true)
    public Asignacion exigirLiderazgoComunidad(Long comunidadId) {
        LiderSesion actor = actorActivo();
        return buscar(actor.id(), a -> a.getPermiso() == Permiso.LIDERAZGO && cubreComunidad(a, comunidadId))
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
    }

    /** Permiso territorial que cubre la provincia y parroquia dadas; si falta, MSG-47. */
    @Transactional(readOnly = true)
    public Asignacion exigirTerritorial(Permiso permiso, String provincia, String parroquia) {
        LiderSesion actor = actorActivo();
        return buscar(actor.id(), a -> a.getPermiso() == permiso
                && Territorio.cubre(a.getAmbitoTerritorial(), provincia, parroquia))
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
    }

    /** Permiso territorial que cubre el territorio del huerto; si falta o el huerto no existe, MSG-47. */
    @Transactional(readOnly = true)
    public Asignacion exigirTerritorialHuerto(Permiso permiso, Long huertoId) {
        UbicacionHuerto u = huertos.ubicacion(huertoId).orElse(null);
        if (u == null) {
            actorActivo();
            throw ErrorNegocio.de(Mensaje.MSG_47);
        }
        return territorial(actorActivo(), permiso, u.provincia(), u.parroquia());
    }

    /**
     * Permiso territorial que cubre todos los huertos de la comunidad; si falta o la comunidad no tiene huertos,
     * MSG-47.
     */
    @Transactional(readOnly = true)
    public Asignacion exigirTerritorialComunidad(Permiso permiso, Long comunidadId) {
        LiderSesion actor = actorActivo();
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
        List<Asignacion> propias = vigentes(permisoVigente(permiso).getUsuarioId()).stream()
                .filter(a -> a.getPermiso() == permiso && a.getAmbitoTerritorial() != null).toList();
        return huertos.ubicaciones().stream()
                .filter(u -> propias.stream()
                        .anyMatch(a -> Territorio.cubre(a.getAmbitoTerritorial(), u.provincia(), u.parroquia())))
                .toList();
    }

    /** Alguna asignación vigente del permiso, en cualquier ámbito (por ejemplo, abrir la bandeja del MSP). */
    @Transactional(readOnly = true)
    public Asignacion exigirPermiso(Permiso permiso) {
        LiderSesion actor = actorActivo();
        return buscar(actor.id(), a -> a.getPermiso() == permiso).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
    }

    /**
     * Permiso vigente cuyo ámbito cubre la comunidad: asignación sobre esa comunidad o territorial que cubre todos
     * sus huertos (por ejemplo, {@link Permiso#MODERACION}, de ámbito territorial o de comunidad). Si falta, MSG-47.
     */
    @Transactional(readOnly = true)
    public Asignacion exigirEnComunidad(Permiso permiso, Long comunidadId) {
        LiderSesion actor = actorActivo();
        List<UbicacionHuerto> deComunidad = huertos.ubicaciones().stream()
                .filter(u -> comunidadId.equals(u.comunidadId())).toList();
        return buscar(actor.id(), a -> a.getPermiso() == permiso && (comunidadId.equals(a.getComunidadId())
                || a.getAmbitoTerritorial() != null && (Territorio.ECUADOR.equals(a.getAmbitoTerritorial())
                || !deComunidad.isEmpty() && deComunidad.stream()
                        .allMatch(u -> Territorio.cubre(a.getAmbitoTerritorial(), u.provincia(), u.parroquia())))))
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
    }

    /** ¿La cuenta de la sesión tiene alguna asignación vigente del permiso? (por ejemplo, mostrar el retiro). */
    @Transactional(readOnly = true)
    public boolean tienePermiso(Long usuarioId, Permiso permiso) {
        return buscar(usuarioId, a -> a.getPermiso() == permiso).isPresent();
    }

    /**
     * Comunidades en que la cuenta de la sesión tiene liderazgo vigente: por asignación de comunidad o de alguno de
     * sus huertos (bandeja del foro, HU-039). Sin ninguna, MSG-47.
     */
    @Transactional(readOnly = true)
    public List<Long> comunidadesConLiderazgo() {
        LiderSesion actor = actorActivo();
        List<Long> ids = vigentes(actor.id()).stream().filter(a -> a.getPermiso() == Permiso.LIDERAZGO)
                .flatMap(a -> a.getComunidadId() != null ? java.util.stream.Stream.of(a.getComunidadId())
                        : huertos.ubicacion(a.getHuertoId()).map(UbicacionHuerto::comunidadId).stream())
                .distinct().toList();
        if (ids.isEmpty()) {
            throw ErrorNegocio.de(Mensaje.MSG_47);
        }
        return ids;
    }

    /** Pertenencia vigente de la cuenta de la sesión a la comunidad; si falta, MSG-47. */
    @Transactional(readOnly = true)
    public LiderSesion exigirPertenencia(Long comunidadId) {
        LiderSesion actor = actorActivo();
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
        List<Asignacion> liderazgos = vigentes(usuarioId).stream()
                .filter(a -> a.getPermiso() == Permiso.LIDERAZGO).toList();
        if (liderazgos.isEmpty()) {
            return List.of();
        }
        return huertos.huertosDe(
                liderazgos.stream().map(Asignacion::getHuertoId).filter(java.util.Objects::nonNull).toList(),
                liderazgos.stream().map(Asignacion::getComunidadId).filter(java.util.Objects::nonNull).toList());
    }

    // Implementaciones compartidas. Los métodos públicos transaccionales delegan aquí para que las llamadas internas
    // no dependan de invocar otro método @Transactional sobre this (java:S6809): todas corren en la transacción del
    // método público que las origina.

    private LiderSesion actorActivo() {
        LiderSesion actor = UsuarioActual.requerido();
        if (!activa(actor.id())) {
            throw ErrorNegocio.de(Mensaje.MSG_02);
        }
        return actor;
    }

    private boolean activa(Long usuarioId) {
        return usuarios.findById(usuarioId).map(Usuario::isActivo).orElse(false);
    }

    private List<Asignacion> vigentes(Long usuarioId) {
        Instant ahora = reloj.instant();
        return asignaciones.sinRevocarDe(usuarioId).stream().filter(a -> a.vigenteEn(ahora)).toList();
    }

    private Asignacion territorial(LiderSesion actor, Permiso permiso, String provincia, String parroquia) {
        return buscar(actor.id(), a -> a.getPermiso() == permiso
                && Territorio.cubre(a.getAmbitoTerritorial(), provincia, parroquia))
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
    }

    private Asignacion permisoVigente(Permiso permiso) {
        LiderSesion actor = actorActivo();
        return buscar(actor.id(), a -> a.getPermiso() == permiso).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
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
        if (!cuentaActiva(usuarioId)) {
            return Optional.empty();
        }
        Instant ahora = reloj.instant();
        return asignaciones.sinRevocarDe(usuarioId).stream()
                .filter(a -> a.vigenteEn(ahora))
                .filter(condicion)
                .findFirst();
    }
}
