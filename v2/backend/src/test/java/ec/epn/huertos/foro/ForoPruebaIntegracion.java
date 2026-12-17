package ec.epn.huertos.foro;

import com.jayway.jsonpath.JsonPath;
import ec.epn.huertos.PruebaIntegracion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Foro y moderación (F8; I2-07, M11). Con los datos del doc 05 §7: p1 pertenece a la comunidad 1 (su líder es l1,
 * por H1) y mod1 modera el país entero. Cada caso agrega a p2, participante de la comunidad 2 (su líder es l2, por H2).
 */
class ForoPruebaIntegracion extends PruebaIntegracion {

    private static final String MSG_40 = "Tu aporte está pendiente de revisión por el líder de tu comunidad.";

    /** p2: cuenta activa de la comunidad 2 con las versiones vigentes aceptadas (o sin ellas). */
    private void participanteC2(boolean aceptoReglas) {
        jdbc.sql("""
                INSERT INTO usuario (id, usuario, hash_contrasena, nombre, activo)
                VALUES (11, 'p2', crypt('clave-prueba', gen_salt('bf', 4)), 'Participante 2', TRUE)""").update();
        jdbc.sql("""
                INSERT INTO integrante (id, comunidad_id, usuario_id, nombre, relacion, inicio_vigencia)
                VALUES (3, 2, 11, 'Participante 2', 'Vecina', '2026-10-01 10:00:00-05')""").update();
        jdbc.sql("""
                INSERT INTO aceptacion (usuario_id, documento_version_id, aceptada_en)
                SELECT 11, d.id, '2026-10-01 10:00:00-05' FROM documento_version d
                 WHERE d.vigente_hasta IS NULL AND (:reglas OR d.tipo <> 'REGLAS_FORO')""")
                .param("reglas", aceptoReglas).update();
    }

