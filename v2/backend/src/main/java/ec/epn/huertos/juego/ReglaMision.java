package ec.epn.huertos.juego;

import ec.epn.huertos.actividades.HechoRespaldo;
import ec.epn.huertos.actividades.HechoRespaldo.Antecedente;
import ec.epn.huertos.actividades.HechoRespaldo.Control;
import ec.epn.huertos.actividades.HechoRespaldo.HechoRelacionado;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

/** Evalúa los hechos determinantes de un hito. Los registros incompletos permanecen en la bitácora. */
final class ReglaMision {

    private static final String VALOR_LUNA_CONDICION = "LUNA_CONDICION";
    private static final String VALOR_COSECHA = "COSECHA";
    private static final String VALOR_SECADO = "SECADO";

    static final String COSECHA_DE_ORIGEN = "COSECHA_DE_ORIGEN";
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy",
            Locale.forLanguageTag("es-EC"));
    private static final Map<String, List<String>> OBLIGATORIOS = Map.of(
            "PREPARACION", List.of(VALOR_LUNA_CONDICION, "DATOS_MALEZA", "DATOS_REMOCION"),
            "SIEMBRA", List.of(VALOR_LUNA_CONDICION, "FECHA_ESPERA_PREPARACION", "DATOS_RITUAL", "DATOS_SENALETICA"),
            "CUIDADO", List.of("DATOS_TIPO"),
            "BANO_PREVIO", List.of("DATOS_BANO"),
            VALOR_COSECHA, List.of(VALOR_LUNA_CONDICION, "DATOS_SIN_HUMEDAD", "DATOS_PARTES"),
            "LIMPIEZA", List.of("DATOS_PROCEDIMIENTO"),
            VALOR_SECADO, List.of("DATOS_CONDICIONES"),
            "EMPAQUETADO", List.of("DATOS_LOTE"));

    private ReglaMision() {
    }

    record Referencia(Long actividadVersionId, Long fotoId, Long clipId, Long resultadoItemId, String finalidad) {
    }

    record Evaluacion(CondicionRespaldo condicion, String detalle, String huella, List<Referencia> referencias) {
    }

    static Evaluacion evaluar(Campana campana, MisionCampana mision, HechoRespaldo h, ZoneId zona) {
        Revision revision = new Revision();
        if (!campana.incluye(h.fechaHecho())) {
            revision.faltas.add("El hecho es del " + FECHA.format(h.fechaHecho().atZone(zona))
                    + ", fuera del período de la campaña (" + FECHA.format(campana.getInicio().atZone(zona))
                    + " al " + FECHA.format(campana.getFin().minusSeconds(1).atZone(zona)) + ").");
        }
        revision.partes.addAll(List.of("evidencias-v2-1", campana.getReglaVersion(), mision.getCodigo(),
                String.valueOf(h.cultivoId()), String.valueOf(h.zonaId()), String.valueOf(h.loteId())));
        HechoRelacionado principal = new HechoRelacionado(h.actividadId(), h.versionId(), h.etapa(), h.fechaHecho(),
                h.fotoId(), h.clipId(), h.lunar(), h.controles(), h.antecedentes(), h.datos(), h.parteCosechada());
        revision.incluir(principal, "Hecho que completa el hito", "CUIDAR".equals(mision.getCodigo()));
        switch (mision.getCodigo()) {
            case "SEMBRAR" -> sembrar(h, revision);
            case "CUIDAR" -> cuidar(h, revision);
            case "COSECHAR" -> cosechar(h, zona, revision);
            default -> {
                // Otras misiones solo exigen el hecho principal, ya incluido.
            }
        }
        CondicionRespaldo condicion = revision.condicion();
        String detalle = condicion == CondicionRespaldo.COMPLETA ? null
                : java.util.stream.Stream.concat(revision.faltas.stream(), revision.pendientes.stream())
                .distinct().collect(java.util.stream.Collectors.joining(" "));
        revision.partes.add(condicion.name());
        String material = revision.partes.stream().map(p -> p.length() + ":" + p)
                .collect(java.util.stream.Collectors.joining());
        return new Evaluacion(condicion, detalle, sha256(material), List.copyOf(revision.refs));
    }

    private static void sembrar(HechoRespaldo h, Revision r) {
        if (!Boolean.TRUE.equals(h.datos().get("senaleticaColocada"))) {
            r.faltas.add("Falta acreditar la colocación de la señalética del cultivo.");
        }
        if (h.datos().get("ritual") == null || h.datos().get("ritual").toString().isBlank()) {
            r.pendientes.add("Falta la declaración del ritual de producción en la siembra.");
        }
        HechoRelacionado preparacion = directo(h, "PREPARACION_DE_SIEMBRA");
        if (preparacion == null) {
            r.pendientes.add("Vincula la preparación de la zona y revisa la espera del suelo.");
        } else {
            r.incluir(preparacion, "Preparación de la zona");
        }
    }

    private static void cuidar(HechoRespaldo h, Revision r) {
        HechoRespaldo.Evidencia e = h.evidenciaPrevia();
        if (e == null) {
            r.faltas.add("Falta otra evidencia con foto del mismo cultivo, anterior a este cuidado.");
        } else {
            r.partes.add("previa:" + e.versionId() + ":" + e.fotoId() + ":" + e.clipId());
            r.refs.add(new Referencia(e.versionId(), e.fotoId(), e.clipId(), null, "Evidencia anterior del mismo cultivo"));
        }
        r.exigirControl(h.controles(), "FOTO_COMPARA_AVANCE", "comparación de avance");
    }

    private static HechoRelacionado directo(HechoRespaldo h, String tipo) {
        return h.antecedentes().stream().filter(a -> tipo.equals(a.tipo()))
                .flatMap(a -> h.relacionados().stream().filter(x -> a.versionId().equals(x.versionId())))
                .findFirst().orElse(null);
    }

    private static void cosechar(HechoRespaldo h, ZoneId zona, Revision r) {
        if (h.loteId() == null) {
            r.faltas.add("El empaquetado no tiene un lote identificado en la bodega.");
        }
        HechoRelacionado cosecha = directo(h, COSECHA_DE_ORIGEN);
        if (cosecha == null) {
            r.faltas.add("El empaquetado no está vinculado a su cosecha.");
            return;
        }
        r.incluir(cosecha, "Cosecha de origen");
        if (cosecha.fechaHecho().isAfter(h.fechaHecho())) {
            r.faltas.add("La cosecha debe ser anterior al empaquetado.");
        }
        HechoRelacionado cuidado = elegir(h, "CUIDADO", x -> x.fechaHecho().isBefore(cosecha.fechaHecho()));
        incluirOIndicar(r, cuidado, "Cuidado previo del cultivo");

        for (Antecedente ant : cosecha.antecedentes()) {
            if ("BANO_DE_COSECHA".equals(ant.tipo())) {
                HechoRelacionado bano = h.relacionados().stream()
                        .filter(x -> x.versionId().equals(ant.versionId())).findFirst().orElse(null);
                incluirOIndicar(r, bano, "Baño previo vinculado");
            }
        }

        Predicate<HechoRelacionado> mismaCosecha = x -> !x.fechaHecho().isBefore(cosecha.fechaHecho())
                && !x.fechaHecho().isAfter(h.fechaHecho())
                && x.antecedentes().stream().anyMatch(a -> COSECHA_DE_ORIGEN.equals(a.tipo())
                && a.actividadId().equals(cosecha.actividadId()));
        List<HechoRelacionado> limpiezas = h.relacionados().stream().filter(x -> "LIMPIEZA".equals(x.etapa()))
                .filter(mismaCosecha).sorted(ordenPreferido()).toList();
        List<HechoRelacionado> secados = h.relacionados().stream().filter(x -> VALOR_SECADO.equals(x.etapa()))
                .filter(mismaCosecha).sorted(ordenPreferido()).toList();

        // Se busca una pareja cronológicamente posible, dando prioridad a las revisiones conformes.
        Pareja pareja = parejaConforme(limpiezas, secados, h, zona).orElseGet(() -> new Pareja(
                limpiezas.isEmpty() ? null : limpiezas.getFirst(), secados.isEmpty() ? null : secados.getFirst()));
        HechoRelacionado limpieza = pareja.limpieza();
        HechoRelacionado secado = pareja.secado();
        incluirOIndicar(r, limpieza, "Limpieza de la misma cosecha");
        incluirOIndicar(r, secado, "Secado de la misma cosecha");
        if (limpieza != null && secado != null && !fechasDeSecado(limpieza, secado, h, zona)) {
            r.pendientes.add("Confirma las fechas: el secado debe completarse entre la limpieza y el empaquetado.");
        }
    }

    private record Pareja(HechoRelacionado limpieza, HechoRelacionado secado) {
    }

    /** Primera limpieza conforme con un secado conforme y fechas posibles, en el orden preferido. */
    private static java.util.Optional<Pareja> parejaConforme(List<HechoRelacionado> limpiezas,
                                                             List<HechoRelacionado> secados, HechoRespaldo h,
                                                             ZoneId zona) {
        return limpiezas.stream().filter(ReglaMision::cumple)
                .flatMap(l -> secados.stream().filter(s -> cumple(s) && fechasDeSecado(l, s, h, zona))
                        .map(s -> new Pareja(l, s)))
                .findFirst();
    }

    private static boolean fechasDeSecado(HechoRelacionado limpieza, HechoRelacionado secado, HechoRespaldo h,
                                            ZoneId zona) {
        if (secado.fechaHecho().isBefore(limpieza.fechaHecho())) return false;
        Object i = secado.datos().get("inicio");
        Object f = secado.datos().get("fin");
        if (i == null || f == null) return false;
        LocalDate inicio = LocalDate.parse(i.toString());
        LocalDate fin = LocalDate.parse(f.toString());
        return !inicio.isBefore(LocalDate.ofInstant(limpieza.fechaHecho(), zona)) && !fin.isBefore(inicio)
                && !fin.isAfter(LocalDate.ofInstant(h.fechaHecho(), zona));
    }

    private static HechoRelacionado elegir(HechoRespaldo h, String etapa, Predicate<HechoRelacionado> filtro) {
        return h.relacionados().stream().filter(x -> etapa.equals(x.etapa())).filter(filtro)
                .sorted(ordenPreferido()).findFirst().orElse(null);
    }

    private static Comparator<HechoRelacionado> ordenPreferido() {
        return Comparator.comparing((HechoRelacionado x) -> !cumple(x))
                .thenComparing(HechoRelacionado::fechaHecho).thenComparing(HechoRelacionado::actividadId);
    }

    private static boolean cumple(HechoRelacionado h) {
        Revision r = new Revision();
        r.incluir(h, h.etapa());
        return r.condicion() == CondicionRespaldo.COMPLETA;
    }

    private static void incluirOIndicar(Revision r, HechoRelacionado h, String etiqueta) {
        if (h == null) {
            r.faltas.add("Falta: " + etiqueta + ".");
        } else {
            r.incluir(h, etiqueta);
        }
    }

    private static final class Revision {
        private final List<String> faltas = new ArrayList<>();
        private final List<String> pendientes = new ArrayList<>();
        private final List<String> partes = new ArrayList<>();
        private final List<Referencia> refs = new ArrayList<>();

        CondicionRespaldo condicion() {
            if (!faltas.isEmpty()) {
                return CondicionRespaldo.INCUMPLIDA;
            }
            return pendientes.isEmpty() ? CondicionRespaldo.COMPLETA : CondicionRespaldo.PENDIENTE;
        }

        void incluir(HechoRelacionado h, String etiqueta) {
            incluir(h, etiqueta, false);
        }

        /** Preparación, siembra y cosecha exigen la condición lunar conforme. */
        private void revisarLuna(HechoRelacionado h, String etiqueta) {
            if (!List.of("PREPARACION", "SIEMBRA", VALOR_COSECHA).contains(h.etapa())) {
                return;
            }
            if ("NO_CONFORME".equals(h.lunar())) {
                faltas.add("Fase lunar no conforme: " + etiqueta + ".");
            } else if (!"CONFORME".equals(h.lunar())) {
                pendientes.add("Condición lunar pendiente: " + etiqueta + ".");
            }
        }

        /** Declaraciones que incumplen la práctica: cosecha con humedad o secado sin sombra o sin techo. */
        private void revisarDeclaraciones(HechoRelacionado h) {
            if (VALOR_COSECHA.equals(h.etapa()) && Boolean.FALSE.equals(h.datos().get("sinHumedad"))) {
                faltas.add("La cosecha se declaró con humedad.");
            }
            if (VALOR_SECADO.equals(h.etapa()) && (Boolean.FALSE.equals(h.datos().get("sombra"))
                    || Boolean.FALSE.equals(h.datos().get("techo")))) {
                faltas.add("El secado se declaró sin sombra o sin techo.");
            }
        }

        void incluir(HechoRelacionado h, String etiqueta, boolean comparar) {
            partes.addAll(List.of(etiqueta, String.valueOf(h.versionId()), String.valueOf(h.actividadId()),
                    h.etapa(), h.fechaHecho().toString(), String.valueOf(h.fotoId()), String.valueOf(h.clipId()),
                    String.valueOf(h.lunar()), String.valueOf(h.parteCosechada()),
                    new java.util.TreeMap<>(h.datos()).toString()));
            refs.add(new Referencia(h.versionId(), h.fotoId(), h.clipId(), null, etiqueta));
            if (h.fotoId() == null) faltas.add("Falta la foto: " + etiqueta + ".");
            revisarLuna(h, etiqueta);
            revisarDeclaraciones(h);
            exigirControl(h.controles(), "FOTO_EVIDENCIA", etiqueta);
            exigirControl(h.controles(), "FOTO_MUESTRA_LABOR", etiqueta);
            for (String codigo : OBLIGATORIOS.getOrDefault(h.etapa(), List.of())) {
                exigirControl(h.controles(), codigo, etiqueta);
            }
            for (Control c : h.controles()) {
                if (!comparar && "FOTO_COMPARA_AVANCE".equals(c.codigo())) {
                    continue;
                }
                partes.add(c.codigo() + ":" + c.resultado() + ":" + c.resultadoItemId());
                if (c.resultadoItemId() != null) {
                    refs.add(new Referencia(h.versionId(), null, null, c.resultadoItemId(), "Control " + c.codigo()));
                }
                if ("NO_CUMPLE".equals(c.resultado())) faltas.add(etiqueta + ": " + c.enunciado());
                if ("PENDIENTE".equals(c.resultado())) pendientes.add(etiqueta + ": " + c.enunciado());
            }
            for (Antecedente a : h.antecedentes()) {
                partes.add(a.tipo() + ":" + a.versionId() + ":" + a.vigente());
                refs.add(new Referencia(a.versionId(), null, null, null, "Antecedente " + a.tipo()));
                if (!a.vigente()) pendientes.add("Actualiza el vínculo del antecedente: " + etiqueta + ".");
            }
        }

        void exigirControl(List<Control> controles, String codigo, String etiqueta) {
            Control control = controles.stream().filter(c -> codigo.equals(c.codigo())).findFirst().orElse(null);
            if (control == null) {
                pendientes.add(etiqueta + ": falta el control " + codigo + ". Corrige el hecho para usar la lista vigente.");
            } else if ("NO_APLICA".equals(control.resultado())) {
                faltas.add(etiqueta + ": el control obligatorio debe cumplirse: " + control.enunciado());
            } else if ("CUMPLE".equals(control.resultado()) && control.resultadoItemId() == null
                    && !codigo.equals("FOTO_EVIDENCIA") && !codigo.equals(VALOR_LUNA_CONDICION)
                    && !codigo.equals("FECHA_ESPERA_PREPARACION")) {
                pendientes.add(etiqueta + ": falta registrar la revisión humana de " + control.enunciado());
            }
        }
    }

    static String sha256(String texto) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
