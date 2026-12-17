package ec.epn.huertos.acceso;

import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Registro de cuentas de participante y aceptaciones versionadas (HU-021; RF-087 a RF-089 y RF-125; RV2-02).
 * La cuenta nueva tiene perfil normal: sin asignaciones. El alta guarda la cuenta y las tres aceptaciones en una
 * sola transacción; si falta una, no se crea nada (MSG-30).
 */
@Service
@RequiredArgsConstructor
public class ServicioCuentas {

    private static final String CAMPO_USUARIO = "usuario";

    static final int LONGITUD_MINIMA_CONTRASENA = 8;
    private static final Pattern USUARIO_VALIDO = Pattern.compile("[a-z0-9][a-z0-9._-]{2,59}");

    private final UsuarioRepositorio usuarios;
    private final DocumentoVersionRepositorio documentos;
    private final AceptacionRepositorio aceptaciones;
    private final PasswordEncoder codificador;
    private final Clock reloj;

    public record RegistroCuenta(String usuario, String contrasena, String nombre, List<Long> documentosAceptados) {
    }

    public record DocumentoVista(Long id, TipoDocumento tipo, String nombre, String version, String contenido,
                                 Instant vigenteDesde) {
        static DocumentoVista de(DocumentoVersion d) {
            return new DocumentoVista(d.getId(), d.getTipo(), d.getTipo().nombre(), d.getVersion(), d.getContenido(),
                    d.getVigenteDesde());
        }
    }

    public record CuentaCreada(Long id, String usuario, String nombre, List<AceptacionVista> aceptaciones) {
    }

    public record AceptacionVista(TipoDocumento tipo, String version, Instant aceptadaEn) {
    }

    /** Versión vigente de cada uno de los tres documentos, en el orden de {@link TipoDocumento}. */
    @Transactional(readOnly = true)
    public List<DocumentoVista> vigentes() {
        return Arrays.stream(TipoDocumento.values()).map(this::vigente).map(DocumentoVista::de).toList();
    }

    @Transactional
    public CuentaCreada registrar(RegistroCuenta datos) {
        String usuario = datos.usuario() == null ? "" : datos.usuario().trim().toLowerCase(java.util.Locale.ROOT);
        String nombre = datos.nombre() == null ? "" : datos.nombre().trim();
        if (usuario.isEmpty()) {
            throw ErrorNegocio.campoObligatorio("Usuario", CAMPO_USUARIO);
        }
        if (!USUARIO_VALIDO.matcher(usuario).matches()) {
            throw ErrorNegocio.campoObligatorio("Usuario (de 3 a 60 letras minúsculas, números, punto, guion o "
                    + "guion bajo)", CAMPO_USUARIO);
        }
        if (nombre.isEmpty()) {
            throw ErrorNegocio.campoObligatorio("Nombre", "nombre");
        }
        if (datos.contrasena() == null || datos.contrasena().length() < LONGITUD_MINIMA_CONTRASENA) {
            throw ErrorNegocio.campoObligatorio("Contraseña (mínimo 8 caracteres)", "contrasena");
        }
        Set<Long> aceptados = datos.documentosAceptados() == null ? Set.of() : Set.copyOf(datos.documentosAceptados());
        List<DocumentoVersion> exigidos = new ArrayList<>();
        for (TipoDocumento tipo : TipoDocumento.values()) {
            DocumentoVersion vigente = vigente(tipo);
            if (!aceptados.contains(vigente.getId())) {
                throw ErrorNegocio.enCampo(Mensaje.MSG_30, "acepta-" + tipo.name(), tipo.nombre());
            }
            exigidos.add(vigente);
        }
        if (usuarios.findByNombreUsuario(usuario).isPresent()) {
            throw ErrorNegocio.campoObligatorio("Usuario (ese nombre ya está en uso; elige otro)", CAMPO_USUARIO);
        }
        Usuario cuenta = usuarios.save(new Usuario(usuario, codificador.encode(datos.contrasena()), nombre));
        Instant ahora = reloj.instant();
        List<AceptacionVista> constancias = new ArrayList<>();
        for (DocumentoVersion d : exigidos) {
            aceptaciones.save(new Aceptacion(cuenta.getId(), d.getId(), ahora));
            constancias.add(new AceptacionVista(d.getTipo(), d.getVersion(), ahora));
        }
        return new CuentaCreada(cuenta.getId(), cuenta.getNombreUsuario(), cuenta.getNombre(), constancias);
    }

