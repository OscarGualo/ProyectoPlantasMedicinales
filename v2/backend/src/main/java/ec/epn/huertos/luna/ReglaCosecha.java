package ec.epn.huertos.luna;

import ec.epn.huertos.actividades.Etapa;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.luna.CondicionLunar.Resultado;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * RV2-12.2 y RV2-12.3: la cosecha de hojas, flores y frutos es conforme en luna creciente o luna llena; la de
 * semillas y raíces, en luna menguante. Fuera de esas fases es no conforme y, sin fase disponible, pendiente
 * (MSG-51, MSG-52 y MSG-53). Estrategia de la etapa {@link Etapa#COSECHA} (diseño detallado, Parte IV,
 * Figura 5).
 */
@Component
public class ReglaCosecha implements ReglaLunarPorEtapa {

    public static final String REGLA = "La cosecha de hojas, flores y frutos se realiza en luna creciente o luna "
            + "llena; la de semillas y raíces, en luna menguante (RV2-12.2 y RV2-12.3).";

    public static final String CODIGO_REGLA = "LUNA_COSECHA";

    public static final int VERSION_REGLA = 1;

    private static final Set<String> PARTES_AEREAS = Set.of("HOJAS", "FLORES", "FRUTOS");

    private static final Set<String> PARTES_DE_RESERVA = Set.of("SEMILLAS", "RAICES");

    /** Nombre visible de cada parte en los mensajes MSG-51 a MSG-53. */
    private static final Map<String, String> NOMBRES = Map.of(
            "HOJAS", "hojas", "FLORES", "flores", "FRUTOS", "frutos", "SEMILLAS", "semillas", "RAICES", "raíces");

    private final Set<FaseLunar> fasesHojasFloresFrutos = EnumSet.of(FaseLunar.LUNA_CRECIENTE, FaseLunar.LUNA_LLENA);

    private final Set<FaseLunar> fasesSemillasRaices = EnumSet.of(FaseLunar.LUNA_MENGUANTE);

    @Override
    public Etapa etapa() {
        return Etapa.COSECHA;
    }

    @Override
    public String codigo() {
        return CODIGO_REGLA;
    }

    @Override
    public int version() {
        return VERSION_REGLA;
    }

    @Override
    public CondicionLunar evaluar(Optional<FaseLunar> fase, ContextoEvaluacion c) {
        String parte = normalizar(c.parteCosechada());
        Set<FaseLunar> admitidas = fasesPara(parte);
        String labor = "cosecha de " + NOMBRES.get(parte);
        if (fase.isEmpty()) {
            return new CondicionLunar(Resultado.PENDIENTE, null, Mensaje.MSG_53.codigo(), Mensaje.MSG_53.texto(labor),
                    REGLA);
        }
        FaseLunar f = fase.get();
        if (admitidas.contains(f)) {
            return new CondicionLunar(Resultado.CONFORME, f, Mensaje.MSG_51.codigo(),
                    Mensaje.MSG_51.texto(labor, f.etiqueta()), REGLA);
        }
        return new CondicionLunar(Resultado.NO_CONFORME, f, Mensaje.MSG_52.codigo(),
                Mensaje.MSG_52.texto(labor, f.etiqueta(), enTexto(admitidas)), REGLA);
    }

    private Set<FaseLunar> fasesPara(String parte) {
        if (PARTES_AEREAS.contains(parte)) {
            return fasesHojasFloresFrutos;
        }
        if (PARTES_DE_RESERVA.contains(parte)) {
            return fasesSemillasRaices;
        }
        throw new IllegalArgumentException("Parte cosechada no reconocida: " + parte);
    }

    /** La parte es obligatoria en cosecha (MSG-04); se compara sin tildes ni mayúsculas. */
    private static String normalizar(String parte) {
        if (parte == null || parte.isBlank()) {
            throw ErrorNegocio.campoObligatorio("parte cosechada", "parteCosechada");
        }
        String sinTildes = Normalizer.normalize(parte.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toUpperCase(Locale.ROOT);
    }

    private static String enTexto(Set<FaseLunar> fases) {
        return fases.stream().map(FaseLunar::etiqueta).collect(Collectors.joining(" o "));
    }
}
