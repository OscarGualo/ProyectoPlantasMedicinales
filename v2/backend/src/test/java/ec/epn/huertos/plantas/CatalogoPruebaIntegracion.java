package ec.epn.huertos.plantas;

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

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Catálogo versionado, selección del líder, foto propia, Aprender y Fuentes, y ficha de la comunidad (F3; I2-02):
 * HU-006, HU-007, HU-027, HU-028, HU-083 a HU-085.
 */
class CatalogoPruebaIntegracion extends PruebaIntegracion {

    private static final String FICHA_NUEVA = """
            {"codigo": "%s", "nombreComun": "Planta institucional de prueba", "nombreCientifico": "Plantae institutionalis",
             "familia": "Familia de prueba", "altitud": "2 400 a 3 000 m", "ciclo": "LARGO", "clasificacion": "FRIA",
             "descripcion": "Ficha sintética de prueba", "usos": "Uso de prueba sin valor medicinal",
             "referenciaContenido": "Documento de prueba, página 3", "versionReferencia": "PRUEBA-2026-1",
             "fuenteNueva": {"titulo": "Documento institucional de prueba", "institucion": "Institución de prueba",
                             "anio": 2026, "url": "https://ejemplo.ec/documento"}}""";

    private ResultActions json(MockHttpSession s, org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder b,
                               String cuerpo) throws Exception {
        return mvc.perform(b.session(s).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private ResultActions seleccionar(MockHttpSession s, long huerto, String codigo) throws Exception {
        return mvc.perform(multipart("/api/huertos/" + huerto + "/plantas").session(s).with(csrf())
                .param("catalogoCodigo", codigo));
    }

    private ResultActions foto(MockHttpSession s, long planta, MockMultipartFile archivo) throws Exception {
        return mvc.perform(multipart(HttpMethod.PUT, "/api/plantas/" + planta + "/foto").file(archivo)
                .session(s).with(csrf()));
    }

    private int contar(String sql) {
        return jdbc.sql(sql).query(Integer.class).single();
    }

    @Test
    @DisplayName("P-V2-05-00601 La ficha activa se vincula con su versión y su fuente; la foto es opcional")
    void p_v2_05_00601() throws Exception {
        seleccionar(iniciarSesion("l1"), 1, "TEST-CALIENTE")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.institucional").value(true))
                .andExpect(jsonPath("$.fotoUrl").doesNotExist())
                .andExpect(jsonPath("$.procedencia.version").value(1))
                .andExpect(jsonPath("$.procedencia.versionReferencia").value("TEST-1"))
                .andExpect(jsonPath("$.procedencia.fuente.titulo").value("Catálogo de prueba del equipo"));
        assertThat(contar("SELECT count(*) FROM planta WHERE huerto_id = 1 AND ficha_version_id IS NOT NULL "
                + "AND catalogo_codigo = 'TEST-CALIENTE'")).isEqualTo(2);
    }

    @Test
    @DisplayName("P-V2-05-00602 Una ficha inexistente o inactiva se rechaza con MSG-36 sin crear vínculo")
    void p_v2_05_00602() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        int antes = contar("SELECT count(*) FROM planta");
        seleccionar(l1, 1, "NO-EXISTE").andExpect(jsonPath("$.codigo").value("MSG-36"))
                .andExpect(jsonPath("$.mensaje").value("La ficha seleccionada no está disponible. Elige otra ficha activa del catálogo."));
        jdbc.sql("UPDATE catalogo_planta_msp SET activo = FALSE WHERE codigo = 'TEST-NEUTRA'").update();
        seleccionar(l1, 1, "TEST-NEUTRA").andExpect(jsonPath("$.codigo").value("MSG-36"));
        assertThat(contar("SELECT count(*) FROM planta")).isEqualTo(antes);
    }

    @Test
    @DisplayName("P-V2-05-00603 Modificar un dato educativo se rechaza con MSG-28 y la ficha no cambia")
    void p_v2_05_00603() throws Exception {
        mvc.perform(multipart(HttpMethod.PUT, "/api/plantas/1").session(iniciarSesion("l1")).with(csrf())
                        .param("catalogoCodigo", "TEST-FRIA").param("descripcion", "Texto inventado"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("MSG-28"));
        assertThat(jdbc.sql("SELECT descripcion FROM planta WHERE id = 1").query(String.class).single())
                .isEqualTo("Ficha sintética sin uso medicinal");
    }

    @Test
    @DisplayName("P-V2-05-00604 Un registro heredado sin procedencia queda privado y sin cultivos nuevos")
    void p_v2_05_00604() throws Exception {
        jdbc.sql("UPDATE planta SET ficha_version_id = NULL WHERE id = 3").update();
        MockHttpSession l1 = iniciarSesion("l1");
        mvc.perform(get("/api/publico/huertos/1")).andExpect(jsonPath("$.plantas[*].id", not(hasItem(3))));
        mvc.perform(get("/api/huertos/1/plantas").session(l1))
                .andExpect(jsonPath("$[?(@.id == 3)].institucional").value(false));
        json(l1, post("/api/huertos/1/cultivos"), "{\"plantaId\": 3, \"zonaId\": 4}")
                .andExpect(jsonPath("$.codigo").value("MSG-28"));
    }

    @Test
    @DisplayName("P-V2-05-00701 La foto propia cambia solo en H1; la referencia institucional y H2 siguen iguales")
    void p_v2_05_00701() throws Exception {
        Long versionAntes = jdbc.sql("SELECT ficha_version_id FROM planta WHERE id = 1").query(Long.class).single();
        foto(iniciarSesion("l1"), 1, new MockMultipartFile("foto", "f.jpg", "image/jpeg", ImagenesPrueba.f1()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fotoUrl").value(notNullValue()))
                .andExpect(jsonPath("$.procedencia.fichaVersionId").value(versionAntes));
        assertThat(jdbc.sql("SELECT foto_id FROM planta WHERE id = 2").query(Long.class).optional()).isEmpty();
        assertThat(jdbc.sql("SELECT ficha_version_id FROM planta WHERE id = 1").query(Long.class).single())
                .isEqualTo(versionAntes);
    }

    @Test
    @DisplayName("P-V2-07-00702 Foto no admitida: MSG-07 y se conserva la anterior; 5 242 880 bytes sí se admite")
    void p_v2_07_00702() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        foto(l1, 1, new MockMultipartFile("foto", "f.jpg", "image/jpeg", ImagenesPrueba.f1())).andExpect(status().isOk());
        Long anterior = jdbc.sql("SELECT foto_id FROM planta WHERE id = 1").query(Long.class).single();
        byte[] limite = ImagenesPrueba.f4();
        byte[] excedido = Arrays.copyOf(limite, limite.length + 1);
        for (MockMultipartFile archivo : new MockMultipartFile[]{
                new MockMultipartFile("foto", "a.pdf", "application/pdf", "%PDF-1.4 documento".getBytes()),
                new MockMultipartFile("foto", "danada.jpg", "image/jpeg", ImagenesPrueba.f2()),
                new MockMultipartFile("foto", "grande.jpg", "image/jpeg", excedido)}) {
            foto(l1, 1, archivo).andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("MSG-07"));
            assertThat(jdbc.sql("SELECT foto_id FROM planta WHERE id = 1").query(Long.class).single()).isEqualTo(anterior);
        }
        assertThat(limite).hasSize(5_242_880);
        foto(l1, 1, new MockMultipartFile("foto", "limite.jpg", "image/jpeg", limite)).andExpect(status().isOk());
        assertThat(contar("SELECT count(*) FROM planta WHERE id = 1 AND ficha_version_id IS NOT NULL")).isEqualTo(1);
    }

    @Test
    @DisplayName("P-V2-15-00703 La foto de una planta de otro huerto no se cambia: MSG-03")
    void p_v2_15_00703() throws Exception {
        foto(iniciarSesion("l1"), 2, new MockMultipartFile("foto", "f.jpg", "image/jpeg", ImagenesPrueba.f1()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("MSG-03"));
        assertThat(jdbc.sql("SELECT foto_id FROM planta WHERE id = 2").query(Long.class).optional()).isEmpty();
    }

    @Test
    @DisplayName("P-V2-05-02701 El MSP con permiso de catálogo incorpora una ficha con versión y fuente, y se puede seleccionar")
    void p_v2_05_02701() throws Exception {
        MockHttpSession msp2 = iniciarSesion("msp2");
        json(msp2, post("/api/msp/fichas"), FICHA_NUEVA.formatted("PRUEBA-NUEVA"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.activo").value(true))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.referenciaContenido").value("Documento de prueba, página 3"))
                .andExpect(jsonPath("$.fuente.titulo").value("Documento institucional de prueba"));
        mvc.perform(get("/api/publico/catalogo-plantas")).andExpect(jsonPath("$[*].codigo", hasItem("PRUEBA-NUEVA")));
        seleccionar(iniciarSesion("l1"), 1, "PRUEBA-NUEVA").andExpect(status().isCreated())
                .andExpect(jsonPath("$.altitud").value("2 400 a 3 000 m"));

        // Código repetido, contenido medicinal sin referencia y un perfil sin permiso de catálogo.
        json(msp2, post("/api/msp/fichas"), FICHA_NUEVA.formatted("PRUEBA-NUEVA"))
                .andExpect(jsonPath("$.codigo").value("MSG-04")).andExpect(jsonPath("$.campo").value("codigo"));
        json(msp2, post("/api/msp/fichas"), FICHA_NUEVA.formatted("PRUEBA-OTRA")
                        .replace("\"referenciaContenido\": \"Documento de prueba, página 3\",", ""))
                .andExpect(jsonPath("$.campo").value("referenciaContenido"));
        json(iniciarSesion("msp1"), post("/api/msp/fichas"), FICHA_NUEVA.formatted("PRUEBA-OTRA"))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.codigo").value("MSG-47"));
        json(iniciarSesion("l1"), post("/api/msp/fichas"), FICHA_NUEVA.formatted("PRUEBA-OTRA"))
                .andExpect(jsonPath("$.codigo").value("MSG-47"));
    }

    @Test
    @DisplayName("P-V2-05-08401 Una versión nueva se identifica aparte; la planta conserva la que usó hasta actualizarla")
    void p_v2_05_08401() throws Exception {
        Long original = jdbc.sql("SELECT ficha_version_id FROM planta WHERE id = 1").query(Long.class).single();
        String v2 = FICHA_NUEVA.formatted("TEST-FRIA").replace("Planta institucional de prueba", "Planta de prueba v2")
                .replace("PRUEBA-2026-1", "TEST-2");
        json(iniciarSesion("msp2"), put("/api/msp/fichas/TEST-FRIA"), v2)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(2))
                .andExpect(jsonPath("$.versionReferencia").value("TEST-2"));

        assertThat(jdbc.sql("SELECT ficha_version_id FROM planta WHERE id = 1").query(Long.class).single())
                .isEqualTo(original);
        mvc.perform(get("/api/publico/huertos/1"))
                .andExpect(jsonPath("$.plantas[?(@.id == 1)].nombreComun").value("Planta de prueba"))
                .andExpect(jsonPath("$.plantas[?(@.id == 1)].procedencia.version").value(1))
                .andExpect(jsonPath("$.plantas[?(@.id == 1)].procedencia.versionVigente").value(2));
        mvc.perform(multipart(HttpMethod.PUT, "/api/plantas/1").session(iniciarSesion("l1")).with(csrf())
                        .param("catalogoCodigo", "TEST-FRIA"))
                .andExpect(jsonPath("$.nombreComun").value("Planta de prueba v2"))
                .andExpect(jsonPath("$.procedencia.version").value(2));
        // La planta de H2 sigue en la versión 1.
        assertThat(jdbc.sql("SELECT ficha_version_id FROM planta WHERE id = 2").query(Long.class).single())
                .isEqualTo(original);
        json(iniciarSesion("msp2"), put("/api/msp/fichas/NO-EXISTE"), v2).andExpect(jsonPath("$.codigo").value("MSG-36"));
    }

    @Test
    @DisplayName("P-V2-05-08501 Desactivar impide vincular la ficha y conserva las plantas y cultivos que ya la usan")
    void p_v2_05_08501() throws Exception {
        MockHttpSession msp2 = iniciarSesion("msp2");
        mvc.perform(post("/api/msp/fichas/TEST-FRIA/desactivacion").session(msp2).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false))
                .andExpect(jsonPath("$.plantasVinculadas").value(2));
        mvc.perform(post("/api/msp/fichas/TEST-FRIA/desactivacion").session(msp2).with(csrf()))
                .andExpect(jsonPath("$.codigo").value("MSG-36"));

        seleccionar(iniciarSesion("l1"), 1, "TEST-FRIA").andExpect(jsonPath("$.codigo").value("MSG-36"));
        mvc.perform(get("/api/publico/catalogo-plantas")).andExpect(jsonPath("$[*].codigo", not(hasItem("TEST-FRIA"))));
        mvc.perform(get("/api/publico/huertos/1"))
                .andExpect(jsonPath("$.plantas[*].id", hasItem(1)))
                .andExpect(jsonPath("$.cultivos[*].id", hasItem(1)));
        mvc.perform(get("/api/msp/fichas").session(msp2))
                .andExpect(jsonPath("$[?(@.codigo == 'TEST-FRIA')].activo").value(false));
    }

    @Test
    @DisplayName("P-V2-20-02801 Aprender: lecciones públicas con pasos, condición y fuente, sin iniciar sesión")
    void p_v2_20_02801() throws Exception {
        mvc.perform(get("/api/publico/lecciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].contenido", everyItem(containsString("Condición:"))))
                .andExpect(jsonPath("$[*].contenido", everyItem(containsString("Pasos:"))))
                .andExpect(jsonPath("$[?(@.codigo == 'PREPARACION_SUELO')].titulo").value("Preparar el suelo en luna oscura"))
                .andExpect(jsonPath("$[0].fuentes[0].institucion", containsString("Ministerio de Salud Pública")))
                .andExpect(jsonPath("$[0].fuentes[0].url").value("/fuentes/msp-lineamientos-2017.pdf"))
                .andExpect(jsonPath("$[0].fuentes[0].localizador", containsString("Páginas impresas")));
        // Una edición sin fuente no se publica.
        jdbc.sql("""
                DELETE FROM leccion_version_fuente WHERE leccion_version_id =
                  (SELECT v.id FROM leccion_version v JOIN leccion l ON l.id = v.leccion_id WHERE l.codigo = 'COSECHA_SEGUN_PARTE')""")
                .update();
        mvc.perform(get("/api/publico/lecciones")).andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    @DisplayName("P-V2-20-02802 Fuentes: fichas, lecciones, reglas y cartografía con su origen y acceso")
    void p_v2_20_02802() throws Exception {
        String r = mvc.perform(get("/api/publico/fuentes")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        java.util.List<String> usos = JsonPath.read(r, "$[*].usos[*]");
        assertThat(usos).anyMatch(u -> u.startsWith("Ficha del catálogo: Manzanilla"))
                .anyMatch(u -> u.startsWith("Lección: Preparar el suelo en luna oscura"))
                .anyMatch(u -> u.startsWith("Reglas lunares"))
                .anyMatch(u -> u.equals("Cartografía del mapa de huertos"));
        java.util.List<String> urls = JsonPath.read(r, "$[*].url");
        assertThat(urls).contains("/fuentes/msp-lineamientos-2017.pdf", "https://www.openstreetmap.org/copyright");
    }

    @Test
    @DisplayName("P-V2-01-08301 El líder actualiza su comunidad; la consulta pública omite el contacto")
    void p_v2_01_08301() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        json(l1, put("/api/comunidades/1"), """
                {"nombre": "Comunidad renombrada", "descripcion": "Nueva descripción",
                 "contactoResponsable": "nuevo-contacto@ejemplo.ec"}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contactoResponsable").value("nuevo-contacto@ejemplo.ec"));
        mvc.perform(get("/api/comunidades/1").session(l1))
                .andExpect(jsonPath("$.nombre").value("Comunidad renombrada"))
                .andExpect(jsonPath("$.descripcion").value("Nueva descripción"));
        mvc.perform(get("/api/publico/huertos/1"))
                .andExpect(jsonPath("$.comunidad").value("Comunidad renombrada"))
                .andExpect(content().string(not(containsString("nuevo-contacto"))));
        json(l1, put("/api/comunidades/1"), "{\"nombre\": \"  \"}").andExpect(jsonPath("$.codigo").value("MSG-04"));
        json(l1, put("/api/comunidades/2"), "{\"nombre\": \"Ajena\"}").andExpect(jsonPath("$.codigo").value("MSG-47"));
    }
}
