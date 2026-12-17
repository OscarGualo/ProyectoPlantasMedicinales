package ec.epn.huertos.agenda;

import com.jayway.jsonpath.JsonPath;
import ec.epn.huertos.PruebaIntegracion;
import ec.epn.huertos.fotos.ImagenesPrueba;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Clips opcionales (HU-057), agenda de labores (HU-059) y avisos (HU-058) de F5. El reloj fijo es el 31/10/2026. */
class AgendaClipPruebaIntegracion extends PruebaIntegracion {

    // ------------------------------------------------------------ MP4 sintético: estructura mínima que se valida

    private static byte[] caja(String tipo, byte[]... hijos) {
        ByteArrayOutputStream cuerpo = new ByteArrayOutputStream();
        for (byte[] h : hijos) {
            cuerpo.writeBytes(h);
        }
        byte[] c = cuerpo.toByteArray();
        return ByteBuffer.allocate(8 + c.length).putInt(8 + c.length)
                .put(tipo.getBytes(StandardCharsets.ISO_8859_1)).put(c).array();
    }

    private static byte[] bytes(int... valores) {
        ByteBuffer b = ByteBuffer.allocate(valores.length * 4);
        for (int v : valores) {
            b.putInt(v);
        }
        return b.array();
    }

    /** MP4 con una pista de video de formato {@code formato} y la duración indicada en milisegundos. */
    static byte[] mp4(String formato, int duracionMs, int relleno) {
        byte[] ftyp = caja("ftyp", "isom".getBytes(StandardCharsets.ISO_8859_1), bytes(512),
                "isomavc1".getBytes(StandardCharsets.ISO_8859_1));
        byte[] mvhd = caja("mvhd", bytes(0, 0, 0, 1000, duracionMs), new byte[80]);
        byte[] hdlr = caja("hdlr", bytes(0, 0), "vide".getBytes(StandardCharsets.ISO_8859_1), new byte[13]);
        byte[] entrada = caja(formato, new byte[78]);
        byte[] stsd = caja("stsd", bytes(0, 1), entrada);
        byte[] trak = caja("trak", caja("mdia", hdlr, caja("minf", caja("stbl", stsd))));
        return concatenar(ftyp, caja("moov", mvhd, trak), caja("mdat", new byte[relleno]));
    }

    private static byte[] concatenar(byte[]... partes) {
        ByteArrayOutputStream s = new ByteArrayOutputStream();
        for (byte[] p : partes) {
            s.writeBytes(p);
        }
        return s.toByteArray();
    }

