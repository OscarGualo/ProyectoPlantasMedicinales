package ec.epn.huertos.comunidades;

import ec.epn.huertos.acceso.Ambito;
import ec.epn.huertos.acceso.Asignacion;
import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.LiderSesion;
import ec.epn.huertos.acceso.Permiso;
import ec.epn.huertos.acceso.ServicioAsignaciones;
import ec.epn.huertos.acceso.ServicioCuentas;
import ec.epn.huertos.acceso.TipoDocumento;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.comunidades.ComunidadDtos.AltaComunidad;
import ec.epn.huertos.comunidades.ComunidadDtos.ComunidadRegistrada;
import ec.epn.huertos.comunidades.ComunidadDtos.ComunidadResumen;
import ec.epn.huertos.comunidades.ComunidadDtos.DatosComunidad;
import ec.epn.huertos.comunidades.ComunidadDtos.DatosIntegrante;
import ec.epn.huertos.comunidades.ComunidadDtos.FichaComunidad;
import ec.epn.huertos.comunidades.ComunidadDtos.Decision;
import ec.epn.huertos.comunidades.ComunidadDtos.DecisionSolicitud;
import ec.epn.huertos.comunidades.ComunidadDtos.IntegranteVista;
import ec.epn.huertos.comunidades.ComunidadDtos.NuevoHuerto;
import ec.epn.huertos.comunidades.ComunidadDtos.SolicitudVista;
import ec.epn.huertos.huertos.ServicioFichaHuerto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Comunidad, integrantes y vínculos (M2; HU-023, HU-024, HU-043 a HU-046). Cada operación comprueba la
 * facultad vigente con {@link AutorizacionAmbito}; los datos de integrantes solo los consulta el líder de la
 * comunidad (RV2-01).
 */
@Service
@RequiredArgsConstructor
public class ServicioComunidades {

    private static final String CAMPO_NOMBRE = "nombre";

    /** Documentos que exige actuar como participante de una comunidad (HU-021 CA-04). */
    static final Set<TipoDocumento> DOCUMENTOS_PARTICIPANTE = Set.of(TipoDocumento.TERMINOS,
            TipoDocumento.DATOS_PERSONALES);

    private final ComunidadRepositorio comunidades;
    private final IntegranteRepositorio integrantes;
    private final SolicitudVinculoRepositorio solicitudes;
    private final ServicioFichaHuerto huertos;
    private final ServicioAsignaciones asignaciones;
    private final ServicioCuentas cuentas;
    private final AutorizacionAmbito autorizacion;
    private final Clock reloj;

    /**
     * HU-023: con {@code ALTA_COMUNIDAD} en el territorio, registra la comunidad, su primer huerto en borrador,
     * el liderazgo de la comunidad y la ficha del líder como integrante, en una sola transacción (§5 D-07.3).
     */
    @Transactional
    public ComunidadRegistrada registrar(AltaComunidad datos) {
        String nombre = obligatorio(datos.nombre(), "Nombre de la comunidad", CAMPO_NOMBRE);
        String nombreHuerto = obligatorio(datos.nombreHuerto(), "Nombre del huerto", "nombreHuerto");
        String provincia = obligatorio(datos.provincia(), "Provincia", "provincia");
        String parroquia = limpio(datos.parroquia());
        Asignacion alta = autorizacion.exigirTerritorial(Permiso.ALTA_COMUNIDAD, provincia, parroquia);
        LiderSesion actor = autorizacion.actor();
        Instant ahora = reloj.instant();

        Comunidad c = comunidades.save(new Comunidad(nombre, limpio(datos.descripcion()),
                limpio(datos.contactoResponsable())));
        Long huertoId = huertos.crearBorrador(c.getId(), actor.id(), nombreHuerto, provincia, parroquia);
        Asignacion liderazgo = asignaciones.otorgar(actor.id(), Permiso.LIDERAZGO, Ambito.comunidad(c.getId()),
                "Alta de comunidad con la facultad #" + alta.getId(), actor.id(), ahora, null);
        integrantes.save(new Integrante(c.getId(), actor.id(), actor.nombre(), "Líder", null, null, ahora,
                actor.id()));
        return new ComunidadRegistrada(c.getId(), c.getNombre(), huertoId, nombreHuerto, liderazgo.getId());
    }

