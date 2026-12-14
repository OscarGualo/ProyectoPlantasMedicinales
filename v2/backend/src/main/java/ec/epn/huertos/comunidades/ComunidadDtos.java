package ec.epn.huertos.comunidades;

import java.time.Instant;
import java.time.LocalDate;

/** Solicitudes y respuestas de M2. Los datos de integrantes son privados (RV2-01): solo los ve su líder. */
public final class ComunidadDtos {

    private ComunidadDtos() {
    }

    public record AltaComunidad(String nombre, String descripcion, String contactoResponsable, String nombreHuerto,
                                String provincia, String parroquia) {
    }

    public record NuevoHuerto(String nombre, String provincia, String parroquia) {
    }

    public record ComunidadRegistrada(Long comunidadId, String nombre, Long huertoId, String nombreHuerto,
                                      Long asignacionId) {
    }

    /** Lo que cualquier cuenta ve de una comunidad para pedir su pertenencia: sin contacto ni integrantes. */
    /** HU-083: datos editables de la comunidad; el contacto es privado (RN-02). */
    public record DatosComunidad(String nombre, String descripcion, String contactoResponsable) {
    }

    /** Ficha de la comunidad para su líder, con el contacto privado. */
    public record FichaComunidad(Long id, String nombre, String descripcion, String contactoResponsable) {

        static FichaComunidad de(Comunidad c) {
            return new FichaComunidad(c.getId(), c.getNombre(), c.getDescripcion(), c.getContactoResponsable());
        }
    }

    public record ComunidadResumen(Long id, String nombre, String descripcion) {
        static ComunidadResumen de(Comunidad c) {
            return new ComunidadResumen(c.getId(), c.getNombre(), c.getDescripcion());
        }
    }

    public record DatosIntegrante(String nombre, String relacion, LocalDate fechaNacimiento, String genero) {
    }

    public record IntegranteVista(Long id, Long comunidadId, String nombre, String relacion,
                                  LocalDate fechaNacimiento, String genero, boolean conCuenta, boolean vigente,
                                  Instant inicioVigencia, Instant finVigencia, Long actualizadoPor,
                                  Instant actualizadoEn) {
        static IntegranteVista de(Integrante i, Instant ahora) {
            return new IntegranteVista(i.getId(), i.getComunidadId(), i.getNombre(), i.getRelacion(),
                    i.getFechaNacimiento(), i.getGenero(), i.getUsuarioId() != null, i.vigenteEn(ahora),
                    i.getInicioVigencia(), i.getFinVigencia(), i.getActualizadoPor(), i.getActualizadoEn());
        }
    }

    public enum Decision { CONFIRMAR, RECHAZAR }

    /**
     * Decisión del líder. Al confirmar puede asociar la cuenta a una ficha existente sin cuenta
     * ({@code integranteId}, HU-044) o crear una nueva con {@code relacion}. Al rechazar exige motivo.
     */
    public record DecisionSolicitud(Decision decision, Long integranteId, String relacion, String motivo) {
    }

    public record SolicitudVista(Long id, Long comunidadId, String comunidad, Long usuarioId, String nombre,
                                 EstadoSolicitud estado, Instant solicitadaEn, Instant decididaEn, String motivo,
                                 Long integranteId) {
    }
}