    /** Renovación: registra la aceptación de una versión vigente sin reemplazar las anteriores (RV2-02). */
    @Transactional
    public AceptacionVista aceptarVersion(Long usuarioId, Long documentoVersionId) {
        DocumentoVersion d = documentos.findById(documentoVersionId)
                .filter(doc -> doc.vigenteEn(reloj.instant()))
                .orElseThrow(() -> ErrorNegocio.campoObligatorio("Documento vigente", "documentoVersionId"));
        Instant ahora = reloj.instant();
        if (!aceptaciones.existsByUsuarioIdAndDocumentoVersionId(usuarioId, d.getId())) {
            aceptaciones.save(new Aceptacion(usuarioId, d.getId(), ahora));
        }
        return new AceptacionVista(d.getTipo(), d.getVersion(), ahora);
    }

    /** Versión vigente del documento que la cuenta todavía no aceptó, si la hay. */
    @Transactional(readOnly = true)
    public Optional<DocumentoVersion> aceptacionPendiente(Long usuarioId, TipoDocumento tipo) {
        return pendienteDe(usuarioId, tipo);
    }

    private Optional<DocumentoVersion> pendienteDe(Long usuarioId, TipoDocumento tipo) {
        DocumentoVersion vigente = vigente(tipo);
        return aceptaciones.existsByUsuarioIdAndDocumentoVersionId(usuarioId, vigente.getId())
                ? Optional.empty() : Optional.of(vigente);
    }

    @Transactional(readOnly = true)
    public List<DocumentoVista> pendientes(Long usuarioId) {
        return Arrays.stream(TipoDocumento.values())
                .flatMap(t -> pendienteDe(usuarioId, t).stream())
                .map(DocumentoVista::de)
                .toList();
    }

    /**
     * La función afectada sigue restringida hasta aceptar la versión vigente (HU-021 CA-04): MSG-45 nombra el
     * primer documento pendiente.
     */
    @Transactional(readOnly = true)
    public void exigirAceptacionVigente(Long usuarioId, Collection<TipoDocumento> tipos) {
        for (TipoDocumento tipo : TipoDocumento.values()) {
            if (tipos.contains(tipo) && pendienteDe(usuarioId, tipo).isPresent()) {
                throw ErrorNegocio.de(Mensaje.MSG_45, tipo.nombre());
            }
        }
    }

    /** Versión vigente de un documento (el foro guarda la de sus reglas en cada versión enviada, RV2-20.1). */
    @Transactional(readOnly = true)
    public DocumentoVista vigenteDe(TipoDocumento tipo) {
        return DocumentoVista.de(vigente(tipo));
    }

    /** Nombre visible de cada cuenta pedida (autoría de un aporte del foro, RF-076). */
    @Transactional(readOnly = true)
    public java.util.Map<Long, String> nombres(Collection<Long> usuarioIds) {
        return usuarioIds.isEmpty() ? java.util.Map.of() : usuarios.findAllById(usuarioIds).stream()
                .collect(java.util.stream.Collectors.toMap(Usuario::getId, Usuario::getNombre));
    }

    @Transactional(readOnly = true)
    public List<AceptacionVista> constancias(Long usuarioId) {
        return aceptaciones.findByUsuarioIdOrderByAceptadaEn(usuarioId).stream()
                .map(a -> documentos.findById(a.getDocumentoVersionId())
                        .map(d -> new AceptacionVista(d.getTipo(), d.getVersion(), a.getAceptadaEn())).orElseThrow())
                .toList();
    }

    private DocumentoVersion vigente(TipoDocumento tipo) {
        Instant ahora = reloj.instant();
        return documentos.findByTipoOrderByVigenteDesdeDesc(tipo).stream()
                .filter(d -> d.vigenteEn(ahora))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No hay una versión vigente de " + tipo));
    }
}
