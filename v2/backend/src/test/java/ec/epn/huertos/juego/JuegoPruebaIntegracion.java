package ec.epn.huertos.juego;

import com.jayway.jsonpath.JsonPath;
import ec.epn.huertos.PruebaIntegracion;
import ec.epn.huertos.fotos.ImagenesPrueba;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Juego, progreso y ranking (F7; I2-06). Recorre las transiciones de puntaje del Anexo C §2.1 con H1 (10 puntos
 * verificados por la misión de preparación) frente a H2 (20 por su siembra), y el progreso de la persona participante.
 */
class JuegoPruebaIntegracion extends PruebaIntegracion {

    private static final String DATOS_PREPARACION =
            "{\"manejoMaleza\": \"Retirada y esparcida\", \"remocion\": \"MANUAL\", \"disposicion\": \"CAMELLONES\"}";
    private static final String DATOS_SIEMBRA =
            "{\"tecnica\": \"SEMILLAS\", \"ritual\": \"Ritual al salir el sol\", \"senaleticaColocada\": true}";

    private static MockMultipartFile foto(byte[] b) {
        return new MockMultipartFile("foto", "f.jpg", "image/jpeg", b);
    }

    private static byte[] otraImagen() {
        byte[] base = ImagenesPrueba.f1();
        byte[] b = java.util.Arrays.copyOf(base, base.length + 1);
        b[b.length - 1] = 7;
        return b;
    }

    private long id(ResultActions r) throws Exception {
        return ((Number) JsonPath.read(r.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }

    private ResultActions registrar(MockHttpSession s, long huerto, Map<String, String> campos) throws Exception {
        MockMultipartHttpServletRequestBuilder b = multipart("/api/huertos/" + huerto + "/actividades");
        b.file(foto(ImagenesPrueba.f1()));
        campos.forEach(b::param);
        b.param("claveEnvio", UUID.randomUUID().toString());
        return mvc.perform(b.session(s).with(csrf()));
    }

    private long preparacion(MockHttpSession s, long huerto, long zona, String fecha) throws Exception {
        long actividad = id(registrar(s, huerto, Map.of("etapa", "PREPARACION", "zonaId", String.valueOf(zona),
                "fechaHecho", fecha, "datos", DATOS_PREPARACION)).andExpect(status().isCreated()));
        revisarPendientes(s, actividad);
        return actividad;
    }

    private long siembra(MockHttpSession s, long huerto, long cultivo, long prep, String fecha) throws Exception {
        return id(registrar(s, huerto, Map.of("etapa", "SIEMBRA", "cultivoId", String.valueOf(cultivo),
                "fechaHecho", fecha, "preparacionId", String.valueOf(prep), "datos", DATOS_SIEMBRA))
                .andExpect(status().isCreated()));
    }

    /** Marca «cumple» en los controles humanos pendientes de la versión vigente. */
    private void revisarPendientes(MockHttpSession s, long actividad) throws Exception {
        String c = mvc.perform(get("/api/actividades/" + actividad + "/checklist").session(s))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        int version = JsonPath.read(c, "$.version");
        List<String> codigos = JsonPath.read(c,
                "$.items[?(@.tipoControl == 'HUMANO' && @.resultado == 'PENDIENTE')].codigo");
        String resultados = codigos.stream().map(x -> "{\"codigo\": \"" + x + "\", \"resultado\": \"CUMPLE\"}")
                .collect(Collectors.joining(", "));
        mvc.perform(put("/api/actividades/" + actividad + "/checklist").session(s).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"versionEsperada\": " + version + ", \"resultados\": [" + resultados + "]}"))
                .andExpect(status().isOk());
    }

    private ResultActions corregir(MockHttpSession s, long actividad, int versionBase, String fecha, byte[] imagen)
            throws Exception {
        MockMultipartHttpServletRequestBuilder b = multipart("/api/actividades/" + actividad + "/correcciones");
        if (imagen != null) {
            b.file(foto(imagen));
        }
        if (fecha != null) {
            b.param("fechaHecho", fecha);
        }
        return mvc.perform(b.param("motivo", "Corrección de la evidencia").param("versionBase", String.valueOf(versionBase))
                .param("claveEnvio", UUID.randomUUID().toString()).session(s).with(csrf()));
    }

    private long mision(String codigo) throws Exception {
        String c = mvc.perform(get("/api/publico/campanas/vigente")).andReturn().getResponse().getContentAsString();
        List<Number> ids = JsonPath.read(c, "$.misiones[?(@.codigo == '" + codigo + "')].id");
        return ids.getFirst().longValue();
    }

    private String tablero(MockHttpSession s, long huerto) throws Exception {
        return mvc.perform(get("/api/huertos/" + huerto + "/tablero").session(s)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private record Hito(long hitoId, long respaldoId) {
    }

    /** Registra el respaldo con el hecho y devuelve el hito y el respaldo que lo usa. */
    private Hito respaldo(MockHttpSession s, long huerto, String codigo, long actividad) throws Exception {
        String t = mvc.perform(post("/api/huertos/" + huerto + "/hitos").session(s).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"misionId\": " + mision(codigo) + ", \"actividadId\": " + actividad + "}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return hitoDe(t, codigo, actividad);
    }

    private Hito hitoDe(String tablero, String codigo, long actividad) {
        List<Number> hito = JsonPath.read(tablero, "$.misiones[?(@.mision.codigo == '" + codigo + "')].hitoId");
        List<Number> resp = JsonPath.read(tablero, "$.misiones[?(@.mision.codigo == '" + codigo
                + "')].respaldos[?(@.actividadId == " + actividad + ")].id");
        return new Hito(hito.getFirst().longValue(), resp.getFirst().longValue());
    }

    private ResultActions confirmar(MockHttpSession s, Hito h) throws Exception {
        return mvc.perform(post("/api/hitos/" + h.hitoId() + "/respaldos/" + h.respaldoId() + "/confirmacion")
                .session(s).with(csrf()));
    }

    private long expediente(MockHttpSession msp, long hito, String estado) throws Exception {
        String b = mvc.perform(get("/api/msp/hitos").session(msp)).andExpect(status().isOk()).andReturn()
                .getResponse().getContentAsString();
        List<Number> ids = JsonPath.read(b, "$[?(@.hitoId == " + hito + " && @.estado == '" + estado + "')].id");
        return ids.getLast().longValue();
    }

    /** Decide con la última decisión que muestra la bandeja como {@code decisionPreviaId} (la que vio el MSP). */
    private ResultActions decidir(MockHttpSession msp, long expediente, String tipo, String motivo) throws Exception {
        String b = mvc.perform(get("/api/msp/hitos").session(msp)).andReturn().getResponse().getContentAsString();
        List<Number> previa = JsonPath.read(b, "$[?(@.id == " + expediente + ")].decisionVigenteId");
        return decidir(msp, expediente, tipo, motivo, previa.isEmpty() || previa.getFirst() == null ? null
                : previa.getFirst().longValue());
    }

    private ResultActions decidir(MockHttpSession msp, long expediente, String tipo, String motivo, Long previa)
            throws Exception {
        return mvc.perform(post("/api/msp/expedientes-hito/" + expediente + "/decisiones").session(msp).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"tipo\": \"" + tipo + "\""
                        + (motivo == null ? "" : ", \"motivo\": \"" + motivo + "\"")
                        + (previa == null ? "" : ", \"decisionPreviaId\": " + previa) + "}"));
    }

    /** Respaldo con controles revisados, confirmado por el líder y verificado por el MSP. */
    private Hito verificado(MockHttpSession lider, MockHttpSession msp, long huerto, String codigo, long actividad)
            throws Exception {
        revisarPendientes(lider, actividad);
        Hito h = respaldo(lider, huerto, codigo, actividad);
        confirmar(lider, h).andExpect(status().isCreated());
        decidir(msp, expediente(msp, h.hitoId(), "PENDIENTE"), "VERIFICADA", null).andExpect(status().isCreated());
        return h;
    }

    private int privado(MockHttpSession s, long huerto) throws Exception {
        return JsonPath.read(tablero(s, huerto), "$.puntosPrivados");
    }

    private String ranking() throws Exception {
        return mvc.perform(get("/api/publico/ranking")).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString();
    }

    private int publico(long huerto) throws Exception {
        List<Number> p = JsonPath.read(ranking(), "$.huertos[?(@.huertoId == " + huerto + ")].puntos");
        return p.isEmpty() ? 0 : p.getFirst().intValue();
    }

    private int posicion(long huerto) throws Exception {
        List<Number> p = JsonPath.read(ranking(), "$.huertos[?(@.huertoId == " + huerto + ")].posicion");
        return p.getFirst().intValue();
    }

    private void estado(MockHttpSession s, long huerto, String codigo, String situacion) throws Exception {
        mvc.perform(get("/api/huertos/" + huerto + "/tablero").session(s))
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == '" + codigo + "')].situacion").value(situacion));
    }

    private void verificarPuntos(MockHttpSession l1, int privadoH1, int publicoH1, int posicionH1) throws Exception {
        assertThat(privado(l1, 1)).as("tablero privado de H1").isEqualTo(privadoH1);
        assertThat(publico(1)).as("ranking de H1").isEqualTo(publicoH1);
        assertThat(posicion(1)).as("posición de H1").isEqualTo(posicionH1);
    }

    /** Situación inicial del Anexo C §2.1: H1 con 10 verificados (preparación) y H2 con 20 (siembra). */
    private record Base(MockHttpSession l1, MockHttpSession msp1, long prepH1) {
    }

    private Base base() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        MockHttpSession l2 = iniciarSesion("l2");
        MockHttpSession msp1 = iniciarSesion("msp1");
        MockHttpSession msp2 = iniciarSesion("msp2");
        long prepH1 = preparacion(l1, 1, 1, "2026-09-11T08:00");
        verificado(l1, msp1, 1, "PREPARAR", prepH1);
        long prepH2 = preparacion(l2, 2, 3, "2026-09-11T08:00");
        verificado(l2, msp2, 2, "SEMBRAR", siembra(l2, 2, 3, prepH2, "2026-10-18T08:00"));
        assertThat(publico(2)).isEqualTo(20);
        verificarPuntos(l1, 10, 10, 2);
        return new Base(l1, msp1, prepH1);
    }

