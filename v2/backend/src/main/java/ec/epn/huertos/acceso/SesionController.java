package ec.epn.huertos.acceso;

import ec.epn.huertos.acceso.ConsultaAmbitoHuerto.HuertoGestionado;
import ec.epn.huertos.acceso.ConsultaPertenencia.ComunidadVinculada;
import ec.epn.huertos.acceso.ServicioCuentas.DocumentoVista;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.util.List;

/**
 * Inicio y cierre de sesión (HU-001, HU-002). La sesión informa las facultades vigentes, los huertos que la
 * cuenta gestiona, sus comunidades y los documentos por aceptar, para que la interfaz muestre las funciones de
 * su perfil (HU-001 CA-01). El servidor vuelve a comprobar los permisos en cada operación.
 */
@RestController
@RequestMapping("/api/sesion")
@RequiredArgsConstructor
class SesionController {

    private final AuthenticationManager autenticacion;
    private final SecurityContextRepository contextos;
    private final AutorizacionAmbito autorizacion;
    private final ServicioCuentas cuentas;
    private final ConsultaPertenencia pertenencias;
    private final PoliticaReintentos reintentos;
    private final CookieCsrfTokenRepository tokens;
    private final Clock reloj;

    record Credenciales(String usuario, String contrasena) {
    }

    record Facultad(Permiso permiso, Long huertoId, Long comunidadId, String ambitoTerritorial) {
        static Facultad de(Asignacion a) {
            return new Facultad(a.getPermiso(), a.getHuertoId(), a.getComunidadId(), a.getAmbitoTerritorial());
        }
    }

    record Sesion(boolean autenticado, Long id, String usuario, String nombre, List<HuertoGestionado> huertos,
                  List<Facultad> facultades, List<ComunidadVinculada> comunidades, List<DocumentoVista> pendientes) {
        static Sesion anonima() {
            return new Sesion(false, null, null, null, List.of(), List.of(), List.of(), List.of());
        }
    }

    /** Estado de la sesión; también entrega la cookie XSRF-TOKEN a la SPA antes del primer envío. */
    @GetMapping
    Sesion actual() {
        return UsuarioActual.opcional().filter(cuenta -> autorizacion.cuentaActiva(cuenta.id()))
                .map(this::sesionDe).orElseGet(Sesion::anonima);
    }

    @PostMapping
    Sesion iniciar(@RequestBody Credenciales credenciales, HttpServletRequest req, HttpServletResponse res) {
        if (credenciales == null || vacio(credenciales.usuario()) || vacio(credenciales.contrasena())) {
            throw ErrorNegocio.de(Mensaje.MSG_01);
        }
        String usuario = credenciales.usuario().trim();
        String origen = req.getRemoteAddr();
        reintentos.antesDeIntentar(usuario, origen);
        Authentication auth;
        try {
            auth = autenticacion.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
                    usuario, credenciales.contrasena()));
        } catch (AuthenticationException e) {
            // Mismo mensaje para usuario inexistente, contraseña incorrecta o cuenta inactiva (CA-02).
            reintentos.registrarFallo(usuario, origen);
            throw ErrorNegocio.de(Mensaje.MSG_01);
        }
        reintentos.registrarExito(usuario, origen);
        // Nueva sesión tras autenticarse para evitar la fijación de sesión.
        HttpSession anterior = req.getSession(false);
        if (anterior != null) {
            anterior.invalidate();
        }
        req.getSession(true);
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(auth);
        SecurityContextHolder.setContext(contexto);
        contextos.saveContext(contexto, req, res);
        renovarToken(req, res);
        return sesionDe((LiderSesion) auth.getPrincipal());
    }

    /** Cierra la sesión en el servidor: las solicitudes posteriores con esa sesión se rechazan (HU-002 CA-01). */
    @DeleteMapping
    ResponseEntity<Void> cerrar(HttpServletRequest req, HttpServletResponse res) {
        HttpSession sesion = req.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        SecurityContextHolder.clearContext();
        renovarToken(req, res);
        return ResponseEntity.noContent().build();
    }

    private void renovarToken(HttpServletRequest req, HttpServletResponse res) {
        tokens.saveToken(tokens.generateToken(req), req, res);
    }

    private Sesion sesionDe(LiderSesion cuenta) {
        return new Sesion(true, cuenta.id(), cuenta.getUsername(), cuenta.nombre(),
                autorizacion.huertosGestionados(cuenta.id()),
                autorizacion.vigentesDe(cuenta.id()).stream().map(Facultad::de).toList(),
                pertenencias.comunidadesDe(cuenta.id(), reloj.instant()),
                cuentas.pendientes(cuenta.id()));
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }
}
