package ec.epn.huertos.bodega;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Finalidad de un espacio (MSP 2017, pp. 24-25; RV2-15): qué categorías puede recibir y qué condiciones se declaran.
 * El área de secado es un espacio de proceso y no guarda recursos inventariables.
 */
public enum FinalidadEspacio {
    BODEGA("Bodega", EnumSet.of(Categoria.HERRAMIENTA, Categoria.IMPLEMENTO, Categoria.SEMILLA, Categoria.ESTACA,
            Categoria.ESQUEJE, Categoria.PLANTULA, Categoria.ABONO),
            List.of(Condicion.SEGURIDAD, Condicion.HUMEDAD, Condicion.TECHO, Condicion.VENTILACION)),
    SECADO("Área de secado", EnumSet.noneOf(Categoria.class),
            List.of(Condicion.TECHO, Condicion.LUZ, Condicion.VENTILACION, Condicion.HUMEDAD)),
    CONSERVACION("Conservación", EnumSet.of(Categoria.LOTE_EMPACADO, Categoria.SEMILLA),
            List.of(Condicion.SEGURIDAD, Condicion.HUMEDAD, Condicion.LUZ, Condicion.VENTILACION));

    /** Códigos de las condiciones declarables (los guarda el espacio y los envía la API). */
    private static final class Condicion {
        static final String SEGURIDAD = "seguridad";
        static final String HUMEDAD = "humedad";
        static final String LUZ = "luz";
        static final String TECHO = "techo";
        static final String VENTILACION = "ventilacion";

        private Condicion() {
        }
    }

    /** Enunciado de cada condición declarable (inmutable: lo comparten todas las solicitudes). */
    private static final Map<String, String> ENUNCIADOS = Map.of(
            Condicion.SEGURIDAD, "Con seguridad: bajo llave o con acceso controlado",
            Condicion.HUMEDAD, "Seco y sin humedad",
            Condicion.LUZ, "Protegido de la luz directa del sol",
            Condicion.TECHO, "Bajo techo",
            Condicion.VENTILACION, "Con ventilación");

    private final String etiqueta;
    private final Set<Categoria> admisibles;
    private final List<String> condiciones;

    FinalidadEspacio(String etiqueta, Set<Categoria> admisibles, List<String> condiciones) {
        this.etiqueta = etiqueta;
        this.admisibles = admisibles;
        this.condiciones = condiciones;
    }

    public String etiqueta() {
        return etiqueta;
    }

    public Set<Categoria> admisibles() {
        return admisibles;
    }

    public List<String> condiciones() {
        return condiciones;
    }

    /** Enunciado de una condición declarable; {@code null} si el código no existe. */
    public static String enunciado(String condicion) {
        return condicion == null ? null : ENUNCIADOS.get(condicion);
    }
}
