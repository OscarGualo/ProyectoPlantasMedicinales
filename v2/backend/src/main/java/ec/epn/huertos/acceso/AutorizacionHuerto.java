package ec.epn.huertos.acceso;

import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Autorización por huerto heredada de V1 (RN-01), ahora apoyada en la asignación {@code LIDERAZGO} vigente
 * (RV2-01) mediante {@link AutorizacionAmbito}. Se invoca desde cada servicio de gestión, de modo que también
 * protege las solicitudes directas al servidor (HU-001 CA-03, HU-014 CA-05).
 *
 * <p>Pendiente de F4: las consultas del huerto de un cultivo o actividad leen esas tablas directamente,
 * como en V1; pasarán a M7 cuando el ciclo agrícola se reescriba.</p>
 */
@Component
@RequiredArgsConstructor
public class AutorizacionHuerto {

    private final JdbcClient jdbc;
    private final AutorizacionAmbito ambito;

    /** Devuelve la cuenta de la sesión si gestiona el huerto; si no, MSG-03. Sin sesión, MSG-02. */
    public LiderSesion verificarLider(Long huertoId) {
        LiderSesion lider = ambito.actor();
        ambito.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_03);
        return lider;
    }

    /** Consulta de gestión: si el huerto no está en el ámbito de la cuenta, MSG-47 (HU-041 CA-02). */
    public LiderSesion verificarLectura(Long huertoId) {
        LiderSesion lider = ambito.actor();
        ambito.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_47);
        return lider;
    }

    /**
     * Huerto del cultivo si el líder actual lo gestiona. Un cultivo ajeno o inexistente es MSG-19
     * (HU-014 CA-05): no se revela si el cultivo existe en otro huerto.
     */
    public Long verificarCultivoPropio(Long cultivoId) {
        LiderSesion lider = ambito.actor();
        Long huertoId = huertoDeCultivo(cultivoId);
        if (huertoId == null || !esLiderDe(lider.id(), huertoId)) {
            throw ErrorNegocio.de(Mensaje.MSG_19);
        }
        return huertoId;
    }

    /** Huerto del cultivo si el líder actual lo gestiona; si no, MSG-03 (consulta de la bitácora). */
    public Long verificarLiderDeCultivo(Long cultivoId) {
        Long huertoId = huertoDeCultivo(cultivoId);
        if (huertoId == null) {
            ambito.actor();
            throw ErrorNegocio.de(Mensaje.MSG_03);
        }
        verificarLider(huertoId);
        return huertoId;
    }

    /**
     * Huerto de la siembra si el líder actual lo gestiona; si no, MSG-03 (HU-016 CA-03, HU-017). Una siembra
     * inexistente responde igual, para no revelar las de otros huertos.
     */
    public Long verificarLiderDeActividad(Long actividadId) {
        Long huertoId = jdbc.sql("""
                        SELECT c.huerto_id FROM actividad a JOIN cultivo c ON c.id = a.cultivo_id WHERE a.id = :id""")
                .param("id", actividadId)
                .query(Long.class)
                .optional()
                .orElse(null);
        if (huertoId == null) {
            ambito.actor();
            throw ErrorNegocio.de(Mensaje.MSG_03);
        }
        verificarLider(huertoId);
        return huertoId;
    }

    private Long huertoDeCultivo(Long cultivoId) {
        return jdbc.sql("SELECT huerto_id FROM cultivo WHERE id = :id")
                .param("id", cultivoId)
                .query(Long.class)
                .optional()
                .orElse(null);
    }

    public boolean esLiderDe(Long usuarioId, Long huertoId) {
        return ambito.tieneLiderazgoHuerto(usuarioId, huertoId);
    }
}
