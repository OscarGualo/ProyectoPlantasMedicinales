package ec.epn.huertos.bodega;

import com.jayway.jsonpath.JsonPath;
import ec.epn.huertos.PruebaIntegracion;
import ec.epn.huertos.fotos.ImagenesPrueba;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Bodega, existencias y lotes de F6 (I2-05; HU-033, HU-060 a HU-063, HU-081). El reloj fijo es el 31/10/2026. */
class BodegaPruebaIntegracion extends PruebaIntegracion {

    private ResultActions json(MockHttpSession s, MockHttpServletRequestBuilder b, String cuerpo) throws Exception {
        return mvc.perform(b.session(s).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private static long id(ResultActions r, String ruta) throws Exception {
        return ((Number) JsonPath.read(r.andReturn().getResponse().getContentAsString(), ruta)).longValue();
    }

    private long espacio(MockHttpSession s, String codigo, String finalidad, String categorias) throws Exception {
        return id(json(s, post("/api/huertos/1/espacios"), """
                {"codigo": "%s", "nombre": "Espacio %s", "finalidad": "%s", "ubicacion": "Junto a la casa comunal",
                 "condiciones": {}, "categorias": [%s]}""".formatted(codigo, codigo, finalidad, categorias))
                .andExpect(status().isCreated()), "$.id");
    }

    private long recurso(MockHttpSession s, String nombre, String categoria, String unidad, Long espacio) throws Exception {
        return id(json(s, post("/api/huertos/1/recursos"), """
                {"nombre": "%s", "categoria": "%s", "unidad": "%s", "espacioId": %s}"""
                .formatted(nombre, categoria, unidad, espacio)).andExpect(status().isCreated()), "$.id");
    }

    private ResultActions mover(MockHttpSession s, long recurso, String tipo, String cantidad, String unidad, String clave)
            throws Exception {
        return json(s, post("/api/huertos/1/movimientos"), """
                {"recursoId": %d, "tipo": "%s", "cantidad": %s, "unidad": "%s", "motivo": "Motivo de prueba",
                 "claveEnvio": "%s"}""".formatted(recurso, tipo, cantidad, unidad, clave));
    }

    private ResultActions mover(MockHttpSession s, long recurso, String tipo, String cantidad, String unidad)
            throws Exception {
        return mover(s, recurso, tipo, cantidad, unidad, UUID.randomUUID().toString());
    }

    private String existencias(MockHttpSession s, long recurso) throws Exception {
        String r = mvc.perform(get("/api/huertos/1/recursos").session(s)).andReturn().getResponse().getContentAsString();
        List<Object> v = JsonPath.read(r, "$[?(@.id == " + recurso + ")].existencias");
        return new java.math.BigDecimal(v.get(0).toString()).stripTrailingZeros().toPlainString();
    }

    private int contar(String sql) {
        return jdbc.sql(sql).query(Integer.class).single();
    }

    @Test
    @DisplayName("P-V2-09-03301 Cada finalidad conserva por separado sus condiciones y rechaza las que no le corresponden")
    void p_v2_09_03301() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        json(l1, post("/api/huertos/1/espacios"), """
                {"codigo": "B1", "nombre": "Bodega de herramientas", "finalidad": "BODEGA", "ubicacion": "Casa comunal",
                 "condiciones": {"seguridad": true, "humedad": true, "techo": true, "ventilacion": false},
                 "categorias": ["HERRAMIENTA", "SEMILLA"]}""").andExpect(status().isCreated());
        json(l1, post("/api/huertos/1/espacios"), """
                {"codigo": "S1", "nombre": "Secadero", "finalidad": "SECADO", "ubicacion": "Patio cubierto",
                 "condiciones": {"techo": true, "luz": true, "ventilacion": true}, "categorias": []}""")
                .andExpect(status().isCreated());
        json(l1, post("/api/huertos/1/espacios"), """
                {"codigo": "C1", "nombre": "Conservación", "finalidad": "CONSERVACION", "ubicacion": "Cuarto oscuro",
                 "condiciones": {"luz": true, "humedad": true}, "categorias": ["LOTE_EMPACADO"]}""")
                .andExpect(status().isCreated());
        // Un secadero no declara seguridad ni guarda herramientas.
        json(l1, post("/api/huertos/1/espacios"), """
                {"codigo": "S2", "nombre": "Otro", "finalidad": "SECADO", "ubicacion": "Patio",
                 "condiciones": {"seguridad": true}, "categorias": []}""")
                .andExpect(jsonPath("$.campo").value("condiciones"));
        json(l1, post("/api/huertos/1/espacios"), """
                {"codigo": "S3", "nombre": "Otro", "finalidad": "SECADO", "ubicacion": "Patio",
                 "condiciones": {}, "categorias": ["HERRAMIENTA"]}""")
                .andExpect(jsonPath("$.campo").value("categorias"));
        json(l1, post("/api/huertos/1/espacios"), """
                {"codigo": "b1", "nombre": "Duplicado", "finalidad": "BODEGA", "ubicacion": "Casa",
                 "condiciones": {}, "categorias": ["ABONO"]}""")
                .andExpect(jsonPath("$.campo").value("codigo"));

        mvc.perform(get("/api/huertos/1/espacios").session(l1))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].codigo").value("B1"))
                .andExpect(jsonPath("$[0].condiciones[?(@.clave == 'seguridad')].declarada").value(true))
                .andExpect(jsonPath("$[0].condiciones[?(@.clave == 'ventilacion')].declarada").value(false))
                .andExpect(jsonPath("$[0].condiciones[?(@.clave == 'luz')]").isEmpty())
                .andExpect(jsonPath("$[2].codigo").value("S1"))
                .andExpect(jsonPath("$[2].condiciones[?(@.clave == 'techo')].declarada").value(true))
                .andExpect(jsonPath("$[2].condiciones[?(@.clave == 'seguridad')]").isEmpty());
        mvc.perform(get("/api/huertos/1/espacios").session(iniciarSesion("l2")))
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
    }

