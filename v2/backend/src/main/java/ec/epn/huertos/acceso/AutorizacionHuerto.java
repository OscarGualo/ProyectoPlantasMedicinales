package ec.epn.huertos.acceso;

import ec.epn.huertos.comun.Mensaje;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Autorización por huerto heredada de V1 (RN-01), ahora apoyada en la asignación {@code LIDERAZGO} vigente
 * (RV2-01) mediante {@link AutorizacionAmbito}. Se invoca desde cada servicio de gestión, de modo que también
 * protege las solicitudes directas al servidor (HU-001 CA-03, HU-014 CA-05).
 *
 * <p>Desde F4, el ámbito de cultivos y actividades lo resuelve M7 con las consultas públicas de M3.</p>
 */
@Component
@RequiredArgsConstructor
public class AutorizacionHuerto {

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
}
