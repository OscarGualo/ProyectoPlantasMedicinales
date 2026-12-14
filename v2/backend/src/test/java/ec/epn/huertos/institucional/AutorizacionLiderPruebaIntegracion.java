package ec.epn.huertos.institucional;

import com.jayway.jsonpath.JsonPath;
import ec.epn.huertos.PruebaIntegracion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** HU-022, HU-041 y HU-089: autorización del líder por el MSP, selector de huerto y revocación. */
class AutorizacionLiderPruebaIntegracion extends PruebaIntegracion {

    /** PUT /ficha reemplaza la ficha completa: el cambio conserva el territorio del huerto. */
    private static final String CAMBIO = """
            {"revisionEsperada": 1, "nombre": "Nombre alterado", "superficieM2": 25, "provincia": "Pichincha",
             "parroquia": "Parroquia de prueba 1", "latitud": -0.2, "longitud": -78.5}""";

    @Test
    @DisplayName("P-V2-02-02201 La asignación identifica persona, ámbito, referencia, vigencia y actor")
    void p_v2_02_02201() throws Exception {
        MockHttpSession msp = iniciarSesion("msp1");
        mvc.perform(post("/api/msp/asignaciones").session(msp).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuario": "l2", "huertoId": 1, "referencia": "Acta comunal 12/2026",
                                 "hasta": "2027-06-30T23:59:00-05:00"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario").value("l2"))
                .andExpect(jsonPath("$.permiso").value("LIDERAZGO"))
                .andExpect(jsonPath("$.huertoId").value(1))
                .andExpect(jsonPath("$.referencia").value("Acta comunal 12/2026"))
                .andExpect(jsonPath("$.registradaPor").value(6))
                .andExpect(jsonPath("$.hasta").exists())
                .andExpect(jsonPath("$.vigente").value(true));
        mvc.perform(get("/api/huertos/1").session(iniciarSesion("l2"))).andExpect(status().isOk());

        // H2 está en Imbabura, fuera del territorio del representante.
        mvc.perform(post("/api/msp/asignaciones").session(msp).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\": \"l1\", \"huertoId\": 2, \"referencia\": \"Acta\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
        mvc.perform(get("/api/msp/asignaciones").session(msp))
                .andExpect(jsonPath("$.huertos[*].id", hasItem(1)))
                .andExpect(jsonPath("$.huertos[*].id", not(hasItem(2))));
    }

    @Test
    @DisplayName("P-V2-02-02202 Al terminar la vigencia la sesión abierta ya no habilita la operación")
    void p_v2_02_02202() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        mvc.perform(get("/api/huertos/1").session(l1)).andExpect(status().isOk());
        jdbc.sql("UPDATE asignacion SET hasta = '2026-10-31 11:00:00-05' WHERE id = 1").update();
        String antes = nombreHuerto(1);

        mvc.perform(put("/api/huertos/1/ficha").session(l1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(CAMBIO))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-03"));
        assertThat(nombreHuerto(1)).isEqualTo(antes);
        assertThat(jdbc.sql("SELECT registrada_por FROM asignacion WHERE id = 1").query(Long.class).single())
                .isEqualTo(10L);
    }

    @Test
    @DisplayName("P-V2-02-04101 El líder selecciona un huerto propio en borrador, que sigue fuera del mapa")
    void p_v2_02_04101() throws Exception {
        jdbc.sql("""
                INSERT INTO asignacion (usuario_id, permiso, huerto_id, referencia, registrada_por, desde)
                VALUES (1, 'LIDERAZGO', 4, 'PRUEBA · segundo huerto', 10, '2026-01-01 00:00:00-05')""").update();
        MockHttpSession l1 = iniciarSesion("l1");
        mvc.perform(get("/api/sesion").session(l1)).andExpect(jsonPath("$.huertos", hasSize(2)));
        mvc.perform(get("/api/huertos/4").session(l1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicado").value(false))
                .andExpect(jsonPath("$.estado").value("BORRADOR"));
        mvc.perform(get("/api/huertos/4/zonas").session(l1)).andExpect(status().isOk());
        mvc.perform(get("/api/publico/huertos")).andExpect(jsonPath("$[*].id", not(hasItem(4))));
    }

    @Test
    @DisplayName("P-V2-15-04102 Ámbito ajeno: MSG-03 al modificar, MSG-47 al consultar datos de la comunidad")
    void p_v2_15_04102() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        String antes = nombreHuerto(2);
        mvc.perform(put("/api/huertos/2/ficha").session(l1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(CAMBIO))
                .andExpect(jsonPath("$.codigo").value("MSG-03"));
        mvc.perform(get("/api/comunidades/2/integrantes").session(l1))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
        assertThat(nombreHuerto(2)).isEqualTo(antes);
    }

    @Test
    @DisplayName("P-V2-02-08901 La revocación surte efecto en la sesión abierta y conserva la autoría")
    void p_v2_02_08901() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        MockHttpSession msp = iniciarSesion("msp1");
        mvc.perform(put("/api/huertos/1/ficha").session(l1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(CAMBIO))
                .andExpect(status().isOk());

        mvc.perform(post("/api/msp/asignaciones/1/revocacion").session(msp).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(jsonPath("$.codigo").value("MSG-04"))
                .andExpect(jsonPath("$.campo").value("motivo"));
        String r = mvc.perform(post("/api/msp/asignaciones/1/revocacion").session(msp).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motivo\": \"La comunidad eligió a otra persona\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat((Boolean) JsonPath.read(r, "$.vigente")).isFalse();
        assertThat(((Number) JsonPath.read(r, "$.revocadaPor")).longValue()).isEqualTo(6L);

        mvc.perform(put("/api/huertos/1/ficha").session(l1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\": \"Otro\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-03"));
        assertThat(nombreHuerto(1)).isEqualTo("Nombre alterado");
        mvc.perform(get("/api/sesion").session(l1)).andExpect(jsonPath("$.huertos", hasSize(0)));

        // Revocar de nuevo es una decisión tardía.
        mvc.perform(post("/api/msp/asignaciones/1/revocacion").session(msp).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motivo\": \"otra vez\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MSG-34"));
        // Un MSP sin territorio sobre H2 no puede revocar su liderazgo.
        mvc.perform(post("/api/msp/asignaciones/2/revocacion").session(msp).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motivo\": \"x\"}"))
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
    }
}