    @Test
    @DisplayName("P-V2-09-06001 El recurso permitido se identifica por nombre, categoría, ubicación y unidad")
    void p_v2_09_06001() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long b1 = espacio(l1, "B1", "BODEGA", "\"SEMILLA\", \"ESQUEJE\"");
        recurso(l1, "Semillas de manzanilla", "SEMILLA", "g", b1);
        json(l1, post("/api/huertos/1/recursos"), """
                {"nombre": "Abono", "categoria": "ABONO", "unidad": "kg", "espacioId": %d}""".formatted(b1))
                .andExpect(jsonPath("$.campo").value("espacioId"))
                .andExpect(jsonPath("$.mensaje").value("Completa el campo obligatorio: Espacio que admita abono."));
        json(l1, post("/api/huertos/1/recursos"), """
                {"nombre": "Abono", "categoria": "ABONO", "unidad": "toneladas", "espacioId": null}""")
                .andExpect(jsonPath("$.campo").value("unidad"));
        mvc.perform(get("/api/huertos/1/recursos").session(l1))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Semillas de manzanilla"))
                .andExpect(jsonPath("$[0].categoriaEtiqueta").value("Semilla"))
                .andExpect(jsonPath("$[0].espacio").value("B1 · Espacio B1"))
                .andExpect(jsonPath("$[0].unidad").value("g"))
                .andExpect(jsonPath("$[0].existencias").value(0));
    }

    @Test
    @DisplayName("P-V2-09-06101/06102/06103/06105 Existencias, salida excesiva (MSG-35), cantidad no positiva (MSG-37) y otra unidad (MSG-55)")
    void p_v2_09_061() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long r = recurso(l1, "Abono de lombriz", "ABONO", "kg", null);
        mover(l1, r, "ENTRADA", "10", "kg").andExpect(status().isCreated()).andExpect(jsonPath("$.existencias").value(10));
        mover(l1, r, "SALIDA", "3", "kg").andExpect(status().isCreated()).andExpect(jsonPath("$.existencias").value(7));
        mvc.perform(get("/api/recursos/" + r + "/movimientos").session(l1))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].tipo").value("SALIDA"))
                .andExpect(jsonPath("$[0].autor").value("Líder 1"))
                .andExpect(jsonPath("$[0].motivo").value("Motivo de prueba"));

        mover(l1, r, "SALIDA", "8", "kg").andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MSG-35")).andExpect(jsonPath("$.campo").value("cantidad"))
                .andExpect(jsonPath("$.mensaje").value(
                        "La cantidad supera las existencias disponibles de Abono de lombriz. Revisa la cantidad que deseas retirar."));
        mover(l1, r, "SALIDA", "0", "kg").andExpect(jsonPath("$.codigo").value("MSG-37"))
                .andExpect(jsonPath("$.campo").value("cantidad"));
        mover(l1, r, "ENTRADA", "-2", "kg").andExpect(jsonPath("$.codigo").value("MSG-37"));
        mover(l1, r, "SALIDA", "2", "l").andExpect(jsonPath("$.codigo").value("MSG-55"))
                .andExpect(jsonPath("$.campo").value("unidad"))
                .andExpect(jsonPath("$.mensaje").value("Registra el movimiento en kg, que es la unidad de Abono de lombriz."));
        assertThat(existencias(l1, r)).isEqualTo("7");
        assertThat(contar("SELECT count(*) FROM movimiento_bodega")).isEqualTo(2);

        mover(l1, r, "SALIDA", "7", "kg").andExpect(status().isCreated()).andExpect(jsonPath("$.existencias").value(0));
        mover(iniciarSesion("l2"), r, "SALIDA", "1", "kg").andExpect(jsonPath("$.codigo").value("MSG-03"));
    }

    @Test
    @DisplayName("P-V2-09-06104 El reintento de una salida confirmada recupera el resultado sin aplicarla dos veces")
    void p_v2_09_06104() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long r = recurso(l1, "Esquejes de ruda", "ESQUEJE", "unidades", null);
        mover(l1, r, "ENTRADA", "10", "unidades");
        String clave = UUID.randomUUID().toString();
        long m = id(mover(l1, r, "SALIDA", "3", "unidades", clave).andExpect(status().isCreated()), "$.movimiento.id");
        mover(l1, r, "SALIDA", "3", "unidades", clave).andExpect(status().isOk())
                .andExpect(jsonPath("$.movimiento.id").value(m)).andExpect(jsonPath("$.existencias").value(7));
        mover(l1, r, "SALIDA", "4", "unidades", clave).andExpect(jsonPath("$.codigo").value("MSG-24"));
        assertThat(existencias(l1, r)).isEqualTo("7");
    }

    @Test
    @DisplayName("RC-I2-19 Dos salidas concurrentes de 7 sobre un saldo de 10: una se confirma y la otra recibe MSG-35")
    void salidas_concurrentes() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long r = recurso(l1, "Plántulas de toronjil", "PLANTULA", "unidades", null);
        mover(l1, r, "ENTRADA", "10", "unidades");
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService hilos = Executors.newFixedThreadPool(2);
        List<Future<Integer>> resultados = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            Callable<Integer> tarea = () -> {
                salida.await();
                return mover(l1, r, "SALIDA", "7", "unidades").andReturn().getResponse().getStatus();
            };
            resultados.add(hilos.submit(tarea));
        }
        salida.countDown();
        List<Integer> estados = new ArrayList<>();
        for (Future<Integer> f : resultados) {
            estados.add(f.get());
        }
        hilos.shutdown();
        assertThat(estados).containsExactlyInAnyOrder(201, 409);
        assertThat(existencias(l1, r)).isEqualTo("3");
    }

    // ---------------------------------------------------------------- lotes

    private MockMultipartFile foto() {
        return new MockMultipartFile("foto", "f.jpg", "image/jpeg", ImagenesPrueba.f1());
    }

    private ResultActions hecho(MockHttpSession s, Map<String, String> campos) throws Exception {
        MockMultipartHttpServletRequestBuilder b = multipart("/api/huertos/1/actividades");
        b.file(foto());
        campos.forEach(b::param);
        b.param("claveEnvio", UUID.randomUUID().toString());
        return mvc.perform(b.session(s).with(csrf()));
    }

    private long cosecha(MockHttpSession s) throws Exception {
        return id(hecho(s, Map.of("etapa", "COSECHA", "cultivoId", "1", "fechaHecho", "2026-10-10T07:00",
                "parteCosechada", "HOJAS", "datos", "{\"sinHumedad\": true}")).andExpect(status().isCreated()), "$.id");
    }

    private ResultActions empaquetado(MockHttpSession s, long cosecha, String datos) throws Exception {
        return hecho(s, Map.of("etapa", "EMPAQUETADO", "cultivoId", "1", "fechaHecho", "2026-10-25T09:00",
                "cosechaId", String.valueOf(cosecha), "datos", datos));
    }

    @Test
    @DisplayName("P-V2-09-08101 / 06201 El empaquetado crea un lote con origen, ficha y fechas, y se ubica en conservación")
    void p_v2_09_08101() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long cosecha = cosecha(l1);
        long emp = id(empaquetado(l1, cosecha, """
                {"peso": 250, "unidad": "g", "referenciaLote": "L-TOR-01", "caducidad": "2027-04-25"}""")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.loteId").isNumber()), "$.id");
        empaquetado(l1, cosecha, """
                {"peso": 100, "unidad": "g", "referenciaLote": "l-tor-01"}""")
                .andExpect(jsonPath("$.campo").value("datos.referenciaLote"));
        assertThat(contar("SELECT count(*) FROM actividad WHERE tipo = 'EMPAQUETADO'")).isEqualTo(1);

        String lotes = mvc.perform(get("/api/huertos/1/lotes").session(l1))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].referencia").value("L-TOR-01"))
                .andExpect(jsonPath("$[0].pesoInicial").value(250))
                .andExpect(jsonPath("$[0].existencias").value(250))
                .andExpect(jsonPath("$[0].unidad").value("g"))
                .andExpect(jsonPath("$[0].empaquetadoFecha").value("2026-10-25"))
                .andExpect(jsonPath("$[0].origen.cosechaActividadId").value(cosecha))
                .andExpect(jsonPath("$[0].origen.empaquetadoActividadId").value(emp))
                .andExpect(jsonPath("$[0].origen.parteCosechada").value("HOJAS"))
                .andExpect(jsonPath("$[0].origen.cosechaFecha").value("2026-10-10"))
                .andReturn().getResponse().getContentAsString();
        long recursoLote = ((Number) JsonPath.read(lotes, "$[0].recursoId")).longValue();
        mvc.perform(get("/api/recursos/" + recursoLote + "/movimientos").session(l1))
                .andExpect(jsonPath("$[0].motivo").value("Empaquetado del lote L-TOR-01"));

        // HU-062: se ubica en un espacio de conservación propio, no en una bodega de herramientas.
        long bodega = espacio(l1, "B1", "BODEGA", "\"HERRAMIENTA\"");
        long conservacion = espacio(l1, "C1", "CONSERVACION", "\"LOTE_EMPACADO\"");
        json(l1, put("/api/recursos/" + recursoLote + "/espacio"), "{\"espacioId\": %d}".formatted(bodega))
                .andExpect(jsonPath("$.campo").value("espacioId"));
        json(l1, put("/api/recursos/" + recursoLote + "/espacio"), "{\"espacioId\": %d}".formatted(conservacion))
                .andExpect(status().isOk());
        mvc.perform(get("/api/huertos/1/espacios").session(l1))
                .andExpect(jsonPath("$[?(@.codigo == 'C1')].recursos[0].loteId").isNotEmpty());
        mvc.perform(get("/api/huertos/1/lotes").session(l1))
                .andExpect(jsonPath("$[0].espacio").value("C1 · Espacio C1"));
    }

    @Test
    @DisplayName("P-V2-09-06301 Un lote con caducidad pasada muestra su fecha y estado; otro sin fecha muestra MSG-48")
    void p_v2_09_06301() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long cosecha = cosecha(l1);
        empaquetado(l1, cosecha, "{\"peso\": 1, \"unidad\": \"kg\", \"referenciaLote\": \"L-A\", \"caducidad\": \"2026-10-30\"}")
                .andExpect(status().isCreated());
        empaquetado(l1, cosecha, "{\"peso\": 2, \"unidad\": \"kg\", \"referenciaLote\": \"L-B\"}")
                .andExpect(status().isCreated());
        empaquetado(l1, cosecha, "{\"peso\": 2, \"unidad\": \"kg\", \"caducidad\": \"2026-10-01\"}")
                .andExpect(jsonPath("$.campo").value("datos.caducidad"));
        mvc.perform(get("/api/huertos/1/lotes").session(l1))
                .andExpect(jsonPath("$[?(@.referencia == 'L-A')].estadoCaducidad").value("VENCIDA"))
                .andExpect(jsonPath("$[?(@.referencia == 'L-A')].caducidadFecha").value("2026-10-30"))
                .andExpect(jsonPath("$[?(@.referencia == 'L-B')].estadoCaducidad", contains(nullValue())))
                .andExpect(jsonPath("$[?(@.referencia == 'L-B')].avisoCaducidad").value("Caducidad no informada."));
    }

    @Test
    @DisplayName("P-V2-09-06302 La etiqueta conserva la versión de ficha del lote tras actualizar el catálogo")
    void p_v2_09_06302() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long cosecha = cosecha(l1);
        long lote = id(empaquetado(l1, cosecha, "{\"peso\": 250, \"unidad\": \"g\", \"referenciaLote\": \"L-E\"}")
                .andExpect(status().isCreated()), "$.loteId");
        mvc.perform(get("/api/lotes/" + lote + "/etiqueta").session(l1))
                .andExpect(jsonPath("$.nombreComun").value("Planta de prueba"))
                .andExpect(jsonPath("$.fichaVersion").value(1))
                .andExpect(jsonPath("$.advertencias").isEmpty())
                .andExpect(jsonPath("$.fichaActualizada").value(false))
                .andExpect(jsonPath("$.huerto").value("Huerto de prueba H1"));

        mvc.perform(put("/api/msp/fichas/TEST-FRIA").session(iniciarSesion("msp2")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"nombreComun": "Planta de prueba v2", "nombreCientifico": "Plantae probatoria",
                         "clasificacion": "FRIA", "usos": "Uso nuevo", "advertencias": "Advertencia nueva",
                         "referenciaContenido": "Documento de prueba, página 4", "versionReferencia": "TEST-2",
                         "fuenteNueva": {"titulo": "Documento institucional de prueba", "institucion": "Institución",
                                         "anio": 2026, "url": "https://ejemplo.ec/documento"}}"""))
                .andExpect(status().isOk());
        mvc.perform(get("/api/lotes/" + lote + "/etiqueta").session(l1))
                .andExpect(jsonPath("$.nombreComun").value("Planta de prueba"))
                .andExpect(jsonPath("$.fichaVersion").value(1))
                .andExpect(jsonPath("$.advertencias").isEmpty())
                .andExpect(jsonPath("$.fichaActualizada").value(true));
        mvc.perform(get("/api/lotes/" + lote + "/etiqueta").session(iniciarSesion("l2")))
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
    }
}
