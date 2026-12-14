package ec.epn.huertos.actividades;

import com.jayway.jsonpath.JsonPath;
import ec.epn.huertos.PruebaIntegracion;
import ec.epn.huertos.fotos.ImagenesPrueba;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Ciclo agrícola por etapas (F4; I2-04): registro de las ocho etapas con datos, vínculos, evaluación lunar persistida y
 * checklist; corrección con controles afectados; calendario de hechos, fotos de un cultivo y galería pública.
 */
class CicloPruebaIntegracion extends PruebaIntegracion {

    private static MockMultipartFile foto() {
        return new MockMultipartFile("foto", "f.jpg", "image/jpeg", ImagenesPrueba.f1());
    }

    /** Registra un hecho en H1 con los campos dados (claves de {@code RegistroActividad}). */
    private ResultActions registrar(MockHttpSession s, long huerto, Map<String, String> campos,
                                    MockMultipartFile archivo) throws Exception {
        MockMultipartHttpServletRequestBuilder b = multipart("/api/huertos/" + huerto + "/actividades");
        if (archivo != null) {
            b.file(archivo);
        }
        campos.forEach(b::param);
        if (!campos.containsKey("claveEnvio")) {
            b.param("claveEnvio", UUID.randomUUID().toString());
        }
        return mvc.perform(b.session(s).with(csrf()));
    }

