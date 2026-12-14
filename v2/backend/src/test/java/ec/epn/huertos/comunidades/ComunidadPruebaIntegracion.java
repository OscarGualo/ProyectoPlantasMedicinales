package ec.epn.huertos.comunidades;

import com.jayway.jsonpath.JsonPath;
import ec.epn.huertos.PruebaIntegracion;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** HU-023, HU-024 y HU-043 a HU-046: comunidad, integrantes y vínculos. */
class ComunidadPruebaIntegracion extends PruebaIntegracion {

    @Autowired
    private ServicioComunidades servicio;

    private String enviar(MockHttpSession s, String ruta, String cuerpo, int estado) throws Exception {
        return mvc.perform(post(ruta).session(s).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().is(estado))
                .andReturn().getResponse().getContentAsString();
    }

    private int contar(String sql) {
        return jdbc.sql(sql).query(Integer.class).single();
    }

    @Test
    @DisplayName("P-V2-01-02301 Alta vinculada: comunidad y huerto en borrador; un segundo huerto conserva ambos")
    void p_v2_01_02301() throws Exception {
        MockHttpSession alta = iniciarSesion("alta1");
        String r = enviar(alta, "/api/comunidades", """
                {"nombre": "Comunidad nueva", "nombreHuerto": "Huerto inicial", "provincia": "Pichincha",
                 "parroquia": "Conocoto", "contactoResponsable": "privado@ejemplo.ec"}""", 201);
        Number comunidad = JsonPath.read(r, "$.comunidadId");
        Number huerto = JsonPath.read(r, "$.huertoId");

        // Borrador: revisión 1 con autor y sin publicación (RV2-03).
        assertThat(jdbc.sql("SELECT count(*) FROM huerto_publico WHERE huerto_id = :id").param("id", huerto)
                .query(Integer.class).single()).isZero();
        assertThat(jdbc.sql("SELECT count(*) FROM revision_huerto WHERE huerto_id = :id AND numero = 1 AND creada_por = 8")
                .param("id", huerto).query(Integer.class).single()).isEqualTo(1);
        assertThat(jdbc.sql("SELECT comunidad_id FROM huerto WHERE id = :id").param("id", huerto)
                .query(Long.class).single()).isEqualTo(comunidad.longValue());
        assertThat(contar("SELECT count(*) FROM asignacion WHERE permiso = 'LIDERAZGO' AND comunidad_id = "
                + comunidad + " AND usuario_id = 8")).isEqualTo(1);

        String r2 = enviar(alta, "/api/comunidades/" + comunidad + "/huertos", """
                {"nombre": "Huerto segundo", "provincia": "Pichincha"}""", 201);
        Number segundo = JsonPath.read(r2, "$.huertoId");
        mvc.perform(get("/api/sesion").session(alta))
                .andExpect(jsonPath("$.huertos", hasSize(2)))
                .andExpect(jsonPath("$.huertos[*].id", hasItem(huerto.intValue())))
                .andExpect(jsonPath("$.huertos[*].id", hasItem(segundo.intValue())));
        // El huerto en borrador queda fuera del mapa público.
        mvc.perform(get("/api/publico/huertos"))
                .andExpect(jsonPath("$[*].id", not(hasItem(huerto.intValue()))));
    }

