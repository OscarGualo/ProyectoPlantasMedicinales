package ec.epn.huertos.institucional;

import com.jayway.jsonpath.JsonPath;
import ec.epn.huertos.PruebaIntegracion;
import ec.epn.huertos.fotos.ImagenesPrueba;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Ficha versionada, expediente institucional y publicación (F2; I2-02 e I2-03): HU-003 CA-03, HU-025, HU-026 y
 * HU-047 a HU-051, con la concurrencia de publicar frente a revocar (diseño detallado §7.1).
 */
class RevisionFichaPruebaIntegracion extends PruebaIntegracion {

    private static final String FICHA_H3 = """
            {"revisionEsperada": %d, "nombre": "%s", "provincia": "Cotopaxi", "parroquia": "Parroquia de prueba 3",
             "latitud": -0.93, "longitud": -78.61, "superficieM2": 15, "tipoHuerto": "TIERRA", "tipoCerca": "MADERA",
             "plantilla": "en tierra: eras"}""";

    private static final String PARTES_H1 = """
            {"codigo": "Z1", "nombre": "Camellón 1", "tipo": "CULTIVO", "x": -1.5, "y": -2, "ancho": 4.0, "largo": 1.2},
            {"codigo": "Z2", "nombre": "Camellón 2", "tipo": "CULTIVO", "x": -1.5, "y": 0, "ancho": 4.0, "largo": 1.2},
            {"codigo": "Z4", "nombre": "Camellón 3", "tipo": "CULTIVO", "x": -1.5, "y": 2, "ancho": 4.0, "largo": 1.2},
            {"codigo": "C1", "nombre": "Camino", "tipo": "CAMINO", "x": 1.5, "y": 0, "ancho": 1.0, "largo": 5.6},
            {"codigo": "CE1", "nombre": "Cerca", "tipo": "CERCA", "x": 0, "y": -3.2, "ancho": 8.0, "largo": 0.15}""";

    private ResultActions json(MockHttpSession s, org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder b,
                               String cuerpo) throws Exception {
        return mvc.perform(b.session(s).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private int revision(MockHttpSession s, long huerto) throws Exception {
        return JsonPath.read(mvc.perform(get("/api/huertos/" + huerto).session(s)).andReturn().getResponse()
                .getContentAsString(), "$.revision");
    }

    private long respaldo(MockHttpSession s, long huerto) throws Exception {
        String r = mvc.perform(multipart("/api/huertos/" + huerto + "/respaldos")
                        .file(new MockMultipartFile("foto", "acta.jpg", "image/jpeg", ImagenesPrueba.f1()))
                        .session(s).with(csrf()))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(r, "$.fotoId")).longValue();
    }

    private ResultActions enviar(MockHttpSession s, long huerto, int revision, long foto, UUID clave)
            throws Exception {
        return json(s, post("/api/huertos/" + huerto + "/expedientes"), """
                {"revisionEsperada": %d, "claveOperacion": "%s",
                 "fotos": [{"fotoId": %d, "finalidad": "Acta de la comunidad"}]}""".formatted(revision, clave, foto));
    }

    /** H3 (Cotopaxi, líder l5) enviado a revisión; devuelve el identificador del expediente. */
    private long enviarH3(MockHttpSession l5) throws Exception {
        String r = enviar(l5, 3, revision(l5, 3), respaldo(l5, 3), UUID.randomUUID())
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(r, "$.expedienteId")).longValue();
    }

    private ResultActions decidir(MockHttpSession s, long expediente, String resultado, String motivo, int revision)
            throws Exception {
        return json(s, post("/api/msp/expedientes/" + expediente + "/decisiones"), """
                {"resultado": "%s", "motivo": %s, "revisionEsperada": %d}""".formatted(resultado,
                motivo == null ? "null" : "\"" + motivo + "\"", revision));
    }

    private int contar(String sql) {
        return jdbc.sql(sql).query(Integer.class).single();
    }

