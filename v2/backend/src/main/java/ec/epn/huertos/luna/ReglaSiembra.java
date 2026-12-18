package ec.epn.huertos.luna;

import ec.epn.huertos.actividades.Etapa;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.luna.CondicionLunar.Resultado;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

/**
 * RN-06: una siembra es conforme si la fecha y hora del hecho caen en luna creciente o luna llena; no conforme
 * si caen en luna oscura o luna menguante; pendiente si no hay fase disponible. El resultado no impide
 * registrar el hecho.
 *
 * <p>En V2 es la estrategia de la etapa {@link Etapa#SIEMBRA} (diseño detallado, Parte IV, Figura 5). Conserva
 * {@link #evaluar(Optional)}, que el registro de siembras de V1 sigue usando sin cambios.
 */
@Component
public class ReglaSiembra implements ReglaLunarPorEtapa {

    public static final String REGLA = "La siembra se realiza en luna creciente o luna llena "
            + "(RN-06; definición del proyecto y lineamientos del MSP).";

    public static final String CODIGO_REGLA = "LUNA_SIEMBRA";

    public static final int VERSION_REGLA = 1;

    private final Set<FaseLunar> fasesAdmitidas = EnumSet.of(FaseLunar.LUNA_CRECIENTE, FaseLunar.LUNA_LLENA);

    @Override
    public Etapa etapa() {
        return Etapa.SIEMBRA;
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
        return evaluar(fase);
    }

    /** Evaluación de V1: la usa {@code ServicioActividades} al registrar y corregir siembras. */
    public CondicionLunar evaluar(Optional<FaseLunar> fase) {
        if (fase.isEmpty()) {
            return new CondicionLunar(Resultado.PENDIENTE, null, Mensaje.MSG_17.codigo(), Mensaje.MSG_17.texto(), REGLA);
        }
        FaseLunar f = fase.get();
        Mensaje m = fasesAdmitidas.contains(f) ? Mensaje.MSG_15 : Mensaje.MSG_16;
        Resultado r = m == Mensaje.MSG_15 ? Resultado.CONFORME : Resultado.NO_CONFORME;
        return new CondicionLunar(r, f, m.codigo(), m.texto(f.etiqueta()), REGLA);
    }
}