    private long id(ResultActions r) throws Exception {
        return ((Number) JsonPath.read(r.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }

    private long preparacion(MockHttpSession s, String fecha) throws Exception {
        return id(registrar(s, 1, Map.of("etapa", "PREPARACION", "zonaId", "1", "fechaHecho", fecha,
                "datos", "{\"manejoMaleza\": \"Retirada y esparcida\", \"remocion\": \"MANUAL\", \"disposicion\": \"CAMELLONES\"}"),
                foto()).andExpect(status().isCreated()));
    }

    private long cosecha(MockHttpSession s, String fecha) throws Exception {
        return id(registrar(s, 1, Map.of("etapa", "COSECHA", "cultivoId", "1", "fechaHecho", fecha,
                "parteCosechada", "HOJAS", "datos", "{\"ritualGratitud\": \"Agradecimiento a la Pacha Mama\", \"sinHumedad\": true}"),
                foto()).andExpect(status().isCreated()));
    }

    private int contar(String sql) {
        return jdbc.sql(sql).query(Integer.class).single();
    }

    @Test
    @DisplayName("P-V2-06-02901 Preparación de la zona: conserva zona, manejo de maleza, remoción y disposición")
    void p_v2_06_02901() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        registrar(l1, 1, Map.of("etapa", "PREPARACION", "zonaId", "1", "fechaHecho", "2026-10-10T08:00",
                "datos", "{\"manejoMaleza\": \"Retirada y esparcida\", \"remocion\": \"MANUAL\", \"abono\": \"compost\"}"),
                foto())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.etapa").value("PREPARACION"))
                .andExpect(jsonPath("$.zona").value("Z1"))
                .andExpect(jsonPath("$.cultivoId").doesNotExist())
                .andExpect(jsonPath("$.datos.manejoMaleza").value("Retirada y esparcida"))
                .andExpect(jsonPath("$.datos.remocion").value("MANUAL"))
                .andExpect(jsonPath("$.listaVersionId").value(notNullValue()))
                .andExpect(jsonPath("$.condicionLunar.regla").value("LUNA_PREPARACION"))
                .andExpect(jsonPath("$.condicionLunar.reglaVersion").value(1))
                .andExpect(jsonPath("$.condicionLunar.origen").value("CALCULADA"))
                .andExpect(jsonPath("$.autor").value("Líder 1"));
        assertThat(contar("SELECT count(*) FROM evaluacion_lunar e JOIN regla_lunar_version r "
                + "ON r.id = e.regla_lunar_version_id WHERE r.codigo = 'LUNA_PREPARACION'")).isEqualTo(1);

        // Ámbito: zona de camino (MSG-29), zona de otro huerto (MSG-09) y datos obligatorios (MSG-04).
        registrar(l1, 1, Map.of("etapa", "PREPARACION", "zonaId", "5", "fechaHecho", "2026-10-10T08:00",
                "datos", "{\"manejoMaleza\": \"x\", \"remocion\": \"MANUAL\"}"), foto())
                .andExpect(jsonPath("$.codigo").value("MSG-29"));
        registrar(l1, 1, Map.of("etapa", "PREPARACION", "zonaId", "3", "fechaHecho", "2026-10-10T08:00",
                "datos", "{\"manejoMaleza\": \"x\", \"remocion\": \"MANUAL\"}"), foto())
                .andExpect(jsonPath("$.codigo").value("MSG-09"));
        registrar(l1, 1, Map.of("etapa", "PREPARACION", "zonaId", "1", "fechaHecho", "2026-10-10T08:00",
                "datos", "{\"remocion\": \"MANUAL\"}"), foto())
                .andExpect(jsonPath("$.codigo").value("MSG-04"))
                .andExpect(jsonPath("$.campo").value("datos.manejoMaleza"));
    }

    @Test
    @DisplayName("P-V2-07-02902 Las ocho etapas conservan ámbito, momento, autor, foto y checklist; lo lunar distingue aplica")
    void p_v2_07_02902() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long prep = preparacion(l1, "2026-10-01T08:00");
        registrar(l1, 1, Map.of("etapa", "SIEMBRA", "cultivoId", "1", "fechaHecho", "2026-10-18T08:00",
                "preparacionId", String.valueOf(prep),
                "datos", "{\"tecnica\": \"SEMILLAS\", \"ritual\": \"Ritual al salir el sol\", \"senaleticaColocada\": true}"),
                foto()).andExpect(status().isCreated())
                .andExpect(jsonPath("$.tecnica").value("semillas"))
                .andExpect(jsonPath("$.vinculos[0].tipo").value("PREPARACION_DE_SIEMBRA"))
                .andExpect(jsonPath("$.condicionLunar.regla").value("LUNA_SIEMBRA"));
        registrar(l1, 1, Map.of("etapa", "CUIDADO", "cultivoId", "1", "fechaHecho", "2026-10-20T08:00",
                "datos", "{\"tipo\": \"RIEGO\", \"fuenteAgua\": \"canal\", \"medio\": \"REGADERA\"}"), foto())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.condicionLunar.resultado").value("NO_APLICA"))
                .andExpect(jsonPath("$.datos.medio").value("REGADERA"));
        long bano = id(registrar(l1, 1, Map.of("etapa", "BANO_PREVIO", "cultivoId", "1",
                "fechaHecho", "2026-10-21T08:00"), foto()).andExpect(status().isCreated()));
        long cos = id(registrar(l1, 1, Map.of("etapa", "COSECHA", "cultivoId", "1", "fechaHecho", "2026-10-22T09:00",
                "parteCosechada", "HOJAS", "banoId", String.valueOf(bano),
                "datos", "{\"ritualGratitud\": \"Agradecimiento\", \"sinHumedad\": true}"), foto())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.parteCosechada").value("HOJAS"))
                .andExpect(jsonPath("$.condicionLunar.regla").value("LUNA_COSECHA"))
                .andExpect(jsonPath("$.vinculos[0].tipo").value("BANO_DE_COSECHA")));
        for (String etapa : new String[]{"LIMPIEZA", "SECADO", "EMPAQUETADO"}) {
            String datos = switch (etapa) {
                case "LIMPIEZA" -> "{\"procedimiento\": \"Lavado con agua limpia\", \"lugar\": \"Patio\"}";
                case "SECADO" -> "{\"inicio\": \"2026-10-23\", \"fin\": \"2026-10-29\", \"sombra\": true}";
                default -> "{\"peso\": \"250\", \"unidad\": \"g\", \"referenciaLote\": \"L-01\"}";
            };
            registrar(l1, 1, Map.of("etapa", etapa, "cultivoId", "1", "fechaHecho", "2026-10-30T10:00",
                    "cosechaId", String.valueOf(cos), "datos", datos), foto())
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.condicionLunar.resultado").value("NO_APLICA"))
                    .andExpect(jsonPath("$.vinculos[0].tipo").value("COSECHA_DE_ORIGEN"))
                    .andExpect(jsonPath("$.listaVersionId").value(notNullValue()));
        }
        assertThat(contar("SELECT count(DISTINCT tipo) FROM actividad WHERE huerto_id = 1")).isEqualTo(8);
        assertThat(contar("SELECT count(*) FROM actividad_detalle_version WHERE origen = 'V2' AND lista_version_id IS NOT NULL"))
                .isEqualTo(8);
        assertThat(contar("SELECT count(*) FROM evaluacion_lunar WHERE resultado = 'NO_APLICA'")).isEqualTo(5);

        // Una poscosecha sin cosecha de origen, un riego sin medio y una cosecha sin parte se rechazan (MSG-04).
        registrar(l1, 1, Map.of("etapa", "LIMPIEZA", "cultivoId", "1", "fechaHecho", "2026-10-30T10:00",
                "datos", "{\"procedimiento\": \"x\"}"), foto()).andExpect(jsonPath("$.campo").value("cosechaId"));
        registrar(l1, 1, Map.of("etapa", "CUIDADO", "cultivoId", "1", "fechaHecho", "2026-10-30T10:00",
                "datos", "{\"tipo\": \"RIEGO\", \"fuenteAgua\": \"canal\"}"), foto())
                .andExpect(jsonPath("$.campo").value("datos.medio"));
        registrar(l1, 1, Map.of("etapa", "COSECHA", "cultivoId", "1", "fechaHecho", "2026-10-30T10:00"), foto())
                .andExpect(jsonPath("$.campo").value("parteCosechada"));
        // Un cultivo de otro huerto es MSG-19 y no crea ningún hecho.
        registrar(l1, 1, Map.of("etapa", "CUIDADO", "cultivoId", "3", "fechaHecho", "2026-10-30T10:00",
                "datos", "{\"tipo\": \"DESHIERBE\"}"), foto()).andExpect(jsonPath("$.codigo").value("MSG-19"));
        assertThat(contar("SELECT count(*) FROM actividad")).isEqualTo(8);
    }

