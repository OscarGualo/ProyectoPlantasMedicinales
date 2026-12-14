package ec.epn.huertos.juego;

import java.util.List;

/** Criterios versionados de una misión (columna {@code criterios} de mision_campana; D-06). */
public record Criterios(int orden, String etapa, String proposito, List<String> requisitos, Talento talento,
                        Pregunta pregunta) {

    public record Talento(String codigo, String nombre) {
    }

    /** Pregunta de aplicación de la lección (HU-064): la opción correcta no sale del servidor. */
    public record Pregunta(String enunciado, List<String> opciones, int correcta, String explicacion,
                           String referencia) {
    }
}
