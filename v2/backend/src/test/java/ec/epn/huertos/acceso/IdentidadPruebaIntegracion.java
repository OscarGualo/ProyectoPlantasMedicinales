package ec.epn.huertos.acceso;

import com.jayway.jsonpath.JsonPath;
import ec.epn.huertos.PruebaIntegracion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;

import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** HU-021 (registro con aceptaciones) y HU-001 CA-01 en V2 (la sesión informa las facultades del perfil). */
class IdentidadPruebaIntegracion extends PruebaIntegracion {

    private List<Long> documentosVigentes() throws Exception {
        String r = mvc.perform(get("/api/documentos/vigentes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andReturn().getResponse().getContentAsString();
        List<Number> ids = JsonPath.read(r, "$[*].id");
        return ids.stream().map(Number::longValue).toList();
    }

    private String registro(String usuario, List<Long> aceptados) {
        return """
                {"usuario": "%s", "contrasena": "clave-prueba", "nombre": "Persona nueva",
                 "documentosAceptados": [%s]}""".formatted(usuario,
                aceptados.stream().map(String::valueOf).collect(Collectors.joining(",")));
    }

    private int cuentas() {
        return jdbc.sql("SELECT count(*) FROM usuario").query(Integer.class).single();
    }

    @Test
    @DisplayName("P-V2-01-02101 Alta del perfil normal sin facultades administrativas")
    void p_v2_01_02101() throws Exception {
        mvc.perform(post("/api/cuentas").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(registro("persona.nueva", documentosVigentes())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario").value("persona.nueva"));

        MockHttpSession s = iniciarSesion("persona.nueva");
        mvc.perform(get("/api/sesion").session(s))
                .andExpect(jsonPath("$.autenticado").value(true))
                .andExpect(jsonPath("$.facultades", hasSize(0)))
                .andExpect(jsonPath("$.huertos", hasSize(0)))
                .andExpect(jsonPath("$.pendientes", hasSize(0)));
        mvc.perform(get("/api/huertos/1").session(s)).andExpect(status().isForbidden());
        mvc.perform(get("/api/msp/asignaciones").session(s))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
    }

    @Test
    @DisplayName("P-V2-01-02102 Tres constancias separadas de documento, versión e instante")
    void p_v2_01_02102() throws Exception {
        List<Long> ids = documentosVigentes();
        mvc.perform(post("/api/cuentas").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(registro("persona.dos", ids)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.aceptaciones", hasSize(3)));

        List<Long> aceptadas = jdbc.sql("""
                        SELECT a.documento_version_id FROM aceptacion a JOIN usuario u ON u.id = a.usuario_id
                         WHERE u.usuario = 'persona.dos' AND a.aceptada_en IS NOT NULL ORDER BY 1""")
                .query(Long.class).list();
        assertThat(aceptadas).containsExactlyInAnyOrderElementsOf(ids);
        mvc.perform(get("/api/cuentas/yo/aceptaciones").session(iniciarSesion("persona.dos")))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].version").value("2026-12-demo"));
    }

    @ParameterizedTest(name = "falta {0}")
    @EnumSource(TipoDocumento.class)
    @DisplayName("P-V2-01-02103 MSG-30 identifica el documento faltante y no crea nada")
    void p_v2_01_02103(TipoDocumento faltante) throws Exception {
        String r = mvc.perform(get("/api/documentos/vigentes")).andReturn().getResponse().getContentAsString();
        List<Number> otros = JsonPath.read(r, "$[?(@.tipo != '" + faltante.name() + "')].id");
        List<Long> aceptados = otros.stream().map(Number::longValue).toList();
        int antes = cuentas();
        int aceptacionesAntes = jdbc.sql("SELECT count(*) FROM aceptacion").query(Integer.class).single();

        mvc.perform(post("/api/cuentas").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(registro("persona.parcial", aceptados)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("MSG-30"))
                .andExpect(jsonPath("$.mensaje").value("Revisa y acepta " + faltante.nombre()
                        + " para continuar el registro."));

        assertThat(cuentas()).isEqualTo(antes);
        assertThat(jdbc.sql("SELECT count(*) FROM aceptacion").query(Integer.class).single())
                .isEqualTo(aceptacionesAntes);
    }

    @Test
    @DisplayName("P-V2-01-02104 Nueva versión exigida: MSG-45 hasta registrar la nueva aceptación")
    void p_v2_01_02104() throws Exception {
        jdbc.sql("UPDATE documento_version SET vigente_hasta = '2026-10-15 00:00:00-05' WHERE tipo = 'TERMINOS'")
                .update();
        Long nueva = jdbc.sql("""
                        INSERT INTO documento_version (tipo, version, contenido, vigente_desde)
                        VALUES ('TERMINOS', 'PRUEBA-2', 'Términos renovados de prueba', '2026-10-15 00:00:00-05')
                        RETURNING id""").query(Long.class).single();
        MockHttpSession p1 = iniciarSesion("p1");

        mvc.perform(get("/api/sesion").session(p1))
                .andExpect(jsonPath("$.pendientes", hasSize(1)))
                .andExpect(jsonPath("$.pendientes[0].version").value("PRUEBA-2"));
        mvc.perform(post("/api/comunidades/2/solicitudes").session(p1).with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-45"))
                .andExpect(jsonPath("$.mensaje").value(
                        "Revisa y acepta la versión vigente de los términos de uso para usar esta función."));

        mvc.perform(post("/api/cuentas/yo/aceptaciones").session(p1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"documentoVersionId\": " + nueva + "}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/comunidades/2/solicitudes").session(p1).with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
        // La aceptación anterior se conserva como constancia.
        mvc.perform(get("/api/cuentas/yo/aceptaciones").session(p1)).andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    @DisplayName("HU-001 CA-01 La sesión informa facultades y comunidades por perfil")
    void sesionPorPerfil() throws Exception {
        mvc.perform(get("/api/sesion").session(iniciarSesion("msp1")))
                .andExpect(jsonPath("$.facultades", hasSize(1)))
                .andExpect(jsonPath("$.facultades[0].permiso").value("REVISION_MSP"))
                .andExpect(jsonPath("$.facultades[0].ambitoTerritorial").value("EC/Pichincha"))
                .andExpect(jsonPath("$.huertos", hasSize(0)));
        mvc.perform(get("/api/sesion").session(iniciarSesion("p1")))
                .andExpect(jsonPath("$.facultades", hasSize(0)))
                .andExpect(jsonPath("$.comunidades", hasSize(1)))
                .andExpect(jsonPath("$.comunidades[0].id").value(1));
    }

    @Test
    @DisplayName("P-V2-15-Q0804 MSG-49 tras cinco fallos, también para una cuenta desconocida")
    void p_v2_15_q0804() throws Exception {
        for (String cuenta : new String[]{"l1", "no.existe"}) {
            String malo = "{\"usuario\": \"%s\", \"contrasena\": \"incorrecta\"}".formatted(cuenta);
            for (int i = 0; i < 5; i++) {
                mvc.perform(post("/api/sesion").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(malo))
                        .andExpect(jsonPath("$.codigo").value("MSG-01"));
            }
            mvc.perform(post("/api/sesion").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(malo))
                    .andExpect(status().isTooManyRequests())
                    .andExpect(jsonPath("$.codigo").value("MSG-49"))
                    .andExpect(jsonPath("$.mensaje").value(
                            "No pudimos iniciar la sesión. Espera 2 segundos antes de volver a intentar."));
        }
    }
}