    @Test
    @DisplayName("P-V2-06-01503 Espera observada entre preparación y siembra: antes, en el límite y después de 15 días")
    void p_v2_06_01503() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long prep = preparacion(l1, "2026-10-01T08:00");
        String[][] casos = {{"2026-10-15T08:00", "NO_CONFORME", "14"}, {"2026-10-16T08:00", "CONFORME", "15"},
                {"2026-10-17T08:00", "CONFORME", "16"}};
        for (String[] c : casos) {
            registrar(l1, 1, Map.of("etapa", "SIEMBRA", "cultivoId", "1", "fechaHecho", c[0],
                    "preparacionId", String.valueOf(prep), "datos", "{\"tecnica\": \"SEMILLAS\"}"), foto())
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.condiciones[?(@.nombre == 'Espera desde la preparación')].resultado").value(c[1]))
                    .andExpect(jsonPath("$.condiciones[?(@.nombre == 'Espera desde la preparación')].mensaje")
                            .value("Pasaron " + c[2] + " días desde la preparación; la referencia es de 15 días."));
        }
        // Una preparación de otra zona no se puede vincular.
        long otra = id(registrar(l1, 1, Map.of("etapa", "PREPARACION", "zonaId", "4", "fechaHecho", "2026-10-01T08:00",
                "datos", "{\"manejoMaleza\": \"x\", \"remocion\": \"YUNTA\"}"), foto()));
        registrar(l1, 1, Map.of("etapa", "SIEMBRA", "cultivoId", "1", "fechaHecho", "2026-10-20T08:00",
                "preparacionId", String.valueOf(otra), "datos", "{\"tecnica\": \"SEMILLAS\"}"), foto())
                .andExpect(jsonPath("$.campo").value("preparacionId"));
    }

    @Test
    @DisplayName("P-V2-06-01505 / 07601 Un cuidado de riego distingue fuente y medio, y su condición lunar no aplica")
    void p_v2_06_01505() throws Exception {
        long id = id(registrar(iniciarSesion("l1"), 1, Map.of("etapa", "CUIDADO", "cultivoId", "1",
                "fechaHecho", "2026-10-18T08:00", "datos", "{\"tipo\": \"RIEGO\", \"fuenteAgua\": \"lluvia\", \"medio\": \"MANGUERA\"}"),
                foto()));
        mvc.perform(get("/api/actividades/" + id).session(iniciarSesion("l1")))
                .andExpect(jsonPath("$.condicionLunar.resultado").value("NO_APLICA"))
                .andExpect(jsonPath("$.datos.fuenteAgua").value("lluvia"))
                .andExpect(jsonPath("$.datos.medio").value("MANGUERA"));
    }

    @Test
    @DisplayName("P-V2-06-01404 / P-V2-07-02903 Fecha futura (MSG-08) y foto no admitida (MSG-07) no crean el hecho")
    void p_v2_07_02903() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        registrar(l1, 1, Map.of("etapa", "CUIDADO", "cultivoId", "1", "fechaHecho", "2026-11-01T08:00",
                "datos", "{\"tipo\": \"DESHIERBE\"}"), foto()).andExpect(jsonPath("$.codigo").value("MSG-08"));
        registrar(l1, 1, Map.of("etapa", "CUIDADO", "cultivoId", "1", "fechaHecho", "2026-10-18T08:00",
                "datos", "{\"tipo\": \"DESHIERBE\"}"), new MockMultipartFile("foto", "a.pdf", "application/pdf",
                "%PDF-1.4".getBytes())).andExpect(jsonPath("$.codigo").value("MSG-07"));
        assertThat(contar("SELECT count(*) FROM actividad")).isZero();

        long id = id(registrar(l1, 1, Map.of("etapa", "CUIDADO", "cultivoId", "1", "fechaHecho", "2026-10-18T08:00",
                "datos", "{\"tipo\": \"DESHIERBE\"}"), foto()));
        mvc.perform(multipart("/api/actividades/" + id + "/correcciones")
                        .file(new MockMultipartFile("foto", "a.pdf", "application/pdf", "%PDF-1.4".getBytes()))
                        .param("motivo", "Foto equivocada").param("versionBase", "1")
                        .param("claveEnvio", UUID.randomUUID().toString()).session(l1).with(csrf()))
                .andExpect(jsonPath("$.codigo").value("MSG-07"));
        assertThat(contar("SELECT count(*) FROM actividad_version WHERE actividad_id = " + id)).isEqualTo(1);
    }

    @Test
    @DisplayName("P-V2-07-01606 Corregir una revisión superada de otra etapa: MSG-50 y se conserva el primer cambio")
    void p_v2_07_01606() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long id = id(registrar(l1, 1, Map.of("etapa", "CUIDADO", "cultivoId", "1", "fechaHecho", "2026-10-18T08:00",
                "datos", "{\"tipo\": \"APORQUE\"}"), foto()));
        for (int intento = 0; intento < 2; intento++) {
            ResultActions r = mvc.perform(multipart("/api/actividades/" + id + "/correcciones")
                    .param("motivo", "Fecha corregida").param("versionBase", "1").param("fechaHecho", "2026-10-17T08:00")
                    .param("claveEnvio", UUID.randomUUID().toString()).session(l1).with(csrf()));
            if (intento == 0) {
                r.andExpect(status().isCreated()).andExpect(jsonPath("$.version").value(2));
            } else {
                r.andExpect(status().isConflict()).andExpect(jsonPath("$.codigo").value("MSG-50"));
            }
        }
        mvc.perform(get("/api/actividades/" + id + "/revisiones").session(l1))
                .andExpect(jsonPath("$.revisiones", hasSize(2)))
                .andExpect(jsonPath("$.revisiones[0].motivo").value("Fecha corregida"))
                .andExpect(jsonPath("$.revisiones[0].autor").value("Líder 1"));
    }

    @Test
    @DisplayName("P-V2-07-03102 / 03104 Revisión del checklist con motivo exigido (MSG-54) y resultados versionados")
    void p_v2_07_03102() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long id = preparacion(l1, "2026-10-10T08:00");
        mvc.perform(get("/api/actividades/" + id + "/checklist").session(l1))
                .andExpect(jsonPath("$.revision").doesNotExist())
                .andExpect(jsonPath("$.items[?(@.codigo == 'FOTO_EVIDENCIA')].resultado").value("CUMPLE"))
                .andExpect(jsonPath("$.items[?(@.codigo == 'FOTO_MUESTRA_LABOR')].resultado").value("PENDIENTE"));

        String sinMotivo = """
                {"versionEsperada": 1, "resultados": [{"codigo": "DATOS_MALEZA", "resultado": "NO_CUMPLE"}]}""";
        mvc.perform(put("/api/actividades/" + id + "/checklist").session(l1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(sinMotivo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("MSG-54"))
                .andExpect(jsonPath("$.campo").value("item-DATOS_MALEZA"))
                .andExpect(jsonPath("$.mensaje").value("Indica por qué marcaste «no cumple» en «Se retiró la maleza y "
                        + "se esparció desmenuzada para abonar el suelo.» antes de guardar la revisión."));
        assertThat(contar("SELECT count(*) FROM revision_checklist")).isZero();

        mvc.perform(put("/api/actividades/" + id + "/checklist").session(l1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"versionEsperada": 1, "resultados": [
                                  {"codigo": "FOTO_MUESTRA_LABOR", "resultado": "CUMPLE"},
                                  {"codigo": "DATOS_MALEZA", "resultado": "NO_CUMPLE", "motivo": "Quedó maleza en el borde"},
                                  {"codigo": "DATOS_REMOCION", "resultado": "NO_APLICA", "motivo": "Terreno ya removido"}]}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revision").value(1))
                .andExpect(jsonPath("$.revisadaPor").value("Líder 1"))
                .andExpect(jsonPath("$.items[?(@.codigo == 'DATOS_MALEZA')].motivo").value("Quedó maleza en el borde"))
                .andExpect(jsonPath("$.items[?(@.codigo == 'DATOS_REMOCION')].resultado").value("NO_APLICA"));
        assertThat(contar("SELECT count(*) FROM resultado_item WHERE actor_id = 1")).isEqualTo(5);
    }

    @Test
    @DisplayName("P-V2-07-01607 Sustituir la foto deja pendiente el control de la foto y conserva los independientes")
    void p_v2_07_01607() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long id = preparacion(l1, "2026-10-10T08:00");
        mvc.perform(put("/api/actividades/" + id + "/checklist").session(l1).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"versionEsperada": 1, "resultados": [
                          {"codigo": "FOTO_MUESTRA_LABOR", "resultado": "CUMPLE"},
                          {"codigo": "DATOS_MALEZA", "resultado": "CUMPLE"}]}""")).andExpect(status().isOk());
        byte[] otra = otraImagen(ImagenesPrueba.f1());
        mvc.perform(multipart("/api/actividades/" + id + "/correcciones")
                        .file(new MockMultipartFile("foto", "g.jpg", "image/jpeg", otra))
                        .param("motivo", "Foto más clara").param("versionBase", "1")
                        .param("claveEnvio", UUID.randomUUID().toString()).session(l1).with(csrf()))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/actividades/" + id + "/checklist").session(l1))
                .andExpect(jsonPath("$.version").value(2))
                .andExpect(jsonPath("$.revision").value(1))
                .andExpect(jsonPath("$.items[?(@.codigo == 'FOTO_MUESTRA_LABOR')].resultado").value("PENDIENTE"))
                .andExpect(jsonPath("$.items[?(@.codigo == 'DATOS_MALEZA')].resultado").value("CUMPLE"));
        // La revisión de la versión 1 se conserva en el historial.
        assertThat(contar("SELECT count(*) FROM revision_checklist")).isEqualTo(2);
    }

    /** Otra imagen válida con el mismo contenido visual: un byte más tras el marcador final cambia su huella. */
    private static byte[] otraImagen(byte[] base) {
        byte[] b = java.util.Arrays.copyOf(base, base.length + 1);
        b[b.length - 1] = 7;
        return b;
    }

    @Test
    @DisplayName("P-V2-08-03201 / 03202 Calendario de hechos por período, con fecha del hecho y de registro diferenciadas")
    void p_v2_08_03201() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        preparacion(l1, "2026-09-15T08:00");
        registrar(l1, 1, Map.of("etapa", "CUIDADO", "cultivoId", "2", "fechaHecho", "2026-10-20T08:00",
                "datos", "{\"tipo\": \"DESHIERBE\"}"), foto());
        mvc.perform(get("/api/huertos/1/calendario-hechos?desde=2026-10-01&hasta=2026-10-31").session(l1))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].etapa").value("CUIDADO"))
                .andExpect(jsonPath("$[0].fecha").value("2026-10-20"))
                .andExpect(jsonPath("$[0].registradaEn").value("2026-10-31T17:00:00Z"));
        mvc.perform(get("/api/huertos/1/calendario-hechos?desde=2026-09-01&hasta=2026-09-30").session(l1))
                .andExpect(jsonPath("$[0].etapa").value("PREPARACION"))
                .andExpect(jsonPath("$[0].fechaHechoLocal").value("2026-09-15T08:00"));
        mvc.perform(get("/api/huertos/2/calendario-hechos").session(l1)).andExpect(jsonPath("$.codigo").value("MSG-47"));
    }

    @Test
    @DisplayName("P-V2-07-08201 Fotos de un cultivo: solo las de ese cultivo, con etapa y fecha")
    void p_v2_07_08201() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        registrar(l1, 1, Map.of("etapa", "CUIDADO", "cultivoId", "1", "fechaHecho", "2026-10-10T08:00",
                "datos", "{\"tipo\": \"DESHIERBE\"}"), foto());
        registrar(l1, 1, Map.of("etapa", "CUIDADO", "cultivoId", "1", "fechaHecho", "2026-10-25T08:00",
                "datos", "{\"tipo\": \"REPLANTE\"}"), foto());
        registrar(l1, 1, Map.of("etapa", "CUIDADO", "cultivoId", "2", "fechaHecho", "2026-10-26T08:00",
                "datos", "{\"tipo\": \"APORQUE\"}"), foto());
        mvc.perform(get("/api/cultivos/1/fotos").session(l1))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].fechaHechoLocal").value("2026-10-10T08:00"))
                .andExpect(jsonPath("$[1].etapa").value("CUIDADO"));
    }

    @Test
    @DisplayName("P-V2-08-05501 / 05601 Galería: solo la foto autorizada de la versión vigente de un huerto público")
    void p_v2_08_05501() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        String a = registrar(l1, 1, Map.of("etapa", "CUIDADO", "cultivoId", "1", "fechaHecho", "2026-10-10T08:00",
                "datos", "{\"tipo\": \"DESHIERBE\"}"), foto()).andReturn().getResponse().getContentAsString();
        long actividad = ((Number) JsonPath.read(a, "$.id")).longValue();
        long fotoPublica = ((Number) JsonPath.read(a, "$.fotoId")).longValue();
        String b = registrar(l1, 1, Map.of("etapa", "CUIDADO", "cultivoId", "2", "fechaHecho", "2026-10-11T08:00",
                "datos", "{\"tipo\": \"APORQUE\"}"), foto()).andReturn().getResponse().getContentAsString();
        long fotoPrivada = ((Number) JsonPath.read(b, "$.fotoId")).longValue();

        mvc.perform(get("/api/publico/huertos/1/galeria")).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/fotos/" + fotoPublica)).andExpect(status().isNotFound());
        mvc.perform(put("/api/fotos/" + fotoPublica + "/publicacion").session(l1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"publicar\": true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.publica").value(true));
        mvc.perform(get("/api/publico/huertos/1/galeria"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].fotoId").value(fotoPublica))
                .andExpect(jsonPath("$[0].etapa").value("CUIDADO"));
        mvc.perform(get("/api/fotos/" + fotoPublica)).andExpect(status().isOk());
        mvc.perform(get("/api/fotos/" + fotoPrivada)).andExpect(status().isNotFound());

        // Una corrección con otra foto deja la anterior como histórica: sale de la galería y vuelve a ser privada.
        mvc.perform(multipart(HttpMethod.POST, "/api/actividades/" + actividad + "/correcciones")
                .file(new MockMultipartFile("foto", "g.jpg", "image/jpeg", otraImagen(ImagenesPrueba.f1())))
                .param("motivo", "Otra foto").param("versionBase", "1")
                .param("claveEnvio", UUID.randomUUID().toString()).session(l1).with(csrf()))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/publico/huertos/1/galeria")).andExpect(jsonPath("$[*].fotoId", not(hasItem(fotoPublica))));
        mvc.perform(get("/api/fotos/" + fotoPublica)).andExpect(status().isNotFound());
        // Un huerto privado no tiene galería pública; otra cuenta no publica fotos ajenas.
        mvc.perform(get("/api/publico/huertos/3/galeria")).andExpect(jsonPath("$.codigo").value("MSG-14"));
        mvc.perform(put("/api/fotos/" + fotoPrivada + "/publicacion").session(iniciarSesion("l2")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"publicar\": true}"))
                .andExpect(jsonPath("$.codigo").value("MSG-03"));
    }

    @Test
    @DisplayName("P-V2-06-07901 / 08001 Limpieza y secado vinculados a su cosecha; el secado muestra su intervalo")
    void p_v2_06_08001() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long cos = cosecha(l1, "2026-10-12T09:00");
        registrar(l1, 1, Map.of("etapa", "LIMPIEZA", "cultivoId", "1", "fechaHecho", "2026-10-12T15:00",
                "cosechaId", String.valueOf(cos), "datos", "{\"procedimiento\": \"Selección y lavado\", \"lugar\": \"Galpón\"}"),
                foto()).andExpect(jsonPath("$.vinculos[0].actividadId").value(cos))
                .andExpect(jsonPath("$.datos.lugar").value("Galpón"));
        registrar(l1, 1, Map.of("etapa", "SECADO", "cultivoId", "1", "fechaHecho", "2026-10-13T08:00",
                "cosechaId", String.valueOf(cos),
                "datos", "{\"inicio\": \"2026-10-13\", \"fin\": \"2026-10-25\", \"sombra\": true, \"techo\": true}"), foto())
                .andExpect(jsonPath("$.condiciones[?(@.nombre == 'Duración del secado')].resultado").value("CONFORME"))
                .andExpect(jsonPath("$.condiciones[?(@.nombre == 'Duración del secado')].origen").value("OBSERVADA"));
        // Una cosecha posterior al hecho no puede ser su origen.
        long tardia = cosecha(l1, "2026-10-28T09:00");
        registrar(l1, 1, Map.of("etapa", "LIMPIEZA", "cultivoId", "1", "fechaHecho", "2026-10-20T15:00",
                "cosechaId", String.valueOf(tardia), "datos", "{\"procedimiento\": \"x\"}"), foto())
                .andExpect(jsonPath("$.campo").value("cosechaId"));
    }
}