    // ================================================================ transiciones principales

    @Test
    @DisplayName("P-V2-10-03501 / OBS-02 / OBS-05 · Señalética obligatoria y renovación del antecedente")
    void senaleticaYAntecedente() throws Exception {
        Base b = base();
        long siembra = id(registrar(b.l1(), 1, Map.of("etapa", "SIEMBRA", "cultivoId", "1",
                "fechaHecho", "2026-10-18T08:00", "preparacionId", String.valueOf(b.prepH1()),
                "datos", DATOS_SIEMBRA.replace("true", "false"))).andExpect(status().isCreated()));
        revisarPendientes(b.l1(), siembra);
        Hito h = respaldo(b.l1(), 1, "SEMBRAR", siembra);
        confirmar(b.l1(), h).andExpect(status().is(422));
        verificarPuntos(b.l1(), 10, 10, 2);
        mvc.perform(multipart("/api/actividades/" + siembra + "/correcciones")
                .param("versionBase", "1").param("motivo", "Señalética confirmada")
                .param("datos", DATOS_SIEMBRA).param("claveEnvio", UUID.randomUUID().toString())
                .session(b.l1()).with(csrf())).andExpect(status().isCreated());
        revisarPendientes(b.l1(), siembra);
        confirmar(b.l1(), h).andExpect(status().isCreated());
        decidir(b.msp1(), expediente(b.msp1(), h.hitoId(), "PENDIENTE"), "VERIFICADA", null)
                .andExpect(status().isCreated());
        corregir(b.l1(), b.prepH1(), 1, null, otraImagen()).andExpect(status().isCreated());
        estado(b.l1(), 1, "SEMBRAR", "PENDIENTE_REVISION");
        assertThat(publico(1)).isZero();
        revisarPendientes(b.l1(), b.prepH1());
        mvc.perform(multipart("/api/actividades/" + siembra + "/correcciones")
                .param("versionBase", "2").param("motivo", "Vinculo a preparación corregida")
                .param("preparacionId", String.valueOf(b.prepH1())).param("claveEnvio", UUID.randomUUID().toString())
                .session(b.l1()).with(csrf())).andExpect(status().isCreated());
        revisarPendientes(b.l1(), siembra);
        confirmar(b.l1(), h).andExpect(status().isCreated());
        assertThat(privado(b.l1(), 1)).isEqualTo(20);
        assertThat(publico(1)).isZero();
    }

