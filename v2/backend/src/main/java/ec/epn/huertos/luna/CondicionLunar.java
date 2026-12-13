package ec.epn.huertos.luna;

/**
 * Resultado de comparar la fase de un hecho con la práctica de su etapa (RN-06 en V1; RV2-11 y RV2-12 en V2).
 * No certifica ritual, hora ni técnica.
 *
 * @param fase    fase calculada, o {@code null} si no hay información
 * @param codigo  MSG-15, MSG-16 o MSG-17 en siembra; MSG-51, MSG-52 o MSG-53 en preparación y cosecha
 * @param mensaje texto del mensaje con la fase reemplazada
 * @param regla   regla aplicada, para mostrarla al líder (HU-015 CA-01)
 */
public record CondicionLunar(Resultado resultado, FaseLunar fase, String codigo, String mensaje, String regla) {

    /** {@code NO_APLICA} identifica una etapa sin regla lunar (RV2-11.2); la V1 nunca lo produce. */
    public enum Resultado { CONFORME, NO_CONFORME, PENDIENTE, NO_APLICA }

    public boolean conforme() {
        return resultado == Resultado.CONFORME;
    }
}