    /** Ficha de la comunidad para quien la lidera (MSG-47 fuera de su ámbito). */
    @Transactional(readOnly = true)
    public FichaComunidad ficha(Long comunidadId) {
        autorizacion.exigirLiderazgoComunidad(comunidadId);
        return FichaComunidad.de(comunidades.findById(comunidadId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47)));
    }

    /**
     * HU-083: el líder actualiza nombre, descripción y contacto. El nombre es obligatorio (MSG-04); la consulta
     * pública sigue omitiendo el contacto.
     */
    @Transactional
    public FichaComunidad actualizar(Long comunidadId, DatosComunidad datos) {
        autorizacion.exigirLiderazgoComunidad(comunidadId);
        String nombre = obligatorio(datos == null ? null : datos.nombre(), "Nombre de la comunidad", CAMPO_NOMBRE);
        if (nombre.length() > 150) {
            throw ErrorNegocio.campoObligatorio("Nombre de la comunidad (hasta 150 caracteres)", CAMPO_NOMBRE);
        }
        String descripcion = limpio(datos.descripcion());
        String contacto = limpio(datos.contactoResponsable());
        if (descripcion != null && descripcion.length() > 2000) {
            throw ErrorNegocio.campoObligatorio("Descripción (hasta 2000 caracteres)", "descripcion");
        }
        if (contacto != null && contacto.length() > 200) {
            throw ErrorNegocio.campoObligatorio("Contacto del responsable (hasta 200 caracteres)", "contactoResponsable");
        }
        Comunidad c = comunidades.findById(comunidadId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        c.setNombre(nombre);
        c.setDescripcion(descripcion);
        c.setContactoResponsable(contacto);
        return FichaComunidad.de(c);
    }

    /** HU-023: otro huerto de la misma comunidad; conserva los vínculos anteriores. */
    @Transactional
    public ComunidadRegistrada registrarHuerto(Long comunidadId, NuevoHuerto datos) {
        Comunidad c = comunidades.findById(comunidadId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        String nombreHuerto = obligatorio(datos.nombre(), "Nombre del huerto", CAMPO_NOMBRE);
        String provincia = obligatorio(datos.provincia(), "Provincia", "provincia");
        String parroquia = limpio(datos.parroquia());
        autorizacion.exigirTerritorial(Permiso.ALTA_COMUNIDAD, provincia, parroquia);
        Asignacion liderazgo = autorizacion.exigirLiderazgoComunidad(comunidadId);
        Long huertoId = huertos.crearBorrador(c.getId(), autorizacion.actor().id(), nombreHuerto, provincia,
                parroquia);
        return new ComunidadRegistrada(c.getId(), c.getNombre(), huertoId, nombreHuerto, liderazgo.getId());
    }

    /** Comunidades que una cuenta puede elegir al pedir su pertenencia: solo nombre y descripción. */
    @Transactional(readOnly = true)
    public List<ComunidadResumen> listar() {
        autorizacion.actor();
        return comunidades.findAllByOrderByNombreAsc().stream().map(ComunidadResumen::de).toList();
    }

    @Transactional(readOnly = true)
    public List<IntegranteVista> integrantes(Long comunidadId) {
        autorizacion.exigirLiderazgoComunidad(comunidadId);
        Instant ahora = reloj.instant();
        return integrantes.findByComunidadIdOrderByNombreAscIdAsc(comunidadId).stream()
                .map(i -> IntegranteVista.de(i, ahora)).toList();
    }

    /** HU-024: integrante sin cuenta de acceso, vinculado a la comunidad. */
    @Transactional
    public IntegranteVista registrarIntegrante(Long comunidadId, DatosIntegrante datos) {
        autorizacion.exigirLiderazgoComunidad(comunidadId);
        Long actor = autorizacion.actor().id();
        Validos v = validar(datos);
        Instant ahora = reloj.instant();
        Integrante i = integrantes.save(new Integrante(comunidadId, null, v.nombre(), v.relacion(),
                datos.fechaNacimiento(), v.genero(), ahora, actor));
        return IntegranteVista.de(i, ahora);
    }

    /** HU-045: corrige la ficha; el identificador y sus atribuciones se conservan. */
    @Transactional
    public IntegranteVista actualizarIntegrante(Long integranteId, DatosIntegrante datos) {
        Integrante i = integrantes.paraActualizar(integranteId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        autorizacion.exigirLiderazgoComunidad(i.getComunidadId());
        Validos v = validar(datos);
        Instant ahora = reloj.instant();
        i.corregir(v.nombre(), v.relacion(), datos.fechaNacimiento(), v.genero(), autorizacion.actor().id(), ahora);
        return IntegranteVista.de(i, ahora);
    }

    /** HU-046: cierra la vigencia; el historial permanece y las atribuciones nuevas se rechazan. */
    @Transactional
    public IntegranteVista darDeBaja(Long integranteId) {
        Integrante i = integrantes.paraActualizar(integranteId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        autorizacion.exigirLiderazgoComunidad(i.getComunidadId());
        Instant ahora = reloj.instant();
        if (i.getFinVigencia() != null) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        i.darDeBaja(autorizacion.actor().id(), ahora);
        return IntegranteVista.de(i, ahora);
    }

    /**
     * Integrante vigente de la comunidad al que se puede atribuir una actividad (HU-046 CA-01). Lo usarán las
     * atribuciones de M7 en F4. Si no lo es, MSG-47.
     */
    @Transactional(readOnly = true)
    public Integrante exigirIntegranteVigente(Long integranteId, Long comunidadId, Instant t) {
        return integrantes.findById(integranteId)
                .filter(i -> i.getComunidadId().equals(comunidadId) && i.vigenteEn(t))
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
    }

    /** HU-043: queda pendiente y sin facultades de vínculo hasta que el líder decida. */
    @Transactional
    public SolicitudVista solicitar(Long comunidadId) {
        LiderSesion actor = autorizacion.actor();
        cuentas.exigirAceptacionVigente(actor.id(), DOCUMENTOS_PARTICIPANTE);
        Comunidad c = comunidades.findById(comunidadId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        Instant ahora = reloj.instant();
        var vigente = integrantes.findByUsuarioIdAndComunidadIdAndFinVigenciaIsNull(actor.id(), comunidadId);
        if (vigente.isPresent()) {
            // Ya pertenece: se informa el vínculo activo sin crear otra solicitud.
            Integrante i = vigente.get();
            return new SolicitudVista(null, comunidadId, c.getNombre(), actor.id(), actor.nombre(),
                    EstadoSolicitud.CONFIRMADA, i.getInicioVigencia(), i.getInicioVigencia(), null, i.getId());
        }
        // Reintento de la misma solicitud: se devuelve la pendiente (idempotente).
        SolicitudVinculo s = solicitudes.findByUsuarioIdAndComunidadIdAndEstado(actor.id(), comunidadId,
                        EstadoSolicitud.PENDIENTE)
                .orElseGet(() -> solicitudes.save(new SolicitudVinculo(actor.id(), comunidadId, ahora)));
        return vista(s, c.getNombre(), actor.nombre());
    }

    @Transactional(readOnly = true)
    public List<SolicitudVista> misSolicitudes() {
        LiderSesion actor = autorizacion.actor();
        return solicitudes.findByUsuarioIdOrderBySolicitadaEnDesc(actor.id()).stream()
                .map(s -> vista(s, nombreDe(s.getComunidadId()), actor.nombre()))
                .toList();
    }

    /** Bandeja del líder: solicitudes pendientes de su comunidad. */
    @Transactional(readOnly = true)
    public List<SolicitudVista> pendientes(Long comunidadId) {
        autorizacion.exigirLiderazgoComunidad(comunidadId);
        String nombre = nombreDe(comunidadId);
        return solicitudes.findByComunidadIdAndEstadoOrderBySolicitadaEnAsc(comunidadId, EstadoSolicitud.PENDIENTE)
                .stream()
                .map(s -> vista(s, nombre, asignaciones.nombreDeCuenta(s.getUsuarioId())))
                .toList();
    }

    /**
     * HU-044: el líder de la comunidad confirma (activando el vínculo de la misma identidad) o rechaza con
     * motivo. Una decisión tardía responde MSG-34.
     */
    @Transactional
    public SolicitudVista decidir(Long solicitudId, DecisionSolicitud d) {
        SolicitudVinculo s = solicitudes.paraActualizar(solicitudId)
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        autorizacion.exigirLiderazgoComunidad(s.getComunidadId());
        Long actor = autorizacion.actor().id();
        Instant ahora = reloj.instant();
        String nombreCuenta = asignaciones.nombreDeCuenta(s.getUsuarioId());
        if (d == null || d.decision() == null) {
            throw ErrorNegocio.campoObligatorio("Decisión", "decision");
        }
        if (d.decision() == Decision.RECHAZAR) {
            s.rechazar(actor, ahora, obligatorio(d.motivo(), "Motivo del rechazo", "motivo"));
            return vista(s, nombreDe(s.getComunidadId()), nombreCuenta);
        }
        if (s.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        Integrante integrante;
        if (d.integranteId() != null) {
            // La cuenta se asocia a la ficha que ya existía: conserva su historial y no se duplica (HU-044).
            integrante = integrantes.paraActualizar(d.integranteId())
                    .filter(i -> i.getComunidadId().equals(s.getComunidadId()) && i.getUsuarioId() == null
                            && i.vigenteEn(ahora))
                    .orElseThrow(() -> ErrorNegocio.campoObligatorio("Integrante sin cuenta de esta comunidad",
                            "integranteId"));
            integrante.vincularCuenta(s.getUsuarioId(), actor, ahora);
        } else {
            String relacion = limpio(d.relacion()) == null ? "Participante" : limpio(d.relacion());
            integrante = integrantes.save(new Integrante(s.getComunidadId(), s.getUsuarioId(), nombreCuenta,
                    relacion, null, null, ahora, actor));
        }
        s.confirmar(actor, ahora, integrante.getId());
        return vista(s, nombreDe(s.getComunidadId()), nombreCuenta);
    }

    private SolicitudVista vista(SolicitudVinculo s, String comunidad, String nombre) {
        return new SolicitudVista(s.getId(), s.getComunidadId(), comunidad, s.getUsuarioId(), nombre, s.getEstado(),
                s.getSolicitadaEn(), s.getDecididaEn(), s.getMotivo(), s.getIntegranteId());
    }

    private String nombreDe(Long comunidadId) {
        return comunidades.findById(comunidadId).map(Comunidad::getNombre).orElse(null);
    }

    private record Validos(String nombre, String relacion, String genero) {
    }

    private Validos validar(DatosIntegrante d) {
        String nombre = obligatorio(d.nombre(), "Nombre", CAMPO_NOMBRE);
        String relacion = obligatorio(d.relacion(), "Relación con la comunidad", "relacion");
        if (d.fechaNacimiento() != null && d.fechaNacimiento().isAfter(LocalDate.now(reloj))) {
            throw ErrorNegocio.campoObligatorio("Fecha de nacimiento (no puede ser futura)", "fechaNacimiento");
        }
        return new Validos(nombre, relacion, limpio(d.genero()));
    }

    private static String obligatorio(String valor, String visible, String clave) {
        String v = limpio(valor);
        if (v == null) {
            throw ErrorNegocio.campoObligatorio(visible, clave);
        }
        return v;
    }

    private static String limpio(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