    @Test
    @DisplayName("OBS-01 / OBS-04 · Hecho heredado y controles inaplicables no acreditan un hito")
    void legadoSinLista() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long prep = preparacion(l1, 1, 1, "2026-09-11T08:00");
        long s = siembra(l1, 1, 1, prep, "2026-10-18T08:00");
        // Forma que conserva una siembra migrada de V1, sin una lista asociada.
        jdbc.sql("UPDATE actividad_detalle_version SET lista_version_id = NULL WHERE actividad_version_id = "
                + "(SELECT id FROM actividad_version WHERE actividad_id = :id)").param("id", s).update();
        Hito h = respaldo(l1, 1, "SEMBRAR", s);
        confirmar(l1, h).andExpect(status().is(422));
        assertThat(privado(l1, 1)).isZero();
        corregir(l1, s, 1, null, null).andExpect(status().isCreated());
        revisarPendientes(l1, s);
        mvc.perform(put("/api/actividades/" + s + "/checklist").session(l1).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"versionEsperada\":2,\"resultados\":[{\"codigo\":\"DATOS_SENALETICA\",\"resultado\":\"NO_APLICA\",\"motivo\":\"Sin señal\"}]}"))
                .andExpect(status().isOk());
        confirmar(l1, h).andExpect(status().is(422));
        assertThat(privado(l1, 1)).isZero();
    }

    @Test
    @DisplayName("OBS-03 / RF-100 · Comparación con la revisión anterior que vio el líder")
    void compararAvanceYRevisarNuevaEvidencia() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long anterior = etapa(l1, "CUIDADO", "2026-10-01T08:00", "{\"tipo\":\"DESHIERBE\"}", null);
        long actual = etapa(l1, "CUIDADO", "2026-10-20T08:00", "{\"tipo\":\"DESHIERBE\"}", null);
        long version = anteriorVersion(l1, actual);
        revisarAvance(l1, actual, version).andExpect(status().isOk());
        Hito h = respaldo(l1, 1, "CUIDAR", actual);
        confirmar(l1, h).andExpect(status().isCreated());
        assertThat(privado(l1, 1)).isEqualTo(20);
        corregir(l1, anterior, 1, null, otraImagen()).andExpect(status().isCreated());
        assertThat(privado(l1, 1)).isZero();
        revisarAvance(l1, actual, version).andExpect(status().isConflict());
        revisarAvance(l1, actual, anteriorVersion(l1, actual)).andExpect(status().isOk());
        confirmar(l1, h).andExpect(status().isCreated());
        assertThat(privado(l1, 1)).isEqualTo(20);
    }

    private long anteriorVersion(MockHttpSession s, long actividad) throws Exception {
        String comparacion = mvc.perform(get("/api/actividades/" + actividad + "/comparacion").session(s))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(comparacion, "$.versionId")).longValue();
    }

    private ResultActions revisarAvance(MockHttpSession s, long actividad, long previa) throws Exception {
        return mvc.perform(put("/api/actividades/" + actividad + "/checklist").session(s).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"versionEsperada":1,"evidenciaPreviaVersionId":%d,"resultados":[
                          {"codigo":"FOTO_MUESTRA_LABOR","resultado":"CUMPLE"},
                          {"codigo":"DATOS_TIPO","resultado":"CUMPLE"},
                          {"codigo":"FOTO_COMPARA_AVANCE","resultado":"CUMPLE"}]}
                        """.formatted(previa)));
    }

    @Test
    @DisplayName("P-V2-10-03501 / OBS-01 / OBS-03 · Secuencia, archivos institucionales y rectificación")
    void cosechaCompletaYPrivada() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        MockHttpSession msp1 = iniciarSesion("msp1");
        MockHttpSession msp2 = iniciarSesion("msp2");
        long cuidado = etapa(l1, "CUIDADO", "2026-10-01T08:00",
                "{\"tipo\":\"DESHIERBE\"}", null);
        long cosecha = id(registrar(l1, 1, Map.of("etapa", "COSECHA", "cultivoId", "1",
                "fechaHecho", "2026-10-18T08:00", "parteCosechada", "HOJAS",
                "datos", "{\"sinHumedad\":true,\"ritualGratitud\":\"Gratitud\"}"))
                .andExpect(status().isCreated()));
        long empaquetado = etapa(l1, "EMPAQUETADO", "2026-10-30T15:00",
                "{\"peso\":50,\"unidad\":\"g\",\"referenciaLote\":\"L-OBS1\"}", cosecha);
        revisarPendientes(l1, cosecha);
        revisarPendientes(l1, empaquetado);
        Hito h = respaldo(l1, 1, "COSECHAR", empaquetado);
        confirmar(l1, h).andExpect(status().is(422));
        assertThat(privado(l1, 1)).isZero();

        // El cuidado es evidencia previa del cultivo; la comparación de avance pertenece a otra misión.
        mvc.perform(put("/api/actividades/" + cuidado + "/checklist").session(l1).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"versionEsperada\":1,\"resultados\":[{\"codigo\":\"FOTO_MUESTRA_LABOR\",\"resultado\":\"CUMPLE\"},{\"codigo\":\"DATOS_TIPO\",\"resultado\":\"CUMPLE\"}]}"))
                .andExpect(status().isOk());
        long limpieza = etapa(l1, "LIMPIEZA", "2026-10-18T09:00",
                "{\"procedimiento\":\"A mano\",\"lugar\":\"Bodega\"}", cosecha);
        long secado = etapa(l1, "SECADO", "2026-10-18T10:00",
                "{\"inicio\":\"2026-10-18\",\"fin\":\"2026-10-29\",\"sombra\":true,\"techo\":true,\"ventilacion\":\"Natural\"}", cosecha);
        revisarPendientes(l1, limpieza);
        confirmar(l1, h).andExpect(status().is(422));
        revisarPendientes(l1, secado);
        confirmar(l1, h).andExpect(status().isCreated());
        assertThat(privado(l1, 1)).isEqualTo(30);
        long expediente = expediente(msp1, h.hitoId(), "PENDIENTE");
        String bandeja = mvc.perform(get("/api/msp/hitos").session(msp1)).andReturn().getResponse().getContentAsString();
        List<String> urls = JsonPath.read(bandeja, "$[*].respaldos[*].referencias[?(@.conFoto == true)].fotoUrl");
        assertThat(urls).hasSize(5);
        for (String url : urls) {
            mvc.perform(get(url)).andExpect(status().isNotFound());
            mvc.perform(get(url).session(msp2)).andExpect(status().isOk()); // Ámbito nacional.
            mvc.perform(get(url).session(iniciarSesion("p1"))).andExpect(status().isNotFound());
            mvc.perform(get(url).session(msp1)).andExpect(status().isOk());
        }
        decidir(msp1, expediente, "VERIFICADA", null).andExpect(status().isCreated());
        assertThat(publico(1)).isEqualTo(30);
        jdbc.sql("UPDATE usuario SET activo = false WHERE usuario = 'msp1'").update();
        mvc.perform(get("/api/sesion").session(msp1)).andExpect(jsonPath("$.autenticado").value(false));
        for (String url : urls) {
            mvc.perform(get(url).session(msp1)).andExpect(status().isNotFound());
        }
        jdbc.sql("UPDATE usuario SET activo = true WHERE usuario = 'msp1'").update();
        corregir(l1, limpieza, 1, null, otraImagen()).andExpect(status().isCreated());
        assertThat(privado(l1, 1)).isZero();
        assertThat(publico(1)).isZero();
        revisarPendientes(l1, limpieza);
        confirmar(l1, h).andExpect(status().isCreated());
        assertThat(privado(l1, 1)).isEqualTo(30);
        assertThat(publico(1)).isZero();
    }

    private long etapa(MockHttpSession s, String etapa, String fecha, String datos, Long cosecha) throws Exception {
        Map<String, String> campos = new java.util.HashMap<>(Map.of("etapa", etapa, "cultivoId", "1",
                "fechaHecho", fecha, "datos", datos));
        if (cosecha != null) campos.put("cosechaId", cosecha.toString());
        return id(registrar(s, 1, campos).andExpect(status().isCreated()));
    }

    @Test
    @DisplayName("P-V2-10-03503 / 03502 / 05202 / 06601 / 08801 / 05203 / 06603 · P-V2-02-05204 Transiciones del Anexo C §2.1")
    void transiciones() throws Exception {
        Base b = base();
        MockHttpSession l1 = b.l1();
        long s1 = siembra(l1, 1, 1, b.prepH1(), "2026-10-18T08:00");
        revisarPendientes(l1, s1);
        Hito h = respaldo(l1, 1, "SEMBRAR", s1);

        // HU-035 CA-03: el líder confirma; el tablero pasa a 30 con 20 reportados (MSG-39); el ranking sigue en 10.
        confirmar(l1, h).andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje").value("Hito reportado. Sus puntos aparecerán en el ranking cuando el "
                        + "MSP verifique el respaldo vigente."));
        verificarPuntos(l1, 30, 10, 2);
        estado(l1, 1, "SEMBRAR", "REPORTADO");
        // CA-02: repetir la confirmación conserva una sola recompensa.
        confirmar(l1, h).andExpect(status().isOk());
        verificarPuntos(l1, 30, 10, 2);
        assertThat(jdbc.sql("SELECT count(*) FROM confirmacion_respaldo").query(Integer.class).single()).isEqualTo(3);

        // HU-052 CA-02: el MSP verifica el respaldo vigente.
        long exp1 = expediente(b.msp1(), h.hitoId(), "PENDIENTE");
        decidir(b.msp1(), exp1, "VERIFICADA", null).andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("VERIFICADA"));
        verificarPuntos(l1, 30, 30, 1);
        estado(l1, 1, "SEMBRAR", "VERIFICADO");

        // HU-066 CA-01: corregir la foto del único respaldo deja el hito pendiente; ambos puntajes bajan a 10.
        corregir(l1, s1, 1, null, otraImagen()).andExpect(status().isCreated());
        verificarPuntos(l1, 10, 10, 2);
        estado(l1, 1, "SEMBRAR", "PENDIENTE_REVISION");
        mvc.perform(get("/api/huertos/1/tablero").session(l1))
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == 'SEMBRAR')].respaldos[0].condicion")
                        .value("PENDIENTE"));

        // HU-052 CA-04: decidir sobre el respaldo anterior ya superado: MSG-34 y nada cambia.
        decidir(b.msp1(), exp1, "OBSERVADA", "Foto borrosa").andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MSG-34"));
        // HU-035 CA-01: confirmar con controles pendientes: 422 MSG-38 y sin puntos (Figura 31).
        confirmar(l1, h).andExpect(status().is(422)).andExpect(jsonPath("$.codigo").value("MSG-38"));
        verificarPuntos(l1, 10, 10, 2);

        // HU-088 CA-01: el líder revisa los controles afectados y vuelve a confirmar: 30 reportados, ranking en 10.
        revisarPendientes(l1, s1);
        confirmar(l1, h).andExpect(status().isCreated());
        verificarPuntos(l1, 30, 10, 2);

        // HU-052 CA-03: el MSP verifica el respaldo corregido; una sola acreditación y resumen público de +20.
        decidir(b.msp1(), expediente(b.msp1(), h.hitoId(), "PENDIENTE"), "VERIFICADA", null)
                .andExpect(status().isCreated());
        verificarPuntos(l1, 30, 30, 1);
        String r = ranking();
        List<String> causas = JsonPath.read(r, "$.huertos[?(@.huertoId == 1)].ajustes[*].causa");
        assertThat(causas).containsSubsequence("RESPALDO_VERIFICADO", "EVIDENCIA_CORREGIDA", "RESPALDO_VERIFICADO");
        List<Number> variaciones = JsonPath.read(r, "$.huertos[?(@.huertoId == 1)].ajustes[*].variacion");
        assertThat(variaciones.getFirst().intValue()).isEqualTo(20);

        // HU-066 CA-03: otra corrección lleva la siembra a una fase no conforme: condición incumplida, 10 y 10.
        corregir(l1, s1, 2, "2026-10-08T08:00", null).andExpect(status().isCreated());
        verificarPuntos(l1, 10, 10, 2);
        estado(l1, 1, "SEMBRAR", "INCUMPLIDO");
    }

    @Test
    @DisplayName("P-V2-10-06701 / 08701 Resumen público del ajuste sin motivo privado; detalle completo solo para el líder")
    void resumen_publico_y_detalle_privado() throws Exception {
        Base b = base();
        long s1 = siembra(b.l1(), 1, 1, b.prepH1(), "2026-10-18T08:00");
        Hito h = verificado(b.l1(), b.msp1(), 1, "SEMBRAR", s1);
        corregir(b.l1(), s1, 1, null, otraImagen()).andExpect(status().isCreated());

        mvc.perform(get("/api/publico/ranking"))
                .andExpect(jsonPath("$.huertos[?(@.huertoId == 1)].ajustes[0].mision").value("Sembrar con saberes"))
                .andExpect(jsonPath("$.huertos[?(@.huertoId == 1)].ajustes[0].causa").value("EVIDENCIA_CORREGIDA"))
                .andExpect(jsonPath("$.huertos[?(@.huertoId == 1)].ajustes[0].antes").value(30))
                .andExpect(jsonPath("$.huertos[?(@.huertoId == 1)].ajustes[0].despues").value(10))
                .andExpect(jsonPath("$.huertos[?(@.huertoId == 1)].ajustes[0].variacion").value(-20))
                .andExpect(jsonPath("$.huertos[?(@.huertoId == 1)].ajustes[0].regla")
                        .value("CAMPANA-2026-2027 · regla R1"))
                .andExpect(jsonPath("$.huertos[?(@.huertoId == 1)].ajustes[0].instante").exists())
                .andExpect(jsonPath("$.huertos[?(@.huertoId == 1)].ajustes[0].motivoPrivado").doesNotExist());
        assertThat(ranking()).doesNotContain("Corrección de la evidencia");

        mvc.perform(get("/api/huertos/1/tablero").session(b.l1()))
                .andExpect(jsonPath("$.historial[0].ambito").exists())
                .andExpect(jsonPath("$.historial[?(@.ambito == 'PUBLICO')].motivoPrivado")
                        .value(org.hamcrest.Matchers.hasItem("Corrección de la evidencia")))
                .andExpect(jsonPath("$.historial[?(@.ambito == 'PUBLICO')].actor")
                        .value(org.hamcrest.Matchers.hasItem("Líder 1")))
                .andExpect(jsonPath("$.historial[?(@.ambito == 'PUBLICO')].versionRespaldo")
                        .value(org.hamcrest.Matchers.hasItem(2)));
        mvc.perform(get("/api/huertos/1/tablero").session(iniciarSesion("l2")))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.codigo").value("MSG-47"));
        assertThat(h.hitoId()).isPositive();
    }

    // ================================================================ variantes independientes

    @Test
    @DisplayName("P-V2-10-06602 Otro respaldo completo y verificado sostiene los 30 verificados")
    void respaldo_alternativo_verificado() throws Exception {
        Base b = base();
        long prepZ2 = preparacion(b.l1(), 1, 2, "2026-09-11T08:00");
        long s1 = siembra(b.l1(), 1, 1, b.prepH1(), "2026-10-18T08:00");
        long s2 = siembra(b.l1(), 1, 2, prepZ2, "2026-10-18T09:00");
        verificado(b.l1(), b.msp1(), 1, "SEMBRAR", s1);
        verificado(b.l1(), b.msp1(), 1, "SEMBRAR", s2);
        verificarPuntos(b.l1(), 30, 30, 1);
        corregir(b.l1(), s1, 1, null, otraImagen()).andExpect(status().isCreated());
        verificarPuntos(b.l1(), 30, 30, 1);
        estado(b.l1(), 1, "SEMBRAR", "VERIFICADO");
    }

    @Test
    @DisplayName("P-V2-10-06604 Con el otro respaldo solo reportado, el tablero conserva 30 y el ranking baja a 10")
    void respaldo_alternativo_reportado() throws Exception {
        Base b = base();
        long prepZ2 = preparacion(b.l1(), 1, 2, "2026-09-11T08:00");
        long s1 = siembra(b.l1(), 1, 1, b.prepH1(), "2026-10-18T08:00");
        long s2 = siembra(b.l1(), 1, 2, prepZ2, "2026-10-18T09:00");
        verificado(b.l1(), b.msp1(), 1, "SEMBRAR", s1);
        revisarPendientes(b.l1(), s2);
        confirmar(b.l1(), respaldo(b.l1(), 1, "SEMBRAR", s2)).andExpect(status().isCreated());
        verificarPuntos(b.l1(), 30, 30, 1);
        corregir(b.l1(), s1, 1, null, otraImagen()).andExpect(status().isCreated());
        verificarPuntos(b.l1(), 30, 10, 2);
        estado(b.l1(), 1, "SEMBRAR", "REPORTADO");
    }

    @Test
    @DisplayName("P-V2-02-05301 El MSP observa el único respaldo verificado: 30 con 20 reportados (MSG-33) y ranking en 10")
    void observacion() throws Exception {
        Base b = base();
        Hito h = verificado(b.l1(), b.msp1(), 1, "SEMBRAR", siembra(b.l1(), 1, 1, b.prepH1(), "2026-10-18T08:00"));
        long exp = expediente(b.msp1(), h.hitoId(), "VERIFICADA");
        decidir(b.msp1(), exp, "OBSERVADA", null)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campo").value("motivo"));
        // §4.13: la decisión previa que vio el representante ya no es la última (aquí, no vio ninguna): MSG-34.
        decidir(b.msp1(), exp, "OBSERVADA", "La señalética no se ve", null)
                .andExpect(status().isConflict()).andExpect(jsonPath("$.codigo").value("MSG-34"));
        decidir(b.msp1(), exp, "OBSERVADA", "La señalética no se ve")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.estado").value("OBSERVADA"));
        verificarPuntos(b.l1(), 30, 10, 2);
        mvc.perform(get("/api/huertos/1/tablero").session(b.l1()))
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == 'SEMBRAR')].situacion").value("OBSERVADO"))
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == 'SEMBRAR')].mensaje")
                        .value("Revisa la observación del MSP: La señalética no se ve."));
        mvc.perform(get("/api/publico/ranking"))
                .andExpect(jsonPath("$.huertos[?(@.huertoId == 1)].ajustes[0].causa")
                        .value("RESPALDO_OBSERVADO_MSP"))
                .andExpect(jsonPath("$.huertos[?(@.huertoId == 1)].ajustes[0].antes").value(30))
                .andExpect(jsonPath("$.huertos[?(@.huertoId == 1)].ajustes[0].despues").value(10));
    }

    @Test
    @DisplayName("P-V2-02-05401 El MSP revoca la única verificación: 30 con 20 reportados y ranking en 10")
    void revocacion() throws Exception {
        Base b = base();
        Hito h = verificado(b.l1(), b.msp1(), 1, "SEMBRAR", siembra(b.l1(), 1, 1, b.prepH1(), "2026-10-18T08:00"));
        decidir(b.msp1(), expediente(b.msp1(), h.hitoId(), "VERIFICADA"), "REVOCADA", "El acta no corresponde")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.estado").value("REVOCADA"));
        verificarPuntos(b.l1(), 30, 10, 2);
        estado(b.l1(), 1, "SEMBRAR", "REVOCADO");
        mvc.perform(get("/api/publico/ranking"))
                .andExpect(jsonPath("$.huertos[?(@.huertoId == 1)].ajustes[0].causa")
                        .value("VERIFICACION_REVOCADA_MSP"));
    }

    @Test
    @DisplayName("P-V2-10-06605 Una nota ajena al respaldo conserva los 20 verificados y la decisión vigente")
    void nota_ajena() throws Exception {
        Base b = base();
        long s1 = siembra(b.l1(), 1, 1, b.prepH1(), "2026-10-18T08:00");
        verificado(b.l1(), b.msp1(), 1, "SEMBRAR", s1);
        mvc.perform(post("/api/actividades/" + s1 + "/notas").session(b.l1()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"contenido\": \"Brotaron las primeras hojas\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$", hasSize(1)));
        verificarPuntos(b.l1(), 30, 30, 1);
        estado(b.l1(), 1, "SEMBRAR", "VERIFICADO");
    }

    @Test
    @DisplayName("P-V2-10-06606 Corregir la fecha a otro día conforme vuelve a exigir revisión: pierde los 20 hasta confirmar")
    void cambio_de_dato_aplicado() throws Exception {
        Base b = base();
        long s1 = siembra(b.l1(), 1, 1, b.prepH1(), "2026-10-18T08:00");
        Hito h = verificado(b.l1(), b.msp1(), 1, "SEMBRAR", s1);
        corregir(b.l1(), s1, 1, "2026-10-17T08:00", null).andExpect(status().isCreated());
        verificarPuntos(b.l1(), 10, 10, 2);
        mvc.perform(get("/api/huertos/1/tablero").session(b.l1()))
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == 'SEMBRAR')].respaldos[0].condicion")
                        .value("COMPLETA"));
        confirmar(b.l1(), h).andExpect(status().isCreated());
        verificarPuntos(b.l1(), 30, 10, 2);
    }

    @Test
    @DisplayName("P-V2-10-03504 Un hecho fuera del período queda registrado y no da puntos en la campaña")
    void fuera_de_vigencia() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long prep = preparacion(l1, 1, 1, "2026-08-12T08:00");
        revisarPendientes(l1, prep);
        Hito h = respaldo(l1, 1, "PREPARAR", prep);
        mvc.perform(get("/api/huertos/1/tablero").session(l1))
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == 'PREPARAR')].situacion").value("INCUMPLIDO"))
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == 'PREPARAR')].respaldos[0].detalle")
                        .value(org.hamcrest.Matchers.hasItem(org.hamcrest.Matchers.containsString(
                                "fuera del período de la campaña"))));
        confirmar(l1, h).andExpect(status().is(422)).andExpect(jsonPath("$.codigo").value("MSG-38"));
        assertThat(privado(l1, 1)).isZero();
        assertThat(jdbc.sql("SELECT count(*) FROM actividad WHERE id = :id").param("id", prep).query(Integer.class)
                .single()).isEqualTo(1);
    }

    // ================================================================ ranking

    /** Publica H5 (validado por el MSP nacional) con una zona de cultivo para registrar su preparación. */
    private MockHttpSession publicarH5() throws Exception {
        jdbc.sql("""
                INSERT INTO zona (id, huerto_id, codigo, nombre, tipo, geometria)
                VALUES (30, 5, 'Z9', 'Era 1', 'CULTIVO', '{"x": 0, "z": 0, "ancho": 2.0, "largo": 1.0, "alto": 0.3}')
                """).update();
        jdbc.sql("""
                INSERT INTO zona_revision_huerto (revision_huerto_id, zona_id, huerto_id, codigo, nombre, tipo, geometria)
                SELECT 5, id, huerto_id, codigo, nombre, tipo, geometria FROM zona WHERE id = 30""").update();
        MockHttpSession l4 = iniciarSesion("l4");
        mvc.perform(post("/api/huertos/5/publicacion").session(l4).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"revisionEsperada\": 1}")).andExpect(status().isOk());
        return l4;
    }

    @Test
    @DisplayName("P-V2-10-03601 / 06801 / 03602 Ranking con empates, sin huertos privados, por comunidad y sin el huerto retirado")
    void ranking_empates_y_comunidades() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        MockHttpSession l2 = iniciarSesion("l2");
        MockHttpSession l5 = iniciarSesion("l5");
        MockHttpSession msp1 = iniciarSesion("msp1");
        MockHttpSession msp2 = iniciarSesion("msp2");
        MockHttpSession l4 = publicarH5();
        long p1 = preparacion(l1, 1, 1, "2026-09-11T08:00");
        verificado(l1, msp1, 1, "SEMBRAR", siembra(l1, 1, 1, p1, "2026-10-18T08:00"));
        long p2 = preparacion(l2, 2, 3, "2026-09-11T08:00");
        verificado(l2, msp2, 2, "SEMBRAR", siembra(l2, 2, 3, p2, "2026-10-18T08:00"));
        verificado(l4, msp2, 5, "PREPARAR", preparacion(l4, 5, 30, "2026-09-11T08:00"));
        assertThat(l5).isNotNull();

        mvc.perform(get("/api/publico/ranking"))
                .andExpect(jsonPath("$.huertos", hasSize(3)))
                .andExpect(jsonPath("$.huertos[*].posicion").value(org.hamcrest.Matchers.contains(1, 1, 3)))
                .andExpect(jsonPath("$.huertos[2].huertoId").value(5))
                .andExpect(jsonPath("$.campana.inicio").value("2026-09-01"))
                .andExpect(jsonPath("$.campana.fin").value("2027-02-28"))
                .andExpect(jsonPath("$.criterio").value(org.hamcrest.Matchers.containsString("empates")));

        // HU-068: H5 pasa a la comunidad 1 junto con H1; la comunidad cuenta su mejor huerto.
        verificado(l1, msp1, 1, "PREPARAR", p1);
        jdbc.sql("UPDATE huerto SET comunidad_id = 1 WHERE id = 5").update();
        mvc.perform(get("/api/publico/ranking"))
                .andExpect(jsonPath("$.comunidades", hasSize(2)))
                .andExpect(jsonPath("$.comunidades[0].nombre").value("Comunidad de prueba 1"))
                .andExpect(jsonPath("$.comunidades[0].puntos").value(30))
                .andExpect(jsonPath("$.comunidades[0].mejorHuerto").value("Huerto de prueba H1"))
                .andExpect(jsonPath("$.comunidades[1].puntos").value(20))
                .andExpect(jsonPath("$.criterioComunidades").value(org.hamcrest.Matchers.containsString("mejor huerto")));

        // HU-036 CA-02: el MSP revoca la validación de H1: su fila y sus resúmenes salen del ranking.
        mvc.perform(post("/api/msp/huertos/1/revocacion").session(msp1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"validacionEsperada\": 1, \"motivo\": \"El acta no corresponde\"}"))
                .andExpect(status().isCreated());
        assertThat(ranking()).doesNotContain("Huerto de prueba H1");
        assertThat(privado(l1, 1)).isEqualTo(30);
    }

    // ================================================================ participante

    @Test
    @DisplayName("P-V2-10-03401 / 03402 / 06401 / 06501 / 08601 / 08602 / 06901 / 03701 / 03703 / 08603 / 06902 Misión de la persona participante")
    void mision_del_participante() throws Exception {
        MockHttpSession p1 = iniciarSesion("p1");
        MockHttpSession l1 = iniciarSesion("l1");
        MockHttpSession msp1 = iniciarSesion("msp1");
        long sembrar = mision("SEMBRAR");

        // HU-034 CA-01: misión comprensible y sin la respuesta correcta.
        mvc.perform(get("/api/publico/campanas/vigente"))
                .andExpect(jsonPath("$.misiones", hasSize(4)))
                .andExpect(jsonPath("$.misiones[*].puntosHuerto").value(org.hamcrest.Matchers.contains(10, 20, 20, 30)))
                .andExpect(jsonPath("$.misiones[1].leccionVersionId").isNumber())
                .andExpect(jsonPath("$.misiones[1].requisitos").isNotEmpty())
                .andExpect(jsonPath("$.misiones[1].pregunta.opciones", hasSize(3)))
                .andExpect(jsonPath("$.misiones[1].pregunta.correcta").doesNotExist());

        // CA-02: inicio para el huerto de su comunidad, con el siguiente paso.
        mvc.perform(post("/api/misiones/" + sembrar + "/inicio").session(p1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"huertoId\": 1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == 'SEMBRAR')].iniciada").value(true))
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == 'SEMBRAR')].siguientePaso")
                        .value("Lee la lección y responde su pregunta."));
        mvc.perform(post("/api/misiones/" + sembrar + "/inicio").session(p1).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"huertoId\": 2}")).andExpect(status().isForbidden());

        // HU-064: una opción incorrecta explica el criterio y permite responder otra vez.
        mvc.perform(post("/api/misiones/" + sembrar + "/respuesta").session(p1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"huertoId\": 1, \"opcionesElegidas\": [\"Al día siguiente, en luna oscura\"]}"))
                .andExpect(jsonPath("$.correcta").value(false))
                .andExpect(jsonPath("$.explicacion").value(org.hamcrest.Matchers.containsString("15 días")))
                .andExpect(jsonPath("$.leccionId").isNumber());
        mvc.perform(post("/api/misiones/" + sembrar + "/respuesta").session(p1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"huertoId\": 1, \"opcionesElegidas\": [\"Otra respuesta\"]}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campo").value("opcionesElegidas"));
        mvc.perform(post("/api/misiones/" + sembrar + "/respuesta").session(p1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"huertoId\": 1, \"opcionesElegidas\": "
                                + "[\"Tras 15 días de receso, en cuarto creciente o luna llena\"]}"))
                .andExpect(jsonPath("$.correcta").value(true));
        // HU-065 antes del hito: el progreso no ofrece a qué contribuir todavía.
        mvc.perform(get("/api/yo/progreso").session(p1))
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == 'SEMBRAR')].actividadCompletada").value(true))
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == 'SEMBRAR')].hitoId").value(
                        org.hamcrest.Matchers.contains(org.hamcrest.Matchers.nullValue())));

        long prep = preparacion(l1, 1, 1, "2026-09-11T08:00");
        long s1 = siembra(l1, 1, 1, prep, "2026-10-18T08:00");
        Hito h = verificado(l1, msp1, 1, "SEMBRAR", s1);

        // HU-065: la solicitud queda pendiente y no suma puntos personales.
        mvc.perform(post("/api/hitos/" + h.hitoId() + "/contribuciones").session(p1).with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == 'SEMBRAR')].contribucion").value("PENDIENTE"))
                .andExpect(jsonPath("$.puntos").value(0));
        // Repetir la solicitud mientras sigue pendiente no crea otra.
        mvc.perform(post("/api/hitos/" + h.hitoId() + "/contribuciones").session(p1).with(csrf()))
                .andExpect(status().isCreated());
        assertThat(jdbc.sql("SELECT count(*) FROM contribucion").query(Integer.class).single()).isEqualTo(1);
        String t = tablero(l1, 1);
        List<Number> contribs = JsonPath.read(t, "$.misiones[?(@.mision.codigo == 'SEMBRAR')].contribuciones[0].id");
        long contribucion = contribs.getFirst().longValue();
        List<String> persona = JsonPath.read(t, "$.misiones[?(@.mision.codigo == 'SEMBRAR')].contribuciones[0].persona");
        assertThat(persona.getFirst()).isEqualTo("Participante 1");
        mvc.perform(post("/api/contribuciones/" + contribucion + "/decision").session(p1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\": \"CONFIRMADA\"}"))
                .andExpect(status().isForbidden());

        // HU-086 CA-01 y CA-02: confirmar dos veces acredita una sola vez.
        for (int i = 0; i < 2; i++) {
            mvc.perform(post("/api/contribuciones/" + contribucion + "/decision").session(l1).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON).content("{\"estado\": \"CONFIRMADA\"}"))
                    .andExpect(status().isOk());
        }
        assertThat(jdbc.sql("SELECT count(*) FROM decision_contribucion WHERE actor_id = 1").query(Integer.class)
                .single()).isEqualTo(1);
        // HU-069 CA-01: talento interno con criterio, evidencia, evaluador y fecha.
        mvc.perform(post("/api/contribuciones/" + contribucion + "/talento").session(l1).with(csrf()))
                .andExpect(status().isOk());
        mvc.perform(get("/api/yo/progreso").session(p1))
                .andExpect(jsonPath("$.huertoId").value(1))
                .andExpect(jsonPath("$.puntos").value(10))
                .andExpect(jsonPath("$.nivel").value("APRENDIZ"))
                .andExpect(jsonPath("$.criterioNivel").isNotEmpty())
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == 'SEMBRAR')].acreditada").value(true))
                .andExpect(jsonPath("$.recompensas[0].mision").value("Sembrar con saberes"))
                .andExpect(jsonPath("$.recompensas[0].vigente").value(true))
                .andExpect(jsonPath("$.talentos[0].nombre").value("Siembra con saberes"))
                .andExpect(jsonPath("$.talentos[0].vigente").value(true));
        assertThat(jdbc.sql("SELECT count(*) FROM talento_reconocimiento WHERE usuario_id = 7 AND retirado_en IS NULL")
                .query(Integer.class).single()).isEqualTo(1);

        // HU-086 CA-03 y HU-069 CA-02: la evidencia corregida retira la recompensa y el talento, con historial.
        corregir(l1, s1, 1, null, otraImagen()).andExpect(status().isCreated());
        mvc.perform(get("/api/yo/progreso").session(p1))
                .andExpect(jsonPath("$.puntos").value(0))
                .andExpect(jsonPath("$.misiones[?(@.mision.codigo == 'SEMBRAR')].contribucion").value("RETIRADA"))
                .andExpect(jsonPath("$.recompensas[0].vigente").value(false))
                .andExpect(jsonPath("$.recompensas[0].motivoRetiro").value(org.hamcrest.Matchers.startsWith(
                        "Evidencia corregida")))
                .andExpect(jsonPath("$.talentos[0].vigente").value(false))
                .andExpect(jsonPath("$.historial[0].ambito").value("PERSONAL"))
                .andExpect(jsonPath("$.historial[0].antes").value(10))
                .andExpect(jsonPath("$.historial[0].despues").value(0));
        assertThat(h.hitoId()).isPositive();
    }

    @Test
    @DisplayName("Permisos: el MSP de otro territorio no decide y la persona participante no ve el tablero")
    void permisos() throws Exception {
        MockHttpSession l2 = iniciarSesion("l2");
        MockHttpSession msp2 = iniciarSesion("msp2");
        long prep = preparacion(l2, 2, 3, "2026-09-11T08:00");
        long s = siembra(l2, 2, 3, prep, "2026-10-18T08:00");
        revisarPendientes(l2, s);
        Hito h = respaldo(l2, 2, "SEMBRAR", s);
        confirmar(l2, h).andExpect(status().isCreated());
        long exp = expediente(msp2, h.hitoId(), "PENDIENTE");
        MockHttpSession msp1 = iniciarSesion("msp1");
        mvc.perform(get("/api/msp/hitos").session(msp1)).andExpect(jsonPath("$", hasSize(0)));
        decidir(msp1, exp, "VERIFICADA", null).andExpect(status().isForbidden());
        long fotoId = jdbc.sql("SELECT foto_id FROM actividad_version WHERE actividad_id = :id")
                .param("id", s).query(Long.class).single();
        mvc.perform(get("/api/fotos/" + fotoId).session(msp1)).andExpect(status().isNotFound());
        mvc.perform(get("/api/fotos/" + fotoId).session(msp2)).andExpect(status().isOk());
        mvc.perform(get("/api/huertos/2/tablero").session(iniciarSesion("p1"))).andExpect(status().isForbidden());
    }
}