    @Test
    @DisplayName("P-V2-02-00303 Cambiar la ubicación publicada deja el huerto en borrador y fuera de las vistas públicas")
    void p_v2_02_00303() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        json(l1, put("/api/huertos/1/ficha"), """
                {"revisionEsperada": 1, "nombre": "Huerto de prueba H1", "provincia": "Pichincha",
                 "parroquia": "Parroquia de prueba 1", "latitud": -0.21, "longitud": -78.51, "superficieM2": 25,
                 "tipoHuerto": "TIERRA", "tipoCerca": "CERCA_VIVA", "plantilla": "en tierra: camellones"}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revision").value(2))
                .andExpect(jsonPath("$.estado").value("BORRADOR"))
                .andExpect(jsonPath("$.publicacionRetirada").value(true));

        mvc.perform(get("/api/publico/huertos")).andExpect(jsonPath("$[*].id", not(hasItem(1))));
        mvc.perform(get("/api/publico/huertos/1")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("MSG-14"));
        mvc.perform(get("/api/publico/huertos/1/reto")).andExpect(status().isNotFound());
        assertThat(contar("SELECT count(*) FROM publicacion_huerto WHERE huerto_id = 1 "
                + "AND causa_retiro = 'CAMBIO_DATO_REVISADO'")).isEqualTo(1);
        // El líder conserva la gestión privada (RF-086).
        mvc.perform(get("/api/huertos/1/cultivos").session(l1)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("P-V2-04-02501 Nueva configuración: tipo, cerca y partes en una versión; los cultivos conservan su zona")
    void p_v2_04_02501() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        json(l1, put("/api/huertos/1/ficha"), """
                {"revisionEsperada": 1, "nombre": "Huerto de prueba H1", "provincia": "Pichincha",
                 "parroquia": "Parroquia de prueba 1", "latitud": -0.2, "longitud": -78.5, "superficieM2": 25,
                 "tipoHuerto": "TIERRA", "tipoCerca": "MALLA", "plantilla": "en tierra: camellones",
                 "partes": [%s,
                   {"codigo": "B1", "nombre": "Bodega", "tipo": "BODEGA", "x": 3.5, "y": 2.5, "ancho": 1.6, "largo": 1.6},
                   {"codigo": "Z5", "nombre": "Camellón nuevo", "tipo": "CULTIVO", "x": 3.0, "y": -1.5, "ancho": 2.0, "largo": 1.0}]}"""
                        .formatted(PARTES_H1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revision").value(2))
                .andExpect(jsonPath("$.tipoCerca").value("MALLA"));

        mvc.perform(get("/api/huertos/1/zonas").session(l1))
                .andExpect(jsonPath("$", hasSize(7)))
                .andExpect(jsonPath("$[?(@.codigo == 'Z5')].tipo").value("CULTIVO"))
                .andExpect(jsonPath("$[?(@.codigo == 'B1')].geometria.x").value(3.5))
                .andExpect(jsonPath("$[?(@.codigo == 'B1')].geometria.alto").value(1.8));
        // La revisión captura sus zonas y la anterior conserva las suyas.
        assertThat(contar("SELECT count(*) FROM zona_revision_huerto z JOIN revision_huerto r "
                + "ON r.id = z.revision_huerto_id WHERE r.huerto_id = 1 AND r.numero = 2")).isEqualTo(7);
        assertThat(contar("SELECT count(*) FROM zona_revision_huerto WHERE revision_huerto_id = 1")).isEqualTo(6);
        mvc.perform(get("/api/huertos/1/cultivos").session(l1))
                .andExpect(jsonPath("$[?(@.id == 1)].zonaId").value(1));
    }

    @Test
    @DisplayName("P-V2-04-02502 Una zona con cultivo no se retira (MSG-31) hasta reasignarlo a una zona propia cultivable")
    void p_v2_04_02502() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        // Sin Z1 (tiene K1 sembrado): rechazo y configuración intacta.
        String sinZ1 = """
                {"revisionEsperada": %d, "nombre": "Huerto de prueba H1", "provincia": "Pichincha",
                 "parroquia": "Parroquia de prueba 1", "latitud": -0.2, "longitud": -78.5, "superficieM2": 25,
                 "tipoHuerto": "TIERRA", "tipoCerca": "CERCA_VIVA", "plantilla": "en tierra: camellones",
                 "partes": [
                   {"codigo": "Z2", "nombre": "Camellón 2", "tipo": "CULTIVO", "x": -1.5, "y": 0, "ancho": 4.0, "largo": 1.2},
                   {"codigo": "Z4", "nombre": "Camellón 3", "tipo": "CULTIVO", "x": -1.5, "y": 2, "ancho": 4.0, "largo": 1.2}]}""";
        json(l1, put("/api/huertos/1/ficha"), sinZ1.formatted(1))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MSG-31"))
                .andExpect(jsonPath("$.mensaje").value("Reasigna los cultivos de esta zona antes de retirarla."));
        mvc.perform(get("/api/huertos/1/zonas").session(l1)).andExpect(jsonPath("$", hasSize(6)));
        mvc.perform(get("/api/huertos/1").session(l1)).andExpect(jsonPath("$.revision").value(1));

        // No se reasigna a una zona que no es de cultivo ni a una de otro huerto.
        json(l1, patch("/api/cultivos/1/zona"), "{\"zonaId\": 5}").andExpect(jsonPath("$.codigo").value("MSG-29"));
        json(l1, patch("/api/cultivos/1/zona"), "{\"zonaId\": 3}").andExpect(jsonPath("$.codigo").value("MSG-09"));
        json(l1, patch("/api/cultivos/1/zona"), "{\"zonaId\": 4}").andExpect(status().isOk())
                .andExpect(jsonPath("$.zonaId").value(4));

        json(l1, put("/api/huertos/1/ficha"), sinZ1.formatted(1)).andExpect(status().isOk())
                .andExpect(jsonPath("$.revision").value(2));
        mvc.perform(get("/api/huertos/1/zonas").session(l1))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].codigo", not(hasItem("Z1"))));
        // La zona retirada conserva su identidad y no admite cultivos nuevos.
        assertThat(contar("SELECT count(*) FROM zona WHERE id = 1 AND NOT activa")).isEqualTo(1);
        json(l1, post("/api/huertos/1/cultivos"), "{\"plantaId\": 1, \"zonaId\": 1}")
                .andExpect(jsonPath("$.codigo").value("MSG-09"));
    }

    @Test
    @DisplayName("P-V2-02-04701 Ficha enviada: queda en revisión con la revisión exacta y sus respaldos; el reenvío es idempotente")
    void p_v2_02_04701() throws Exception {
        MockHttpSession l5 = iniciarSesion("l5");
        long foto = respaldo(l5, 3);
        UUID clave = UUID.randomUUID();
        String r = enviar(l5, 3, 1, foto, clave)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.revision").value(1))
                .andExpect(jsonPath("$.numeroEnvio").value(1))
                .andExpect(jsonPath("$.estado").value("EN_REVISION"))
                .andReturn().getResponse().getContentAsString();
        Number expediente = JsonPath.read(r, "$.expedienteId");

        // Reenvío idéntico ante una respuesta incierta: el mismo expediente (RV2-09).
        enviar(l5, 3, 1, foto, clave).andExpect(status().isCreated())
                .andExpect(jsonPath("$.expedienteId").value(expediente));
        // La misma clave con otros datos: MSG-24. Otro envío mientras sigue abierto: MSG-34.
        enviar(l5, 3, 1, respaldo(l5, 3), clave).andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MSG-24"));
        enviar(l5, 3, 1, respaldo(l5, 3), UUID.randomUUID()).andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MSG-34"));

        mvc.perform(get("/api/huertos/3").session(l5)).andExpect(jsonPath("$.estado").value("EN_REVISION"));
        assertThat(contar("SELECT count(*) FROM expediente_huerto WHERE huerto_id = 3")).isEqualTo(1);
        assertThat(contar("SELECT count(*) FROM expediente_huerto_foto WHERE expediente_huerto_id = " + expediente
                + " AND foto_id = " + foto)).isEqualTo(1);
        // El líder ve su respaldo; un visitante, no.
        mvc.perform(get("/api/fotos/" + foto).session(l5)).andExpect(status().isOk());
        mvc.perform(get("/api/fotos/" + foto)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Enviar exige respaldo (MSG-04), parroquia (MSG-04) y coordenadas (MSG-21); no admite fotos ajenas")
    void envioIncompleto() throws Exception {
        MockHttpSession l5 = iniciarSesion("l5");
        json(l5, post("/api/huertos/3/expedientes"), """
                {"revisionEsperada": 1, "claveOperacion": "%s", "fotos": []}""".formatted(UUID.randomUUID()))
                .andExpect(jsonPath("$.codigo").value("MSG-04"))
                .andExpect(jsonPath("$.mensaje").value("Completa el campo obligatorio: Respaldo fotográfico."));
        // La foto de una planta de otro huerto no sirve de respaldo.
        jdbc.sql("UPDATE planta SET foto_id = :f WHERE id = 1").param("f", respaldo(l5, 3)).update();
        long ajena = jdbc.sql("SELECT foto_id FROM planta WHERE id = 1").query(Long.class).single();
        enviar(l5, 3, 1, ajena, UUID.randomUUID()).andExpect(jsonPath("$.codigo").value("MSG-04"));

        json(l5, put("/api/huertos/3/ficha"), """
                {"revisionEsperada": 1, "nombre": "Huerto de prueba H3", "provincia": "Cotopaxi"}""")
                .andExpect(status().isOk());
        enviar(l5, 3, 2, respaldo(l5, 3), UUID.randomUUID())
                .andExpect(jsonPath("$.mensaje").value("Completa el campo obligatorio: Parroquia."));
        json(l5, put("/api/huertos/3/ficha"), """
                {"revisionEsperada": 2, "nombre": "Huerto de prueba H3", "provincia": "Cotopaxi", "parroquia": "P3"}""")
                .andExpect(status().isOk());
        enviar(l5, 3, 3, respaldo(l5, 3), UUID.randomUUID()).andExpect(jsonPath("$.codigo").value("MSG-21"));
    }

    @Test
    @DisplayName("P-V2-02-02601 El MSP ve el expediente de su territorio con acceso registrado; otro territorio, MSG-47")
    void p_v2_02_02601() throws Exception {
        MockHttpSession msp1 = iniciarSesion("msp1");
        mvc.perform(get("/api/msp/expedientes/1").session(msp1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resumen.huerto").value("Huerto de prueba H1"))
                .andExpect(jsonPath("$.ficha.numero").value(1))
                .andExpect(jsonPath("$.ficha.campos[?(@.clave == 'provincia')].valor").value("Pichincha"))
                .andExpect(jsonPath("$.ficha.zonas", hasSize(6)))
                .andExpect(jsonPath("$.decisiones[0].resultado").value("VALIDADA"))
                .andExpect(jsonPath("$.validacionVigenteId").value(1));
        assertThat(contar("SELECT count(*) FROM acceso_expediente WHERE expediente_huerto_id = 1 "
                + "AND usuario_id = 6 AND asignacion_id = 6")).isEqualTo(1);

        mvc.perform(get("/api/msp/expedientes/2").session(msp1))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
        mvc.perform(get("/api/msp/expedientes/999").session(msp1))
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
        assertThat(contar("SELECT count(*) FROM acceso_expediente WHERE expediente_huerto_id = 2")).isZero();
        // La bandeja solo lista expedientes del territorio; un líder no puede abrirla.
        mvc.perform(get("/api/msp/expedientes").session(msp1))
                .andExpect(jsonPath("$[*].huertoId", not(hasItem(2))))
                .andExpect(jsonPath("$[*].id", hasItem(1)));
        mvc.perform(get("/api/msp/expedientes/1").session(iniciarSesion("l1")))
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
    }

    @Test
    @DisplayName("P-V2-02-04801 Validación de la revisión vigente: registra actor e instante y habilita publicar")
    void p_v2_02_04801() throws Exception {
        MockHttpSession l5 = iniciarSesion("l5");
        long expediente = enviarH3(l5);
        MockHttpSession msp2 = iniciarSesion("msp2");
        mvc.perform(get("/api/msp/expedientes").session(msp2))
                .andExpect(jsonPath("$[0].id").value(expediente))
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"));
        decidir(msp2, expediente, "VALIDADA", null, 1)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resultado").value("VALIDADA"))
                .andExpect(jsonPath("$.actor").value("Representante MSP nacional"))
                .andExpect(jsonPath("$.decididaEn").value("2026-10-31T17:00:00Z"));
        // Un segundo acto sobre el mismo expediente: MSG-34.
        decidir(msp2, expediente, "OBSERVADA", "Tarde", 1).andExpect(jsonPath("$.codigo").value("MSG-34"));

        mvc.perform(get("/api/huertos/3").session(l5)).andExpect(jsonPath("$.estado").value("VALIDADO"));
        json(l5, post("/api/huertos/3/publicacion"), "{\"revisionEsperada\": 1}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PUBLICADO"));
        mvc.perform(get("/api/publico/huertos")).andExpect(jsonPath("$[*].id", hasItem(3)));
        mvc.perform(get("/api/publico/huertos/3")).andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoCerca").value("Madera"));
    }

    @Test
    @DisplayName("P-V2-02-04802 Decisión sobre una revisión superada: MSG-34 y la nueva no queda habilitada")
    void p_v2_02_04802() throws Exception {
        MockHttpSession l5 = iniciarSesion("l5");
        long expediente = enviarH3(l5);
        json(l5, put("/api/huertos/3/ficha"), FICHA_H3.formatted(1, "Huerto H3 corregido")).andExpect(status().isOk());

        MockHttpSession msp2 = iniciarSesion("msp2");
        decidir(msp2, expediente, "VALIDADA", null, 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MSG-34"));
        decidir(msp2, expediente, "VALIDADA", null, 2).andExpect(jsonPath("$.codigo").value("MSG-34"));
        mvc.perform(get("/api/msp/expedientes/" + expediente).session(msp2))
                .andExpect(jsonPath("$.decidible").value(false))
                .andExpect(jsonPath("$.revisionVigente").value(2));

        json(l5, post("/api/huertos/3/publicacion"), "{\"revisionEsperada\": 2}")
                .andExpect(jsonPath("$.codigo").value("MSG-32"));
        assertThat(contar("SELECT count(*) FROM decision_msp WHERE expediente_huerto_id = " + expediente)).isZero();
    }

    @Test
    @DisplayName("P-V2-02-04901 Observación motivada: el líder recibe MSG-33; sin motivo, MSG-04")
    void p_v2_02_04901() throws Exception {
        MockHttpSession l5 = iniciarSesion("l5");
        long expediente = enviarH3(l5);
        MockHttpSession msp2 = iniciarSesion("msp2");
        decidir(msp2, expediente, "OBSERVADA", null, 1)
                .andExpect(jsonPath("$.codigo").value("MSG-04"))
                .andExpect(jsonPath("$.mensaje").value("Completa el campo obligatorio: Motivo de la observación."));
        decidir(msp2, expediente, "OBSERVADA", "La parroquia no coincide con el acta", 1)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.motivo").value("La parroquia no coincide con el acta"));

        mvc.perform(get("/api/huertos/3").session(l5))
                .andExpect(jsonPath("$.estado").value("OBSERVADO"))
                .andExpect(jsonPath("$.observacion")
                        .value("Revisa la observación del MSP: La parroquia no coincide con el acta."))
                .andExpect(jsonPath("$.expedienteObservadoId").value(expediente));
    }

    @Test
    @DisplayName("P-V2-02-05001 Subsanación reenviada con la nueva revisión; la observación anterior sigue accesible")
    void p_v2_02_05001() throws Exception {
        MockHttpSession l5 = iniciarSesion("l5");
        long observado = enviarH3(l5);
        MockHttpSession msp2 = iniciarSesion("msp2");
        decidir(msp2, observado, "OBSERVADA", "Falta la parroquia correcta", 1).andExpect(status().isCreated());

        json(l5, put("/api/huertos/3/ficha"), FICHA_H3.formatted(1, "Huerto H3 subsanado"))
                .andExpect(jsonPath("$.revision").value(2))
                .andExpect(jsonPath("$.estado").value("BORRADOR"))
                .andExpect(jsonPath("$.observacion").exists());
        String r = enviar(l5, 3, 2, respaldo(l5, 3), UUID.randomUUID())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.revision").value(2))
                .andExpect(jsonPath("$.subsanaExpedienteId").value(observado))
                .andReturn().getResponse().getContentAsString();
        Number nuevo = JsonPath.read(r, "$.expedienteId");

        mvc.perform(get("/api/huertos/3/expedientes").session(l5))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].expedienteId").value(nuevo))
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"))
                .andExpect(jsonPath("$[1].estado").value("OBSERVADA"))
                .andExpect(jsonPath("$[1].decisiones[0].motivo").value("Falta la parroquia correcta"));
        mvc.perform(get("/api/msp/expedientes/" + nuevo).session(msp2))
                .andExpect(jsonPath("$.resumen.subsanaExpedienteId").value(observado))
                .andExpect(jsonPath("$.historial", hasSize(2)))
                .andExpect(jsonPath("$.decidible").value(true));
    }

    @Test
    @DisplayName("P-V2-02-05101 y 05102 Revocación trazable: el huerto sale de mapa, ficha, 3D y reto; el líder conserva la gestión")
    void p_v2_02_05101() throws Exception {
        MockHttpSession msp1 = iniciarSesion("msp1");
        json(msp1, post("/api/msp/huertos/1/revocacion"), "{\"validacionEsperada\": 1, \"motivo\": \"  \"}")
                .andExpect(jsonPath("$.mensaje").value("Completa el campo obligatorio: Motivo de la revocación."));
        json(msp1, post("/api/msp/huertos/1/revocacion"), "{\"validacionEsperada\": 1, \"motivo\": \"El acta no corresponde\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resultado").value("REVOCADA"))
                .andExpect(jsonPath("$.decisionPreviaId").value(1))
                .andExpect(jsonPath("$.actor").value("Representante MSP 1"));
        // Una segunda revocación ya no tiene validación vigente: MSG-34. Fuera de territorio: MSG-47.
        json(msp1, post("/api/msp/huertos/1/revocacion"), "{\"validacionEsperada\": 1, \"motivo\": \"Otra\"}")
                .andExpect(jsonPath("$.codigo").value("MSG-34"));
        json(msp1, post("/api/msp/huertos/2/revocacion"), "{\"validacionEsperada\": 2, \"motivo\": \"Otra\"}")
                .andExpect(jsonPath("$.codigo").value("MSG-47"));

        mvc.perform(get("/api/publico/huertos")).andExpect(jsonPath("$[*].id", not(hasItem(1))));
        mvc.perform(get("/api/publico/huertos/1")).andExpect(status().isNotFound());
        mvc.perform(get("/api/publico/huertos/1/reto")).andExpect(status().isNotFound());
        assertThat(contar("SELECT count(*) FROM publicacion_huerto WHERE huerto_id = 1 "
                + "AND causa_retiro = 'VALIDACION_REVOCADA'")).isEqualTo(1);

        MockHttpSession l1 = iniciarSesion("l1");
        mvc.perform(get("/api/huertos/1").session(l1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("REVOCADO"));
        json(l1, post("/api/huertos/1/publicacion"), "{\"revisionEsperada\": 1}")
                .andExpect(jsonPath("$.codigo").value("MSG-32"));
    }

    @Test
    @DisplayName("Concurrencia §7.1: publicar y revocar a la vez dejan el huerto privado y la revocación registrada")
    void publicarFrenteARevocar() throws Exception {
        MockHttpSession l4 = iniciarSesion("l4");
        MockHttpSession msp2 = iniciarSesion("msp2");
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService hilos = Executors.newFixedThreadPool(2);
        try {
            List<Callable<Integer>> tareas = new ArrayList<>();
            tareas.add(() -> {
                salida.await();
                return json(l4, post("/api/huertos/5/publicacion"), "{\"revisionEsperada\": 1}")
                        .andReturn().getResponse().getStatus();
            });
            tareas.add(() -> {
                salida.await();
                return json(msp2, post("/api/msp/huertos/5/revocacion"),
                        "{\"validacionEsperada\": 3, \"motivo\": \"Revocación concurrente\"}")
                        .andReturn().getResponse().getStatus();
            });
            List<Future<Integer>> resultados = new ArrayList<>();
            for (Callable<Integer> t : tareas) {
                resultados.add(hilos.submit(t));
            }
            salida.countDown();
            int publicar = resultados.get(0).get();
            int revocar = resultados.get(1).get();
            assertThat(revocar).isEqualTo(201);
            assertThat(publicar).isIn(200, 409);
        } finally {
            hilos.shutdownNow();
        }
        assertThat(contar("SELECT count(*) FROM huerto_publico WHERE huerto_id = 5")).isZero();
        assertThat(contar("SELECT count(*) FROM decision_msp WHERE resultado = 'REVOCADA' AND decision_previa_id = 3"))
                .isEqualTo(1);
        assertThat(contar("SELECT count(*) FROM publicacion_huerto WHERE huerto_id = 5 AND retirada_en IS NULL")).isZero();
    }
}