    private ResultActions enviarTema(MockHttpSession s, long comunidad, String titulo, String contenido)
            throws Exception {
        return mvc.perform(post("/api/foro/temas").session(s).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"comunidadId": %d, "titulo": "%s", "contenido": "%s"}"""
                        .formatted(comunidad, titulo, contenido)));
    }

    private long tema(MockHttpSession s, long comunidad, String titulo, String contenido) throws Exception {
        return id(enviarTema(s, comunidad, titulo, contenido).andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje").value(MSG_40)));
    }

    private long respuesta(MockHttpSession s, long tema, long comunidad, String contenido) throws Exception {
        return id(mvc.perform(post("/api/foro/temas/" + tema + "/respuestas").session(s).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comunidadId\": %d, \"contenido\": \"%s\"}".formatted(comunidad, contenido)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.aporte.versiones[0].estado").value("PENDIENTE")));
    }

    private long id(ResultActions r) throws Exception {
        return ((Number) JsonPath.read(r.andReturn().getResponse().getContentAsString(), "$.aporte.id")).longValue();
    }

    private ResultActions decidir(MockHttpSession s, long aporte, String tipo, String motivo) throws Exception {
        String cuerpo = motivo == null ? "{\"tipo\": \"%s\"}".formatted(tipo)
                : "{\"tipo\": \"%s\", \"motivo\": \"%s\"}".formatted(tipo, motivo);
        return mvc.perform(post("/api/foro/aportes/" + aporte + "/decision").session(s).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private ResultActions retirar(MockHttpSession s, long aporte, String regla, String motivo) throws Exception {
        return mvc.perform(post("/api/foro/aportes/" + aporte + "/retiro").session(s).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reglaAplicada\": \"%s\", \"motivo\": \"%s\"}".formatted(regla, motivo)));
    }

    private ResultActions editar(MockHttpSession s, long aporte, int versionEsperada, String titulo, String contenido)
            throws Exception {
        return mvc.perform(put("/api/foro/aportes/" + aporte).session(s).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"versionEsperada\": %d, \"titulo\": \"%s\", \"contenido\": \"%s\"}"
                        .formatted(versionEsperada, titulo, contenido)));
    }

    private String publico() throws Exception {
        return mvc.perform(get("/api/publico/foro")).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString();
    }

    private List<Long> idsPublicos() throws Exception {
        List<Number> ids = JsonPath.read(publico(), "$[*].id");
        return ids.stream().map(Number::longValue).toList();
    }

    private long publicadoYa(MockHttpSession autor, MockHttpSession lider, long comunidad, String titulo)
            throws Exception {
        long t = tema(autor, comunidad, titulo, "Experiencia de " + titulo);
        decidir(lider, t, "APROBADA", null).andExpect(status().isCreated());
        return t;
    }

    @Test
    @DisplayName("P-V2-11-03801 / 03901 / 07001 Tema pendiente fuera del foro público hasta que su líder lo aprueba")
    void proponer_y_aprobar() throws Exception {
        MockHttpSession p1 = iniciarSesion("p1");
        long t = tema(p1, 1, "Riego en verano", "Regamos temprano para evitar la evaporación.");
        assertThat(idsPublicos()).isEmpty();

        // El líder de otra comunidad no decide (MSG-47); la bandeja de l1 la muestra.
        decidir(iniciarSesion("l2"), t, "APROBADA", null).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
        MockHttpSession l1 = iniciarSesion("l1");
        mvc.perform(get("/api/foro/pendientes").session(l1)).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].aporteId").value(t))
                .andExpect(jsonPath("$[0].autor").value("Participante 1"))
                .andExpect(jsonPath("$[0].comunidad").value("Comunidad de prueba 1"));

        decidir(l1, t, "APROBADA", null).andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("APROBADA"))
                .andExpect(jsonPath("$.actor").value("Líder 1"))
                .andExpect(jsonPath("$.decididaEn").isNotEmpty());
        mvc.perform(get("/api/publico/foro")).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(t))
                .andExpect(jsonPath("$[0].tema").value("Riego en verano"))
                .andExpect(jsonPath("$[0].texto").value("Regamos temprano para evitar la evaporación."))
                .andExpect(jsonPath("$[0].autor").value("Participante 1"))
                .andExpect(jsonPath("$[0].comunidad").value("Comunidad de prueba 1"))
                .andExpect(jsonPath("$[0].publicadoEn").isNotEmpty());
        mvc.perform(get("/api/foro/pendientes").session(l1)).andExpect(jsonPath("$", hasSize(0)));

        // Repetir la misma decisión devuelve la registrada; cambiarla responde MSG-34.
        decidir(l1, t, "APROBADA", null).andExpect(status().isCreated());
        decidir(l1, t, "RECHAZADA", "Otro criterio").andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MSG-34"));
        assertThat(jdbc.sql("SELECT count(*) FROM decision_foro").query(Integer.class).single()).isEqualTo(1);
    }

    @Test
    @DisplayName("P-V2-11-07101 Respuesta de C2 a un tema de C1: la decide el líder de C2")
    void respuesta_entre_comunidades() throws Exception {
        participanteC2(true);
        MockHttpSession l1 = iniciarSesion("l1");
        MockHttpSession l2 = iniciarSesion("l2");
        long t = publicadoYa(iniciarSesion("p1"), l1, 1, "Secado de hojas");
        long r = respuesta(iniciarSesion("p2"), t, 2, "Nosotros secamos a la sombra.");

        mvc.perform(get("/api/foro/pendientes").session(l1)).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/foro/pendientes").session(l2)).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].aporteId").value(r))
                .andExpect(jsonPath("$[0].esRespuesta").value(true))
                .andExpect(jsonPath("$[0].tema").value("Secado de hojas"));
        decidir(l1, r, "APROBADA", null).andExpect(status().isForbidden());
        assertThat(idsPublicos()).containsExactly(t);

        decidir(l2, r, "APROBADA", null).andExpect(status().isCreated());
        mvc.perform(get("/api/publico/foro")).andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[1].id").value(r))
                .andExpect(jsonPath("$[1].temaId").value(t))
                .andExpect(jsonPath("$[1].tema").value("Secado de hojas"))
                .andExpect(jsonPath("$[1].comunidad").value("Comunidad de prueba 2"));

        // No se responde a una respuesta ni a un tema sin publicar.
        long pendiente = tema(iniciarSesion("p1"), 1, "Sin publicar", "Aún pendiente");
        for (long padre : new long[]{r, pendiente}) {
            mvc.perform(post("/api/foro/temas/" + padre + "/respuestas").session(iniciarSesion("p2")).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"comunidadId\": 2, \"contenido\": \"Respuesta\"}"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    @DisplayName("P-V2-11-07201 / 07301 / 07302 Rechazo motivado privado y estados de los aportes propios")
    void rechazo_y_estado_propio() throws Exception {
        participanteC2(true);
        MockHttpSession p1 = iniciarSesion("p1");
        MockHttpSession l1 = iniciarSesion("l1");
        long publicado = publicadoYa(p1, l1, 1, "Abonos caseros");
        long rechazado = tema(p1, 1, "Infusión que cura", "Esta infusión cura la gripe.");
        long pendiente = respuesta(p1, publicado, 1, "Usamos compost de cocina.");
        long ajena = tema(iniciarSesion("p2"), 2, "Tema ajeno", "Pendiente de otra comunidad");

        // El rechazo exige motivo (MSG-04) y deja la versión privada.
        decidir(l1, rechazado, "RECHAZADA", null).andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.codigo").value("MSG-04"));
        String motivo = "Indicación medicinal sin fuente institucional autorizada";
        decidir(l1, rechazado, "RECHAZADA", motivo).andExpect(status().isCreated())
                .andExpect(jsonPath("$.reglaAplicada").value(ServicioForo.REGLA_REVISION))
                .andExpect(jsonPath("$.motivo").value(motivo));
        assertThat(idsPublicos()).containsExactly(publicado);

        String mios = mvc.perform(get("/api/yo/aportes").session(p1)).andExpect(status().isOk())
                .andExpect(jsonPath("$.aportes", hasSize(3)))
                .andExpect(jsonPath("$.reglasAceptadas").value(true))
                .andExpect(jsonPath("$.reglas.tipo").value("REGLAS_FORO"))
                .andReturn().getResponse().getContentAsString();
        assertThat(this.<String>uno(mios, "$.aportes[?(@.id == " + publicado + ")].versiones[0].estado"))
                .isEqualTo("PUBLICADA");
        assertThat(this.<String>uno(mios, "$.aportes[?(@.id == " + pendiente + ")].versiones[0].estado"))
                .isEqualTo("PENDIENTE");
        assertThat(this.<String>uno(mios, "$.aportes[?(@.id == " + rechazado + ")].versiones[0].estado"))
                .isEqualTo("RECHAZADA");
        assertThat(this.<String>uno(mios, "$.aportes[?(@.id == " + rechazado + ")].versiones[0].mensaje"))
                .isEqualTo("Tu aporte requiere cambios: " + motivo + ".");
        assertThat(this.<Boolean>uno(mios, "$.aportes[?(@.id == " + rechazado + ")].visible")).isFalse();
        List<Number> ids = JsonPath.read(mios, "$.aportes[*].id");
        assertThat(ids.stream().map(Number::longValue).toList())
                .isNotEmpty()
                .contains(pendiente, rechazado)
                .doesNotContain(ajena);

        // El rechazado se corrige con una nueva versión que vuelve a la bandeja del líder.
        editar(p1, rechazado, 1, "Infusión de manzanilla", "Así preparamos la infusión, según la ficha del MSP.")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value(MSG_40))
                .andExpect(jsonPath("$.aporte.versiones", hasSize(2)));
        mvc.perform(get("/api/foro/pendientes").session(l1)).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("P-V2-11-07401 La edición queda pendiente y la versión aprobada sigue visible")
    void edicion_pendiente() throws Exception {
        MockHttpSession p1 = iniciarSesion("p1");
        MockHttpSession l1 = iniciarSesion("l1");
        long t = publicadoYa(p1, l1, 1, "Semillas propias");

        editar(p1, t, 1, "Semillas propias (actualizado)", "Ahora guardamos semillas en frascos.")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aporte.versionPublicada").value(1))
                .andExpect(jsonPath("$.aporte.versiones[1].estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.aporte.editable").value(false));
        mvc.perform(get("/api/publico/foro")).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].tema").value("Semillas propias"))
                .andExpect(jsonPath("$[0].texto").value("Experiencia de Semillas propias"));

        // Otra edición espera la decisión; una versión esperada vieja responde MSG-34.
        editar(p1, t, 2, "Otra", "Otra edición").andExpect(status().isBadRequest());
        editar(p1, t, 1, "Otra", "Otra edición").andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MSG-34"));
        // Solo el autor edita su aporte.
        editar(l1, t, 2, "Ajena", "Edición ajena").andExpect(status().isForbidden());

        mvc.perform(get("/api/foro/pendientes").session(l1))
                .andExpect(jsonPath("$[0].numero").value(2))
                .andExpect(jsonPath("$[0].tituloPublicado").value("Semillas propias"));
        decidir(l1, t, "APROBADA", null).andExpect(status().isCreated());
        mvc.perform(get("/api/publico/foro")).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].tema").value("Semillas propias (actualizado)"))
                .andExpect(jsonPath("$[0].texto").value("Ahora guardamos semillas en frascos."));
    }

    @Test
    @DisplayName("P-V2-11-07501 / 07502 El retiro del moderador saca el tema y sus respuestas y conserva el historial")
    void retiro_del_moderador() throws Exception {
        participanteC2(true);
        MockHttpSession p1 = iniciarSesion("p1");
        MockHttpSession l1 = iniciarSesion("l1");
        MockHttpSession l2 = iniciarSesion("l2");
        long t = publicadoYa(p1, l1, 1, "Remedio sin respaldo");
        long r = respuesta(iniciarSesion("p2"), t, 2, "Gracias por compartir.");
        decidir(l2, r, "APROBADA", null).andExpect(status().isCreated());
        long otro = publicadoYa(p1, l1, 1, "Tema que sigue");
        assertThat(idsPublicos()).containsExactlyInAnyOrder(t, r, otro);

        String regla = "RV2-20.4 · Indicación medicinal";
        String motivo = "Atribuye un efecto curativo sin fuente institucional autorizada";
        // El líder no modera; el moderador exige la regla aplicada.
        retirar(l1, t, regla, motivo).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
        MockHttpSession mod1 = iniciarSesion("mod1");
        retirar(mod1, t, " ", motivo).andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.codigo").value("MSG-04"));

        retirar(mod1, t, regla, motivo).andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("RETIRADA"))
                .andExpect(jsonPath("$.reglaAplicada").value(regla))
                .andExpect(jsonPath("$.motivo").value(motivo))
                .andExpect(jsonPath("$.actor").value("Moderador 1"));
        assertThat(idsPublicos()).containsExactly(otro);
        // Repetir el retiro devuelve el registrado.
        retirar(mod1, t, regla, motivo).andExpect(status().isCreated());
        assertThat(jdbc.sql("SELECT count(*) FROM decision_foro WHERE tipo = 'RETIRADA'").query(Integer.class)
                .single()).isEqualTo(1);

        // Historial autorizado del autor: la versión retirada conserva regla y motivo; ya no se edita.
        String mios = mvc.perform(get("/api/yo/aportes").session(p1)).andReturn().getResponse().getContentAsString();
        assertThat(this.<String>uno(mios, "$.aportes[?(@.id == " + t + ")].versiones[0].estado"))
                .isEqualTo("RETIRADA");
        assertThat(this.<String>uno(mios, "$.aportes[?(@.id == " + t + ")].versiones[0].motivo")).isEqualTo(motivo);
        assertThat(this.<Boolean>uno(mios, "$.aportes[?(@.id == " + t + ")].editable")).isFalse();
        editar(p1, t, 1, "Reintento", "Reintento").andExpect(status().isBadRequest());
        // La respuesta dependiente sale de la consulta y no puede editarse ni aprobarse de nuevo.
        String deP2 = mvc.perform(get("/api/yo/aportes").session(iniciarSesion("p2"))).andReturn().getResponse()
                .getContentAsString();
        assertThat(this.<Boolean>uno(deP2, "$.aportes[?(@.id == " + r + ")].visible")).isFalse();
        // No se retira un aporte sin publicar.
        long pendiente = tema(p1, 1, "Pendiente", "Aún sin decisión");
        retirar(mod1, pendiente, regla, motivo).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("P-V2-11-07002 · RV2-20.1 Sin reglas aceptadas MSG-45; sin pertenencia MSG-47; sin sesión MSG-02")
    void habilitacion() throws Exception {
        participanteC2(false);
        MockHttpSession p2 = iniciarSesion("p2");
        enviarTema(p2, 2, "Tema", "Contenido").andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-45"));
        mvc.perform(get("/api/yo/aportes").session(p2)).andExpect(jsonPath("$.reglasAceptadas").value(false))
                .andExpect(jsonPath("$.comunidades[0].nombre").value("Comunidad de prueba 2"));

        // p1 no pertenece a la comunidad 2.
        enviarTema(iniciarSesion("p1"), 2, "Tema", "Contenido").andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
        enviarTema(iniciarSesion("p1"), 1, " ", "Contenido").andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.codigo").value("MSG-04"));

        mvc.perform(get("/api/yo/aportes")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("MSG-02"));
        mvc.perform(get("/api/publico/foro").param("tamano", "51")).andExpect(status().isBadRequest());
        assertThat(jdbc.sql("SELECT count(*) FROM aporte").query(Integer.class).single()).isZero();
    }

    private <T> T uno(String json, String ruta) {
        List<T> valores = JsonPath.read(json, ruta);
        assertThat(valores).hasSize(1);
        return valores.getFirst();
    }
}
