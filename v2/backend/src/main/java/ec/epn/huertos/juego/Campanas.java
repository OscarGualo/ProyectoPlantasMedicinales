package ec.epn.huertos.juego;

import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.juego.JuegoDtos.CampanaVista;
import ec.epn.huertos.juego.JuegoDtos.MisionVista;
import ec.epn.huertos.juego.JuegoDtos.PreguntaVista;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;

/**
 * Campaña vigente, criterios de las misiones y vistas de campaña y misión compartidas por los servicios de M10. La
 * lección de una misión se identifica por su versión (Figura 25): su contenido lo sirve Aprender (M5).
 */
@Component
@RequiredArgsConstructor
class Campanas {

    /** Las campañas se definen en hora de Ecuador continental (D-06). */
    static final ZoneId ZONA = ZoneId.of("America/Guayaquil");

    private final CampanaRepositorio campanas;
    private final MisionCampanaRepositorio misiones;
    private final JsonMapper json;
    private final Clock reloj;

    /** Campaña que incluye el instante actual; si ninguna, la más reciente (consulta de resultados). */
    @Transactional(readOnly = true)
    Campana vigente() {
        return campanas.vigentesEn(reloj.instant()).stream().findFirst()
                .or(() -> campanas.todas().stream().findFirst())
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_14));
    }

    @Transactional(readOnly = true)
    Campana porId(Long id) {
        return id == null ? vigente() : campanas.findById(id).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_14));
    }

    Criterios criterios(MisionCampana m) {
        return json.readValue(m.getCriterios(), Criterios.class);
    }

    List<MisionCampana> misiones(Campana c) {
        return misiones.findByCampanaIdOrderByIdAsc(c.getId()).stream()
                .sorted(Comparator.comparingInt(m -> criterios(m).orden())).toList();
    }

    CampanaVista vista(Campana c) {
        return new CampanaVista(c.getId(), c.getCodigo(), c.getNombre(), c.getReglaVersion(),
                LocalDate.ofInstant(c.getInicio(), ZONA).toString(),
                LocalDate.ofInstant(c.getFin().minusSeconds(1), ZONA).toString(), c.incluye(reloj.instant()));
    }

    MisionVista vista(MisionCampana m) {
        Criterios cr = criterios(m);
        return new MisionVista(m.getId(), m.getCodigo(), m.getNombre(), cr.orden(), cr.etapa(), cr.proposito(),
                cr.requisitos(), m.getLeccionVersionId(), m.getPuntosHuerto(), m.getPuntosPersonales(),
                cr.talento().nombre(), new PreguntaVista(cr.pregunta().enunciado(), cr.pregunta().opciones()));
    }

    static String regla(Campana c) {
        return c.getCodigo() + " · regla " + c.getReglaVersion();
    }
}
