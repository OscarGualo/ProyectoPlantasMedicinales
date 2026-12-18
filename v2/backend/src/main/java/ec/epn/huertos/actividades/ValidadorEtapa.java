package ec.epn.huertos.actividades;

import ec.epn.huertos.comun.ErrorNegocio;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Datos propios de cada etapa ({@code DatosEtapa}, guardados en {@code datos_etapa}; ERS §4.2 y diseño detallado,
 * Figura 18). Normaliza el JSON recibido, conserva solo los campos de la etapa en un orden fijo y exige los
 * obligatorios con MSG-04 sobre {@code datos.<campo>}.
 */
@Component
@RequiredArgsConstructor
class ValidadorEtapa {

    private static final String PREFIJO_DATOS = "datos.";
    private static final String CAMPO_TECNICA = "tecnica";
    private static final String CAMPO_LUGAR = "lugar";

    static final Set<String> PARTES = Set.of("HOJAS", "FLORES", "FRUTOS", "SEMILLAS", "RAICES");
    private static final Set<String> REMOCIONES = Set.of("MANUAL", "YUNTA", "TRACTOR");
    private static final Set<String> DISPOSICIONES = Set.of("SURCOS", "TERRAZAS", "CAMELLONES");
    private static final Set<String> CUIDADOS = Set.of("RIEGO", "DESHIERBE", "REPLANTE", "APORQUE");
    private static final Set<String> MEDIOS_RIEGO = Set.of("MANGUERA", "REGADERA");
    private static final Set<String> UNIDADES = Set.of("g", "kg");

    private final JsonMapper json;

    /** Datos validados: el mapa canónico, su JSON, la técnica (solo siembra) y la parte (solo cosecha). */
    record Datos(Map<String, Object> mapa, String json, Tecnica tecnica, String parteCosechada) {
    }

    Datos validar(Etapa etapa, String datosJson, String parteCosechada) {
        Map<String, Object> entrada = leer(datosJson);
        Map<String, Object> d = new LinkedHashMap<>();
        Tecnica tecnica = null;
        String parte = null;
        switch (etapa) {
            case PREPARACION -> {
                d.put("manejoMaleza", texto(entrada, "manejoMaleza", "Manejo de la maleza", true));
                d.put("remocion", opcion(entrada, "remocion", "Remoción del suelo", REMOCIONES, true));
                d.put("abono", texto(entrada, "abono", "Abono", false));
                d.put("disposicion", opcion(entrada, "disposicion", "Disposición del terreno", DISPOSICIONES, false));
            }
            case SIEMBRA -> {
                tecnica = Tecnica.desde(cadena(entrada.get(CAMPO_TECNICA)));
                d.put(CAMPO_TECNICA, tecnica.name());
                d.put("ritual", texto(entrada, "ritual", "Ritual de producción", false));
                d.put("horaRitual", hora(entrada, "horaRitual", "Hora del ritual"));
                d.put("origenMaterial", texto(entrada, "origenMaterial", "Origen del material de propagación", false));
                d.put("senaleticaColocada", logico(entrada, "senaleticaColocada").orElse(null));
            }
            case CUIDADO -> {
                String tipo = opcion(entrada, "tipo", "Tipo de cuidado", CUIDADOS, true);
                d.put("tipo", tipo);
                if ("RIEGO".equals(tipo)) {
                    d.put("fuenteAgua", texto(entrada, "fuenteAgua", "Fuente de agua del riego", true));
                    d.put("medio", opcion(entrada, "medio", "Medio de riego (manguera o regadera)", MEDIOS_RIEGO, true));
                }
                d.put(CAMPO_TECNICA, texto(entrada, CAMPO_TECNICA, "Técnica del cuidado", false));
            }
            case BANO_PREVIO -> d.put("preparado", texto(entrada, "preparado", "Preparado del baño", false));
            case COSECHA -> {
                parte = parteCosechada == null ? null : parteCosechada.trim().toUpperCase(Locale.ROOT)
                        .replace("Í", "I");
                if (parte == null || parte.isBlank() || !PARTES.contains(parte)) {
                    throw ErrorNegocio.campoObligatorio("Parte cosechada", "parteCosechada");
                }
                d.put("ritualGratitud", texto(entrada, "ritualGratitud", "Ritual de gratitud", false));
                d.put("sinHumedad", logico(entrada, "sinHumedad").orElse(null));
            }
            case LIMPIEZA -> {
                d.put("procedimiento", texto(entrada, "procedimiento", "Procedimiento de limpieza", true));
                d.put(CAMPO_LUGAR, texto(entrada, CAMPO_LUGAR, "Lugar de la limpieza", false));
            }
            case SECADO -> {
                LocalDate inicio = fecha(entrada, "inicio", "Inicio del secado", true);
                LocalDate fin = fecha(entrada, "fin", "Fin del secado", false);
                if (fin != null && fin.isBefore(inicio)) {
                    throw ErrorNegocio.campoObligatorio("Fin del secado posterior al inicio", "datos.fin");
                }
                d.put("inicio", inicio.toString());
                d.put("fin", fin == null ? null : fin.toString());
                d.put(CAMPO_LUGAR, texto(entrada, CAMPO_LUGAR, "Lugar del secado", false));
                d.put("sombra", logico(entrada, "sombra").orElse(null));
                d.put("techo", logico(entrada, "techo").orElse(null));
                d.put("ventilacion", texto(entrada, "ventilacion", "Ventilación", false));
            }
            case EMPAQUETADO -> {
                BigDecimal peso = numero(entrada, "peso", "Peso empaquetado mayor que 0");
                d.put("peso", peso);
                d.put("unidad", opcion(entrada, "unidad", "Unidad del peso (g o kg)", UNIDADES, true));
                d.put("referenciaLote", texto(entrada, "referenciaLote", "Referencia del lote", false));
                d.put("ubicacion", texto(entrada, "ubicacion", "Ubicación", false));
                LocalDate caducidad = fecha(entrada, "caducidad", "Fecha de caducidad", false);
                d.put("caducidad", caducidad == null ? null : caducidad.toString());
            }
        }
        d.values().removeIf(v -> v == null);
        return new Datos(d, json.writeValueAsString(d), tecnica, parte);
    }

