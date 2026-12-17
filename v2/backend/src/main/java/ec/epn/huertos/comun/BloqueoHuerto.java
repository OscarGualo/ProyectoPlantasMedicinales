package ec.epn.huertos.comun;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Serializa las mutaciones del ciclo y sus respaldos dentro de la transacción que las ejecuta. */
@Component
@RequiredArgsConstructor
public class BloqueoHuerto {

    private final JdbcClient jdbc;

    public void ciclo(Long huertoId) {
        jdbc.sql("SELECT 1 FROM pg_advisory_xact_lock(hashtextextended(:clave, 0))")
                .param("clave", "huertos:ciclo:" + huertoId).query(Integer.class).single();
    }
}
