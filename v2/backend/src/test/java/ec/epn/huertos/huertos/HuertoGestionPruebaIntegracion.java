package ec.epn.huertos.huertos;

import com.jayway.jsonpath.JsonPath;
import ec.epn.huertos.PruebaIntegracion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Regresión de V1 sobre la ficha versionada (Anexo C §2.2): HU-003 (ubicación), HU-004 (características) y HU-005
 * (publicación). Las expectativas se conservan; cada cambio crea una revisión nueva y publicar exige la validación
 * vigente del MSP.
 */
class HuertoGestionPruebaIntegracion extends PruebaIntegracion {

    private static final String FICHA = """
            {"revisionEsperada": %d, "nombre": %s, "descripcion": "Huerto de prueba", "provincia": "%s",
             "parroquia": "Parroquia de prueba", "direccion": "Dirección de prueba", "latitud": %s, "longitud": %s,
             "superficieM2": %s, "tipoHuerto": "TIERRA", "plantilla": "en tierra: camellones",
             "tipoCerca": "CERCA_VIVA", "tipoSuelo": "margoso", "fuenteAgua": "canal", "tecnicaRiego": "regadera",
             "tipoAbono": "compost"}""";

    private int revision(MockHttpSession s, long huerto) throws Exception {
        String r = mvc.perform(get("/api/huertos/" + huerto).session(s)).andReturn().getResponse()
                .getContentAsString();
        return JsonPath.read(r, "$.revision");
    }

    private ResultActions guardar(MockHttpSession s, String nombreJson, String provincia, String lat, String lon,
                                  String superficie) throws Exception {
        return mvc.perform(put("/api/huertos/1/ficha").session(s).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(FICHA.formatted(revision(s, 1), nombreJson, provincia, lat, lon, superficie)));
    }

    private ResultActions guardarUbicacion(MockHttpSession s, String lat, String lon) throws Exception {
        return guardar(s, "\"Huerto de prueba H1\"", "Pichincha", lat, lon, "25");
    }

    private ResultActions guardarCaracteristicas(MockHttpSession s, String nombreJson, String superficie)
            throws Exception {
        return guardar(s, nombreJson, "Pichincha", "-0.2", "-78.5", superficie);
    }

    @Test
    @DisplayName("P-006 / P-V2-03-00301 Actualización de la ubicación del huerto en una revisión nueva")
    void p006() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        guardarUbicacion(l1, "-0.25", "-78.55")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revision").value(2))
                .andExpect(jsonPath("$.estado").value("BORRADOR"));

        mvc.perform(delete("/api/sesion").session(l1).with(csrf()));
        l1 = iniciarSesion("l1");
        mvc.perform(get("/api/huertos/1").session(l1))
                .andExpect(jsonPath("$.revision").value(2))
                .andExpect(jsonPath("$.provincia").value("Pichincha"))
                .andExpect(jsonPath("$.parroquia").value("Parroquia de prueba"))
                .andExpect(jsonPath("$.direccion").value("Dirección de prueba"))
                .andExpect(jsonPath("$.latitud").value(-0.25))
                .andExpect(jsonPath("$.longitud").value(-78.55));