    @Test
    @DisplayName("HU-023 Fuera del territorio de la facultad de alta: MSG-47 y nada se crea")
    void altaFueraDeAmbito() throws Exception {
        int antes = contar("SELECT count(*) FROM comunidad");
        String cuerpo = """
                {"nombre": "Comunidad ajena", "nombreHuerto": "Huerto", "provincia": "Azuay"}""";
        mvc.perform(post("/api/comunidades").session(iniciarSesion("alta1")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
        mvc.perform(post("/api/comunidades").session(iniciarSesion("l1")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo.replace("Azuay", "Pichincha")))
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
        assertThat(contar("SELECT count(*) FROM comunidad")).isEqualTo(antes);
    }

    @Test
    @DisplayName("P-V2-01-02401 Integrante sin cuenta vinculado a la comunidad")
    void p_v2_01_02401() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        enviar(l1, "/api/comunidades/1/integrantes", """
                {"nombre": "Abuela Rosa", "relacion": "Familiar", "fechaNacimiento": "1950-03-02"}""", 201);
        mvc.perform(get("/api/comunidades/1/integrantes").session(l1))
                .andExpect(jsonPath("$[?(@.nombre == 'Abuela Rosa')].conCuenta").value(false));
        // Los datos de integrantes son privados: un participante y otro líder no los consultan.
        mvc.perform(get("/api/comunidades/1/integrantes").session(iniciarSesion("p1")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
        mvc.perform(get("/api/comunidades/1/integrantes").session(iniciarSesion("l2")))
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
    }

    @Test
    @DisplayName("P-V2-01-04301 La solicitud queda pendiente, sin vínculo, y la ve el líder correspondiente")
    void p_v2_01_04301() throws Exception {
        MockHttpSession p1 = iniciarSesion("p1");
        enviar(p1, "/api/comunidades/2/solicitudes", "", 201);
        // Reintentar devuelve la misma solicitud pendiente.
        enviar(p1, "/api/comunidades/2/solicitudes", "", 201);
        assertThat(contar("SELECT count(*) FROM solicitud_vinculo WHERE usuario_id = 7")).isEqualTo(1);

        mvc.perform(get("/api/comunidades/2/solicitudes").session(iniciarSesion("l2")))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Participante 1"));
        mvc.perform(get("/api/comunidades/2/solicitudes").session(iniciarSesion("l1")))
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
        mvc.perform(get("/api/sesion").session(p1))
                .andExpect(jsonPath("$.comunidades[*].id", not(hasItem(2))));
    }

    @Test
    @DisplayName("P-V2-01-04401 Confirmar asocia la cuenta al integrante existente sin duplicarlo")
    void p_v2_01_04401() throws Exception {
        MockHttpSession p1 = iniciarSesion("p1");
        Number solicitud = JsonPath.read(enviar(p1, "/api/comunidades/2/solicitudes", "", 201), "$.id");
        MockHttpSession l2 = iniciarSesion("l2");
        Number integrante = JsonPath.read(enviar(l2, "/api/comunidades/2/integrantes",
                "{\"nombre\": \"Participante 1\", \"relacion\": \"Vecino\"}", 201), "$.id");
        int fichas = contar("SELECT count(*) FROM integrante WHERE comunidad_id = 2");

        String r = enviar(l2, "/api/solicitudes/" + solicitud + "/decision",
                "{\"decision\": \"CONFIRMAR\", \"integranteId\": " + integrante + "}", 200);
        assertThat((String) JsonPath.read(r, "$.estado")).isEqualTo("CONFIRMADA");
        assertThat(((Number) JsonPath.read(r, "$.integranteId")).longValue()).isEqualTo(integrante.longValue());
        assertThat(contar("SELECT count(*) FROM integrante WHERE comunidad_id = 2")).isEqualTo(fichas);
        mvc.perform(get("/api/sesion").session(p1)).andExpect(jsonPath("$.comunidades[*].id", hasItem(2)));

        // Decisión tardía sobre una solicitud ya resuelta.
        mvc.perform(post("/api/solicitudes/" + solicitud + "/decision").session(l2).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\": \"RECHAZAR\", \"motivo\": \"x\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MSG-34"));
    }

    @Test
    @DisplayName("HU-044 Rechazar exige motivo")
    void rechazoConMotivo() throws Exception {
        Number solicitud = JsonPath.read(enviar(iniciarSesion("p1"), "/api/comunidades/2/solicitudes", "", 201), "$.id");
        MockHttpSession l2 = iniciarSesion("l2");
        mvc.perform(post("/api/solicitudes/" + solicitud + "/decision").session(l2).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\": \"RECHAZAR\"}"))
                .andExpect(jsonPath("$.codigo").value("MSG-04"))
                .andExpect(jsonPath("$.campo").value("motivo"));
        enviar(l2, "/api/solicitudes/" + solicitud + "/decision",
                "{\"decision\": \"RECHAZAR\", \"motivo\": \"No reside en la comunidad\"}", 200);
    }

    @Test
    @DisplayName("P-V2-01-04501 Corregir la ficha conserva la identidad y registra actor e instante")
    void p_v2_01_04501() throws Exception {
        mvc.perform(put("/api/integrantes/2").session(iniciarSesion("l1")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\": \"Integrante corregido\", \"relacion\": \"Hija\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nombre").value("Integrante corregido"))
                .andExpect(jsonPath("$.actualizadoPor").value(1))
                .andExpect(jsonPath("$.actualizadoEn").exists());
        mvc.perform(put("/api/integrantes/2").session(iniciarSesion("l2")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\": \"Ajeno\", \"relacion\": \"x\"}"))
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
    }

    @Test
    @DisplayName("P-V2-01-04601 Tras la baja no se admiten atribuciones nuevas y el historial se conserva")
    void p_v2_01_04601() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        enviar(l1, "/api/integrantes/1/baja", "", 200);

        mvc.perform(get("/api/comunidades/1/integrantes").session(l1))
                .andExpect(jsonPath("$[?(@.id == 1)].vigente").value(false))
                .andExpect(jsonPath("$[?(@.id == 1)].finVigencia").exists());
        mvc.perform(get("/api/sesion").session(iniciarSesion("p1"))).andExpect(jsonPath("$.comunidades", hasSize(0)));

        ErrorNegocio e = catchThrowableOfType(ErrorNegocio.class,
                () -> servicio.exigirIntegranteVigente(1L, 1L, Instant.parse("2026-10-31T18:00:00Z")));
        assertThat(e.mensaje()).isEqualTo(Mensaje.MSG_47);
        assertThat(servicio.exigirIntegranteVigente(2L, 1L, Instant.parse("2026-10-31T18:00:00Z")).getId()).isEqualTo(2L);

        mvc.perform(post("/api/integrantes/1/baja").session(l1).with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MSG-34"));
    }
}
