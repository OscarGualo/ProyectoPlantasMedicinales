package ec.epn.huertos.foro;

import ec.epn.huertos.acceso.ConsultaPertenencia.ComunidadVinculada;
import ec.epn.huertos.acceso.ServicioCuentas.DocumentoVista;
import ec.epn.huertos.comun.SolicitudInvalida;

import java.time.Instant;
import java.util.List;

/**
 * Tipos de entrada y salida del foro. Los de entrada y {@code AportePublico} son los del diseño detallado (Parte IV
 * §4.13 y Figura 21); las vistas del autor y del líder detallan lo que cada uno puede consultar (RF-152, HU-039).
 */
public final class ForoDtos {

    private ForoDtos() {
    }

    /** Tema nuevo ({@code temaId} nulo) o respuesta a un tema publicado. */
    public record NuevoAporte(Long comunidadId, Long temaId, String titulo, String contenido) {
    }

    /** Edición del autor; {@code versionEsperada} es el número de la última versión que vio (MSG-34 si cambió). */
    public record EdicionAporte(String titulo, String contenido, int versionEsperada) {
    }

    /** Decisión del líder sobre la versión pendiente: {@code APROBADA} o {@code RECHAZADA} (con motivo). */
    public record DecisionSolicitada(TipoDecisionForo tipo, String motivo) {
    }

    /** Retiro del moderador con la regla que aplica y su motivo (RV2-20.4). */
    public record RetiroForo(String motivo, String reglaAplicada) {
    }

    /** Página de una consulta pública: {@code numero} desde 0 y {@code tamano} de 1 a 50. */
    public record Pagina(int numero, int tamano) {

        public static final int MAXIMO = 50;

        public Pagina {
            if (numero < 0 || tamano < 1 || tamano > MAXIMO) {
                throw new SolicitudInvalida("Página fuera de rango");
            }
        }
    }

    /**
     * Aporte visible en la consulta pública: un tema o una respuesta con su versión publicada. A los campos de la
     * Figura 21 se agregan el tema del hilo, la persona autora y su comunidad, que RF-076 exige mostrar.
     */
    public record AportePublico(Long id, Long temaId, String tema, String texto, String autor, String comunidad,
                                Instant publicadoEn) {
    }

    /** Resultado de enviar o editar: la versión queda pendiente (MSG-40). */
    public record AporteEnviado(String mensaje, AporteVista aporte) {
    }

    /** Una versión con su estado derivado y la decisión que lo explica (RF-152). */
    public record VersionVista(Long id, int numero, String titulo, String contenido, Instant enviadaEn,
                               EstadoAporte estado, String motivo, Instant decididaEn, String mensaje) {
    }

    /** Aporte propio con su historial de versiones (HU-072). */
    public record AporteVista(Long id, Long temaId, String tema, String comunidad, Instant creadoEn,
                              Integer versionPublicada, boolean visible, Instant retiradoEn, boolean editable,
                              List<VersionVista> versiones) {
    }

    /** Aportes propios, comunidades desde las que puede escribir y reglas vigentes del foro (RF-081). */
    public record MisAportes(List<ComunidadVinculada> comunidades, DocumentoVista reglas, boolean reglasAceptadas,
                             List<AporteVista> aportes) {
    }

    /** Versión pendiente en la bandeja del líder de la comunidad autora, con la versión que sigue visible. */
    public record PendienteVista(Long aporteId, Long versionId, int numero, boolean esRespuesta, String tema,
                                 String comunidad, String autor, String titulo, String contenido, Instant enviadaEn,
                                 String tituloPublicado, String contenidoPublicado) {
    }

    /** Decisión registrada sobre una versión exacta (historial autorizado, RC-I2-16). */
    public record DecisionVista(Long id, Long aporteId, Long versionId, int numero, TipoDecisionForo tipo,
                                String reglaAplicada, String motivo, String actor, Instant decididaEn) {
    }
}