    private long actividad(MockHttpSession l1) throws Exception {
        String r = mvc.perform(multipart("/api/huertos/1/actividades")
                        .file(new MockMultipartFile("foto", "f.jpg", "image/jpeg", ImagenesPrueba.f1()))
                        .param("etapa", "CUIDADO").param("cultivoId", "1").param("fechaHecho", "2026-10-18T08:00")
                        .param("datos", "{\"tipo\": \"DESHIERBE\"}").param("claveEnvio", UUID.randomUUID().toString())
                        .session(l1).with(csrf()))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(r, "$.id")).longValue();
    }

    private ResultActions clip(MockHttpSession s, long actividad, byte[] datos) throws Exception {
        return mvc.perform(multipart("/api/actividades/" + actividad + "/clip")
                .file(new MockMultipartFile("clip", "c.mp4", "video/mp4", datos)).session(s).with(csrf()));
    }

    @Test
    @DisplayName("P-V2-08-05701 Solo se conserva el clip admitido; se reproduce por partes y con la visibilidad de su hecho")
    void p_v2_08_05701() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        long id = actividad(l1);
        String limite = "Completa el campo obligatorio: Clip MP4 con video H.264 de hasta 30 segundos y 5 MiB.";
        clip(l1, id, mp4("avc1", 31_000, 100)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campo").value("clip")).andExpect(jsonPath("$.mensaje").value(limite));
        clip(l1, id, mp4("hev1", 10_000, 100)).andExpect(jsonPath("$.mensaje").value(limite));
        clip(l1, id, "no es un video".getBytes()).andExpect(jsonPath("$.mensaje").value(limite));
        clip(l1, id, mp4("avc1", 10_000, 5_242_880)).andExpect(jsonPath("$.mensaje").value(limite));
        assertThat(jdbc.sql("SELECT count(*) FROM clip").query(Integer.class).single()).isZero();

        String r = clip(l1, id, mp4("avc1", 10_000, 1000)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.duracionMs").value(10_000)).andReturn().getResponse().getContentAsString();
        long clipId = ((Number) JsonPath.read(r, "$.id")).longValue();
        clip(l1, id, mp4("avc1", 5_000, 100)).andExpect(jsonPath("$.campo").value("clip"));
        mvc.perform(get("/api/actividades/" + id).session(l1)).andExpect(jsonPath("$.clipUrl").value("/api/clips/" + clipId));

        mvc.perform(get("/api/clips/" + clipId).session(l1)).andExpect(status().isOk())
                .andExpect(content().contentType("video/mp4")).andExpect(header().string("Accept-Ranges", "bytes"));
        mvc.perform(get("/api/clips/" + clipId).session(l1).header("Range", "bytes=0-9"))
                .andExpect(status().isPartialContent())
                .andExpect(header().string("Content-Range", org.hamcrest.Matchers.startsWith("bytes 0-9/")));
        // Sin sesión es privado hasta que la foto de esa versión se autoriza para la galería.
        mvc.perform(get("/api/clips/" + clipId)).andExpect(status().isNotFound());
        jdbc.sql("UPDATE usuario SET activo = false WHERE usuario = 'l1'").update();
        mvc.perform(get("/api/clips/" + clipId).session(l1)).andExpect(status().isNotFound());
        mvc.perform(get("/api/sesion").session(l1)).andExpect(jsonPath("$.autenticado").value(false));
        jdbc.sql("UPDATE usuario SET activo = true WHERE usuario = 'l1'").update();
        long foto = jdbc.sql("SELECT v.foto_id FROM actividad_version v WHERE v.actividad_id = :a").param("a", id)
                .query(Long.class).single();
        mvc.perform(put("/api/fotos/" + foto + "/publicacion").session(l1).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"publicar\": true}")).andExpect(status().isOk());
        mvc.perform(get("/api/clips/" + clipId)).andExpect(status().isOk());
        // Otro líder no adjunta clips a hechos ajenos.
        clip(iniciarSesion("l2"), id, mp4("avc1", 10_000, 100)).andExpect(jsonPath("$.codigo").value("MSG-03"));
    }

    @Test
    @DisplayName("P-V2-08-05901 La labor planificada aparece en la agenda sin evidencia ni efecto de un hecho")
    void p_v2_08_05901() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        mvc.perform(post("/api/huertos/1/agenda").session(l1).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"labor\": \"Cosecha de hojas de la planta de prueba\", \"fechaPrevista\": \"2026-11-05\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PLANIFICADA"))
                .andExpect(jsonPath("$.fechaAviso").value("2026-11-04"));
        mvc.perform(get("/api/huertos/1/agenda").session(l1)).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(post("/api/huertos/1/agenda").session(l1).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"labor\": \"Riego\", \"fechaPrevista\": \"2026-10-31\"}"))
                .andExpect(jsonPath("$.codigo").value("MSG-04")).andExpect(jsonPath("$.campo").value("fechaPrevista"));
        mvc.perform(post("/api/huertos/2/agenda").session(l1).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"labor\": \"Riego\", \"fechaPrevista\": \"2026-11-05\"}"))
                .andExpect(jsonPath("$.codigo").value("MSG-03"));
        assertThat(jdbc.sql("SELECT count(*) FROM actividad").query(Integer.class).single()).isZero();
        mvc.perform(get("/api/huertos/1/calendario-hechos?desde=2026-11-01&hasta=2026-11-30").session(l1))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("P-V2-08-05801 El aviso aparece desde el día anterior, solo para quien lidera el huerto")
    void p_v2_08_05801() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        String r = mvc.perform(post("/api/huertos/1/agenda").session(l1).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"labor\": \"Riego con regadera\", \"fechaPrevista\": \"2026-11-05\"}"))
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(r, "$.id")).longValue();
        mvc.perform(post("/api/huertos/1/agenda").session(l1).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"labor\": \"Deshierbe de Z2\", \"fechaPrevista\": \"2026-11-01\"}"));

        mvc.perform(get("/api/avisos").session(l1))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].labor").value("Deshierbe de Z2"))
                .andExpect(jsonPath("$[0].cuando").value("MANANA"))
                .andExpect(jsonPath("$[0].huerto").value("Huerto de prueba H1"));
        mvc.perform(get("/api/avisos").session(iniciarSesion("l2"))).andExpect(jsonPath("$", hasSize(0)));

        // Tras reprogramar se usan los valores nuevos.
        mvc.perform(put("/api/agenda/" + id).session(l1).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"labor\": \"Riego con regadera\", \"fechaPrevista\": \"2026-11-01\"}"))
                .andExpect(jsonPath("$.fechaAviso").value("2026-10-31"));
        mvc.perform(get("/api/avisos").session(l1)).andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].labor", hasItem("Riego con regadera")));
        mvc.perform(put("/api/agenda/" + id).session(iniciarSesion("l2")).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"labor\": \"x\", \"fechaPrevista\": \"2026-11-02\"}"))
                .andExpect(jsonPath("$.codigo").value("MSG-03"));
        assertThat(jdbc.sql("SELECT count(*) FROM actividad").query(Integer.class).single()).isZero();
        mvc.perform(get("/api/avisos").session(l1)).andExpect(jsonPath("$[*].labor", not(hasItem("x"))));
    }
}