    Map<String, Object> leer(String datosJson) {
        if (datosJson == null || datosJson.isBlank()) {
            return Map.of();
        }
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> m = json.readValue(datosJson, Map.class);
            return m == null ? Map.of() : m;
        } catch (JacksonException | ClassCastException e) {
            throw ErrorNegocio.campoObligatorio("Datos de la etapa", "datos");
        }
    }

    private static String cadena(Object v) {
        return v == null ? null : String.valueOf(v);
    }

    private static String texto(Map<String, Object> m, String clave, String etiqueta, boolean obligatorio) {
        String v = cadena(m.get(clave));
        v = v == null || v.isBlank() ? null : v.trim();
        if (v == null && obligatorio) {
            throw ErrorNegocio.campoObligatorio(etiqueta, PREFIJO_DATOS + clave);
        }
        if (v != null && v.length() > 500) {
            throw ErrorNegocio.campoObligatorio(etiqueta + " (hasta 500 caracteres)", PREFIJO_DATOS + clave);
        }
        return v;
    }

    private static String opcion(Map<String, Object> m, String clave, String etiqueta, Set<String> valores,
                                 boolean obligatorio) {
        String v = texto(m, clave, etiqueta, obligatorio);
        if (v == null) {
            return null;
        }
        String normal = valores.contains(v) ? v : v.toUpperCase(Locale.ROOT);
        if (!valores.contains(normal)) {
            throw ErrorNegocio.campoObligatorio(etiqueta, PREFIJO_DATOS + clave);
        }
        return normal;
    }

    /** Dato lógico opcional: vacío si no se informó (se guarda como ausente, no como falso). */
    private static Optional<Boolean> logico(Map<String, Object> m, String clave) {
        Object v = m.get(clave);
        if (v == null) {
            return Optional.empty();
        }
        return Optional.of(v instanceof Boolean b ? b : Boolean.parseBoolean(String.valueOf(v)));
    }

    private static String hora(Map<String, Object> m, String clave, String etiqueta) {
        String v = texto(m, clave, etiqueta, false);
        if (v == null) {
            return null;
        }
        try {
            return java.time.LocalTime.parse(v).toString();
        } catch (DateTimeParseException e) {
            throw ErrorNegocio.campoObligatorio(etiqueta, PREFIJO_DATOS + clave);
        }
    }

    private static LocalDate fecha(Map<String, Object> m, String clave, String etiqueta, boolean obligatorio) {
        String v = texto(m, clave, etiqueta, obligatorio);
        if (v == null) {
            return null;
        }
        try {
            return LocalDate.parse(v);
        } catch (DateTimeParseException e) {
            throw ErrorNegocio.campoObligatorio(etiqueta, PREFIJO_DATOS + clave);
        }
    }

    private static BigDecimal numero(Map<String, Object> m, String clave, String etiqueta) {
        String v = texto(m, clave, etiqueta, true);
        try {
            BigDecimal n = new BigDecimal(v);
            if (n.signum() <= 0) {
                throw ErrorNegocio.campoObligatorio(etiqueta, PREFIJO_DATOS + clave);
            }
            return n;
        } catch (NumberFormatException e) {
            throw ErrorNegocio.campoObligatorio(etiqueta, PREFIJO_DATOS + clave);
        }
    }
}
