package ec.epn.huertos.fotos;

import java.util.Arrays;
import java.util.Objects;

/** Imagen que superó la validación de RN-05: contenido real JPEG o PNG de hasta 5 MiB. */
public record ImagenValidada(byte[] contenido, String tipoMime, String sha256) {

    /** Igualdad por contenido (un arreglo se compararía por referencia). */
    @Override
    public boolean equals(Object o) {
        return o instanceof ImagenValidada otra && Objects.equals(tipoMime, otra.tipoMime)
                && Objects.equals(sha256, otra.sha256) && Arrays.equals(contenido, otra.contenido);
    }

    @Override
    public int hashCode() {
        return 31 * Objects.hash(tipoMime, sha256) + Arrays.hashCode(contenido);
    }

    /** El texto de depuración no expone los bytes de la imagen. */
    @Override
    public String toString() {
        return "ImagenValidada[bytes=" + (contenido == null ? 0 : contenido.length) + ", tipoMime=" + tipoMime
                + ", sha256=" + sha256 + "]";
    }
}
