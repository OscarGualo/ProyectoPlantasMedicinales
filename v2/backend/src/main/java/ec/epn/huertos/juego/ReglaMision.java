package ec.epn.huertos.juego;

import ec.epn.huertos.actividades.HechoRespaldo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

/**
 * Regla de una misión sobre la versión vigente del hecho que completa el hito (RV2-16.1 y RV2-17.1). La huella
 * reúne solo lo que la regla usa: instante, cultivo y zona, foto, resultado lunar, controles, antecedentes, lote y la
 * evidencia anterior. Una nota de seguimiento o una corrección que no cambie esos datos conserva la huella.
 */
final class ReglaMision {

    static final String COSECHA_DE_ORIGEN = "COSECHA_DE_ORIGEN";
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy",
            Locale.forLanguageTag("es-EC"));

    private ReglaMision() {
    }

    /** Referencia que guardará el respaldo. */
    record Referencia(Long actividadVersionId, Long fotoId, Long clipId, Long resultadoItemId, String finalidad) {
    }

    record Evaluacion(CondicionRespaldo condicion, String detalle, String huella, List<Referencia> referencias) {
    }

    static Evaluacion evaluar(Campana campana, MisionCampana mision, Criterios criterios, HechoRespaldo h,
                              ZoneId zona) {
        List<String> faltas = new ArrayList<>();
        List<String> pendientes = new ArrayList<>();
        if (!campana.incluye(h.fechaHecho())) {
            faltas.add("El hecho es del " + FECHA.format(h.fechaHecho().atZone(zona))
                    + ", fuera del período de la campaña (" + FECHA.format(campana.getInicio().atZone(zona))
                    + " al " + FECHA.format(campana.getFin().minusSeconds(1).atZone(zona)) + ").");
        }
        if (h.fotoId() == null) {
            faltas.add("Falta la foto del hecho.");
        }
        for (HechoRespaldo.Control c : h.controles()) {
            switch (c.resultado()) {
                case "NO_CUMPLE" -> faltas.add("No cumple: " + c.enunciado());
                case "PENDIENTE" -> pendientes.add("Pendiente de revisar: " + c.enunciado());
                default -> {
                }
            }
        }
        for (HechoRespaldo.Antecedente a : h.antecedentes()) {
            if (!a.vigente()) {
                pendientes.add("El hecho vinculado como antecedente se corrigió: revisa el vínculo.");
            }
        }
        switch (mision.getCodigo()) {
            case "CUIDAR" -> {
                if (h.evidenciaPrevia() == null) {
                    faltas.add("Falta otra evidencia con foto del mismo cultivo, anterior a este cuidado.");
                }
            }
            case "COSECHAR" -> {
                if (h.loteId() == null) {
                    faltas.add("El empaquetado no tiene un lote identificado en la bodega.");
                }
                if (h.antecedentes().stream().noneMatch(a -> COSECHA_DE_ORIGEN.equals(a.tipo()))) {
                    faltas.add("El empaquetado no está vinculado a su cosecha.");
                }
            }
            default -> {
            }
        }
        CondicionRespaldo condicion = !faltas.isEmpty() ? CondicionRespaldo.INCUMPLIDA
                : !pendientes.isEmpty() ? CondicionRespaldo.PENDIENTE : CondicionRespaldo.COMPLETA;
        String detalle = condicion == CondicionRespaldo.COMPLETA ? null
                : String.join(" ", condicion == CondicionRespaldo.INCUMPLIDA ? faltas : pendientes);

        List<Referencia> refs = new ArrayList<>();
        List<String> partes = new ArrayList<>(List.of(campana.getReglaVersion(), mision.getCodigo(),
                String.valueOf(h.actividadId()), h.etapa(), h.fechaHecho().toString(), String.valueOf(h.cultivoId()),
                String.valueOf(h.zonaId()), String.valueOf(h.fotoId()), String.valueOf(h.lunar()),
                String.valueOf(h.loteId())));
        refs.add(new Referencia(h.versionId(), h.fotoId(), h.clipId(), null, "Hecho que completa el hito"));
        for (HechoRespaldo.Control c : h.controles()) {
            partes.add(c.codigo() + "=" + c.resultado());
            if (c.resultadoItemId() != null) {
                refs.add(new Referencia(h.versionId(), null, null, c.resultadoItemId(), "Control " + c.codigo()));
            }
        }
        for (HechoRespaldo.Antecedente a : h.antecedentes()) {
            partes.add(a.tipo() + ":" + a.versionId() + ":" + a.vigente());
            refs.add(new Referencia(a.versionId(), null, null, null, "Antecedente " + a.tipo()));
        }
        if (h.evidenciaPrevia() != null) {
            HechoRespaldo.Evidencia e = h.evidenciaPrevia();
            partes.add("previa:" + e.versionId() + ":" + e.fotoId());
            refs.add(new Referencia(e.versionId(), e.fotoId(), null, null, "Evidencia anterior del mismo cultivo"));
        }
        partes.add(condicion.name());
        return new Evaluacion(condicion, detalle, sha256(String.join("|", partes)), refs);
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