        // Valores límite.
        guardarUbicacion(l1, "90", "-180").andExpect(status().isOk());
        mvc.perform(get("/api/huertos/1").session(l1))
                .andExpect(jsonPath("$.latitud").value(90))
                .andExpect(jsonPath("$.longitud").value(-180));
    }

    @Test
    @DisplayName("P-007 / P-V2-03-00302 Coordenadas fuera de rango")
    void p007() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        String msg06 = "Las coordenadas no son válidas: la latitud debe estar entre -90 y 90 y la longitud entre -180 y 180.";

        guardarUbicacion(l1, "91", "-78.5")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("MSG-06"))
                .andExpect(jsonPath("$.mensaje").value(msg06));
        guardarUbicacion(l1, "-0.2", "181")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("MSG-06"));
        // Una sola coordenada tampoco es una ubicación válida.
        guardarUbicacion(l1, "-0.2", "null")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("MSG-06"));

        mvc.perform(get("/api/huertos/1").session(l1))
                .andExpect(jsonPath("$.revision").value(1))
                .andExpect(jsonPath("$.latitud").value(-0.2))
                .andExpect(jsonPath("$.longitud").value(-78.5))
                .andExpect(jsonPath("$.estado").value("PUBLICADO"));
    }

    @Test
    @DisplayName("P-008 / P-V2-03-00401 Actualización de las características del huerto")
    void p008() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        guardarCaracteristicas(l1, "\"Huerto Demostrativo A\"", "25").andExpect(status().isOk());

        mvc.perform(delete("/api/sesion").session(l1).with(csrf()));
        l1 = iniciarSesion("l1");
        mvc.perform(get("/api/huertos/1").session(l1))
                .andExpect(jsonPath("$.nombre").value("Huerto Demostrativo A"))
                .andExpect(jsonPath("$.descripcion").value("Huerto de prueba"))
                .andExpect(jsonPath("$.tipoHuerto").value("TIERRA"))
                .andExpect(jsonPath("$.plantilla").value("en tierra: camellones"))
                .andExpect(jsonPath("$.tipoCerca").value("CERCA_VIVA"))
                .andExpect(jsonPath("$.superficieM2").value(25))
                .andExpect(jsonPath("$.tipoSuelo").value("margoso"))
                .andExpect(jsonPath("$.fuenteAgua").value("canal"))
                .andExpect(jsonPath("$.tecnicaRiego").value("regadera"))
                .andExpect(jsonPath("$.tipoAbono").value("compost"));
        // La copia que leen otros módulos sigue a la revisión vigente.
        org.assertj.core.api.Assertions.assertThat(nombreHuerto(1)).isEqualTo("Huerto Demostrativo A");

        // Superficie 0 es válida.
        guardarCaracteristicas(l1, "\"Huerto Demostrativo A\"", "0").andExpect(status().isOk());
        mvc.perform(get("/api/huertos/1").session(l1)).andExpect(jsonPath("$.superficieM2").value(0));
    }

    @Test
    @DisplayName("P-009 / P-V2-12-00402 Huerto sin nombre")
    void p009() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        guardarCaracteristicas(l1, "\"\"", "25")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("MSG-04"))
                .andExpect(jsonPath("$.mensaje").value("Completa el campo obligatorio: Nombre."));

        mvc.perform(get("/api/huertos/1").session(l1))
                .andExpect(jsonPath("$.nombre").value("Huerto de prueba H1"))
                .andExpect(jsonPath("$.revision").value(1));
    }

    @Test
    @DisplayName("P-010 / P-V2-12-00402 Superficie negativa")
    void p010() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");

        guardarCaracteristicas(l1, "\"Huerto de prueba H1\"", "-1")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("MSG-05"))
                .andExpect(jsonPath("$.mensaje").value("La superficie debe ser un número mayor o igual a 0."));

        mvc.perform(get("/api/huertos/1").session(l1))
                .andExpect(jsonPath("$.superficieM2").value(25))
                .andExpect(jsonPath("$.revision").value(1));
    }

    @Test
    @DisplayName("Una revisión esperada distinta de la vigente se rechaza con MSG-34 y no cambia la ficha")
    void revisionSuperada() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        mvc.perform(put("/api/huertos/1/ficha").session(l1).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FICHA.formatted(7, "\"Otro\"", "Pichincha", "-0.2", "-78.5", "25")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MSG-34"));
        mvc.perform(get("/api/huertos/1").session(l1)).andExpect(jsonPath("$.nombre").value("Huerto de prueba H1"));
    }

    @Test
    @DisplayName("Guardar sin cambios no crea revisión ni retira la publicación")
    void sinCambios() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        guardar(l1, "\"Huerto de prueba H1\"", "Pichincha", "-0.2", "-78.5", "25.00").andExpect(status().isOk());
        // La revisión 1 sembrada tiene otros datos de detalle: la primera vez sí cambia; la segunda, no.
        int despues = revision(l1, 1);
        guardar(l1, "\"Huerto de prueba H1\"", "Pichincha", "-0.2", "-78.5", "25")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revision").value(despues))
                .andExpect(jsonPath("$.publicacionRetirada").value(false));
    }

    @Test
    @DisplayName("La zona horaria se asigna según la provincia: Galápagos usa Pacific/Galapagos (AD-10)")
    void zonaHorariaPorProvincia() throws Exception {
        MockHttpSession l1 = iniciarSesion("l1");
        guardar(l1, "\"Huerto de prueba H1\"", "Galápagos", "-0.74", "-90.31", "25")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.zonaHoraria").value("Pacific/Galapagos"));
        guardarUbicacion(l1, "-0.2", "-78.5")
                .andExpect(jsonPath("$.zonaHoraria").value("America/Guayaquil"));
    }

    @Test
    @DisplayName("P-011 / P-V2-02-00501 Publicación de un huerto validado con ubicación")
    void p011() throws Exception {
        MockHttpSession l4 = iniciarSesion("l4");
        mvc.perform(post("/api/huertos/5/publicacion").session(l4).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"revisionEsperada\": 1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicado").value(true))
                .andExpect(jsonPath("$.estado").value("PUBLICADO"));

        mvc.perform(delete("/api/sesion").session(l4).with(csrf()));
        mvc.perform(get("/api/publico/huertos"))
                .andExpect(jsonPath("$[?(@.id == 5)].latitud").value(-2.9))
                .andExpect(jsonPath("$[?(@.id == 5)].longitud").value(-79.0));
        mvc.perform(get("/api/publico/huertos/5")).andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoHuerto").value("Vertical"));
    }

    @Test
    @DisplayName("P-011 variante / P-V2-02-00503 Publicación sin validación vigente: MSG-32 y sigue privado")
    void p011SinValidacion() throws Exception {
        MockHttpSession l5 = iniciarSesion("l5");
        mvc.perform(post("/api/huertos/3/publicacion").session(l5).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"revisionEsperada\": 1}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("MSG-32"))
                .andExpect(jsonPath("$.mensaje").value("El MSP debe validar la versión actual del huerto antes de publicarla."));

        mvc.perform(get("/api/publico/huertos")).andExpect(jsonPath("$[*].id", not(hasItem(3))));
        mvc.perform(get("/api/publico/huertos/3")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("P-012 / P-V2-03-00502 Publicación de un huerto sin ubicación")
    void p012() throws Exception {
        MockHttpSession l3 = iniciarSesion("l3");
        mvc.perform(post("/api/huertos/4/publicacion").session(l3).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"revisionEsperada\": 1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("MSG-21"))
                .andExpect(jsonPath("$.mensaje")
                        .value("El huerto no tiene ubicación registrada y no puede publicarse en el mapa."));

        mvc.perform(delete("/api/sesion").session(l3).with(csrf()));
        mvc.perform(get("/api/publico/huertos"))
                .andExpect(jsonPath("$[*].id", not(hasItem(4))));
    }
}
