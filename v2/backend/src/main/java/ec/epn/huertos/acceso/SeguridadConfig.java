package ec.epn.huertos.acceso;

import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.comun.RespuestaError;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

/**
 * Seguridad (AD-V2-02, AD-V2-03): sesión con cookie en el servidor, protección CSRF para la SPA del mismo
 * origen y respuestas de error con el catálogo MSG. El registro de participantes y los textos vigentes son
 * públicos; el permiso por ámbito se resuelve en cada servicio con {@link AutorizacionAmbito}.
 */
@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
public class SeguridadConfig {

    /**
     * Cookie XSRF-TOKEN legible por la SPA (patrón de Spring Security para SPA del mismo origen): cliente.ts la lee y
     * la devuelve en X-XSRF-TOKEN. No contiene credenciales: la sesión viaja en JSESSIONID, que sí es HttpOnly, y el
     * token se rota al ingresar y cerrar sesión (P-063). Revisado para java:S3330 en
     * docs/v2/Calidad_SonarQube_V2_techmOS.md.
     */
    @Bean
    CookieCsrfTokenRepository repositorioCsrf() {
        CookieCsrfTokenRepository tokens = CookieCsrfTokenRepository.withHttpOnlyFalse(); // NOSONAR java:S3330 revisado
        tokens.setCookieCustomizer(c -> c.path("/").sameSite("Lax"));
        return tokens;
    }

    @Bean
    SecurityFilterChain cadenaSeguridad(HttpSecurity http, JsonMapper json,
                                        SecurityContextRepository contextos,
                                        CookieCsrfTokenRepository tokens) {
        http
                // Toda escritura exige el token, incluida la restauración del perfil e2e (diseño detallado: control
                // CSRF en las escrituras que usan sesión). El arnés Playwright obtiene el token antes de restaurar.
                .csrf(csrf -> csrf
                        .csrfTokenRepository(tokens)
                        // La SPA envía en X-XSRF-TOKEN el mismo valor que lee de la cookie XSRF-TOKEN.
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .addFilterAfter(new CargarTokenCsrf(), BasicAuthenticationFilter.class)
                .securityContext(c -> c.securityContextRepository(contextos))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/api/sesion").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/documentos/vigentes").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/cuentas").permitAll()
                        .requestMatchers("/api/publico/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/fotos/**").permitAll()
                        // El clip decide su visibilidad en cada solicitud (privado o galería del huerto público).
                        .requestMatchers(HttpMethod.GET, "/api/clips/**").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                .exceptionHandling(e -> e
                        // Sin sesión válida: MSG-02 (HU-002, CA-02).
                        .authenticationEntryPoint((req, res, ex) -> escribir(res, json, Mensaje.MSG_02))
                        // Una solicitud reenviada tras cerrar sesión suele fallar primero en el CSRF:
                        // sin sesión se informa MSG-02. Con sesión se distingue el fallo del token.
                        .accessDeniedHandler((req, res, ex) -> escribir(res, json, mensajeDenegado(ex))));
        return http.build();
    }

    private static Mensaje mensajeDenegado(Exception ex) {
        if (UsuarioActual.opcional().isEmpty()) {
            return Mensaje.MSG_02;
        }
        return ex instanceof CsrfException ? Mensaje.MSG_26 : Mensaje.MSG_03;
    }

    @Bean
    SecurityContextRepository repositorioContextos() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    PasswordEncoder codificadorContrasenas() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager gestorAutenticacion(UserDetailsService usuarios, PasswordEncoder codificador) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider(usuarios);
        proveedor.setPasswordEncoder(codificador);
        return new ProviderManager(proveedor);
    }

    private static void escribir(HttpServletResponse res, JsonMapper json, Mensaje mensaje) throws IOException {
        res.setStatus(mensaje.estadoHttp().value());
        res.setCharacterEncoding("UTF-8");
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        json.writeValue(res.getOutputStream(), RespuestaError.de(mensaje));
    }

    /** Fuerza la emisión de la cookie XSRF-TOKEN en cada respuesta para que la SPA pueda leerla. */
    static final class CargarTokenCsrf extends OncePerRequestFilter {
        @Override
        protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                throws ServletException, IOException {
            CsrfToken token = (CsrfToken) req.getAttribute(CsrfToken.class.getName());
            if (token != null) {
                token.getToken();
            }
            chain.doFilter(req, res);
        }
    }
}
