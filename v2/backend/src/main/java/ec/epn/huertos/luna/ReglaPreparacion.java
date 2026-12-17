package ec.epn.huertos.luna;

import ec.epn.huertos.actividades.Etapa;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.luna.CondicionLunar.Resultado;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * RV2-12.1: la preparación de la tierra es conforme en luna oscura; no conforme en otra fase disponible y
 * pendiente si la fase es indeterminada (MSG-51, MSG-52 y MSG-53). Estrategia de la etapa
 * {@link Etapa#PREPARACION} (diseño detallado, Parte IV, Figura 5).
 */
@Component
public class ReglaPreparacion implements ReglaLunarPorEtapa {

    public static final String REGLA = "La preparación de la tierra se realiza en luna oscura (RV2-12.1).";

    public static final String CODIGO_REGLA = "LUNA_PREPARACION";

    public static final int VERSION_REGLA = 1;

    private static final String LABOR = "preparación de la tierra";

    private final Set<FaseLunar> fasesAdmitidas = EnumSet.of(FaseLunar.LUNA_OSCURA);

    @Override
    public Etapa etapa() {
        return Etapa.PREPARACION;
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
        if (fase.isEmpty()) {
            return new CondicionLunar(Resultado.PENDIENTE, null, Mensaje.MSG_53.codigo(), Mensaje.MSG_53.texto(LABOR),
                    REGLA);
        }
        FaseLunar f = fase.get();
        if (fasesAdmitidas.contains(f)) {
            return new CondicionLunar(Resultado.CONFORME, f, Mensaje.MSG_51.codigo(),
                    Mensaje.MSG_51.texto(LABOR, f.etiqueta()), REGLA);
        }
        return new CondicionLunar(Resultado.NO_CONFORME, f, Mensaje.MSG_52.codigo(),
                Mensaje.MSG_52.texto(LABOR, f.etiqueta(), enTexto(fasesAdmitidas)), REGLA);
    }

    private static String enTexto(Set<FaseLunar> fases) {
        return fases.stream().map(FaseLunar::etiqueta).collect(Collectors.joining(" o "));
    }
}
