package ec.epn.huertos.bodega;

import java.util.EnumSet;
import java.util.LinkedHashMap;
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
            List.of("seguridad", "humedad", "techo", "ventilacion")),
    SECADO("Área de secado", EnumSet.noneOf(Categoria.class), List.of("techo", "luz", "ventilacion", "humedad")),
    CONSERVACION("Conservación", EnumSet.of(Categoria.LOTE_EMPACADO, Categoria.SEMILLA),
            List.of("seguridad", "humedad", "luz", "ventilacion"));

    /** Enunciado de cada condición declarable. */
    public static final Map<String, String> CONDICIONES = new LinkedHashMap<>();

    static {
        CONDICIONES.put("seguridad", "Con seguridad: bajo llave o con acceso controlado");
        CONDICIONES.put("humedad", "Seco y sin humedad");
        CONDICIONES.put("luz", "Protegido de la luz directa del sol");
        CONDICIONES.put("techo", "Bajo techo");
        CONDICIONES.put("ventilacion", "Con ventilación");
    }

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
}
