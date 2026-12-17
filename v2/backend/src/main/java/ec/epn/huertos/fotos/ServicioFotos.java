package ec.epn.huertos.fotos;

import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.Permiso;
import ec.epn.huertos.acceso.UsuarioActual;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Clock;
import java.util.Optional;

/** Validar, guardar y servir fotografías (RN-05). */
@Service
@RequiredArgsConstructor
public class ServicioFotos {

    private final FotoRepositorio fotos;
    private final ValidadorImagen validador;
    private final JdbcClient jdbc;
    private final AutorizacionAmbito autorizacion;
    private final Clock reloj;

    /** Archivo presente en la solicitud (las fotos de una ficha de planta son opcionales: doc 05 §7.1). */
    public static boolean presente(MultipartFile archivo) {
        return archivo != null && !archivo.isEmpty();
    }

    /** Valida y guarda dentro de la transacción del llamador, de modo que ambas se confirmen o reviertan juntas. */
    @Transactional
    public Foto guardar(MultipartFile archivo) {
        return persistir(validar(archivo));
    }

    /** Guarda una imagen ya validada; una falla de almacenamiento se propaga como DataAccessException. */
    @Transactional
    public Foto guardar(ImagenValidada imagen) {
        return persistir(imagen);
    }

    private Foto persistir(ImagenValidada imagen) {
        return fotos.save(new Foto(imagen, reloj.instant()));
    }

    public ImagenValidada validar(MultipartFile archivo) {
        if (!presente(archivo)) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_07, "foto");
        }
        // Se rechaza por tamaño antes de leer el contenido completo.
        if (archivo.getSize() > ValidadorImagen.TAMANO_MAXIMO) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_07, "foto");
        }
        try {
            return validador.validar(archivo.getBytes());
        } catch (IOException e) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_07, "foto");
        }
    }

    /**
     * Las fotografías de plantas publicadas y las evidencias vigentes autorizadas se sirven al público. El líder
     * y el MSP con ámbito acceden a los archivos de su gestión o revisión. El resto recibe MSG-14.
     */
    @Transactional(readOnly = true)
    public Foto visible(Long id) {
        boolean publica = jdbc.sql("""
                        SELECT EXISTS (
                            SELECT 1 FROM planta p JOIN huerto h ON h.id = p.huerto_id
                             WHERE p.foto_id = :id AND p.ficha_version_id IS NOT NULL
                               AND EXISTS (SELECT 1 FROM huerto_publico hp WHERE hp.huerto_id = h.id)
                            UNION ALL
                            -- Foto autorizada por el líder para la galería, de una versión vigente (HU-055, HU-056).
                            SELECT 1 FROM foto_publicacion fp
                              JOIN actividad_version v ON v.id = fp.actividad_version_id
                              JOIN actividad a ON a.id = v.actividad_id
                             WHERE fp.foto_id = :id AND fp.retirada_en IS NULL
                               AND EXISTS (SELECT 1 FROM huerto_publico hp WHERE hp.huerto_id = a.huerto_id)
                               AND v.numero = (SELECT MAX(otra.numero)
                                                 FROM actividad_version otra WHERE otra.actividad_id = v.actividad_id))
                        """)
                .param("id", id)
                .query(Boolean.class)
                .single();
        // Las demás fotos solo las ve quien gestiona hoy su huerto (asignación LIDERAZGO vigente, RV2-01). Los
        // respaldos de un expediente los ve además el representante del MSP con el territorio del huerto (RF-036).
        boolean visible = publica || UsuarioActual.opcional()
                .map(cuenta -> huertosDeFoto(id).stream().anyMatch(h -> autorizacion.tieneLiderazgoHuerto(cuenta.id(), h))
                        || huertosDeExpediente(id).stream().anyMatch(h ->
                                autorizacion.tieneTerritorialHuerto(cuenta.id(), Permiso.REVISION_MSP, h))
                        || evidenciaDeHito(cuenta.id(), id, false))
                .orElse(false);
        Optional<Foto> foto = visible ? fotos.findById(id) : Optional.empty();
        Foto f = foto.orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_14));
        f.getContenido(); // carga el contenido perezoso dentro de la transacción
        return f;
    }

    private java.util.List<Long> huertosDeFoto(Long id) {
        return jdbc.sql("""
                        SELECT p.huerto_id FROM planta p WHERE p.foto_id = :id
                        UNION
                        SELECT a.huerto_id FROM actividad_version v
                          JOIN actividad a ON a.id = v.actividad_id
                         WHERE v.foto_id = :id
                        UNION
                        SELECT x.huerto_id FROM expediente_huerto_foto ef
                          JOIN expediente_huerto x ON x.id = ef.expediente_huerto_id
                         WHERE ef.foto_id = :id""")
                .param("id", id)
                .query(Long.class)
                .list();
    }

    private java.util.List<Long> huertosDeExpediente(Long id) {
        return jdbc.sql("""
                        SELECT x.huerto_id FROM expediente_huerto_foto ef
                          JOIN expediente_huerto x ON x.id = ef.expediente_huerto_id
                         WHERE ef.foto_id = :id""")
                .param("id", id)
                .query(Long.class)
                .list();
    }

    /** El MSP territorial puede leer el archivo incluido en un expediente de hito remitido. */
    @Transactional(readOnly = true)
    public boolean evidenciaHitoVisible(Long cuentaId, Long archivoId, boolean clip) {
        return evidenciaDeHito(cuentaId, archivoId, clip);
    }

    private boolean evidenciaDeHito(Long cuentaId, Long archivoId, boolean clip) {
        return jdbc.sql("""
                        SELECT DISTINCT h.huerto_id
                          FROM referencia_evidencia r
                          JOIN respaldo_evaluado e ON e.respaldo_version_id = r.respaldo_version_id
                          JOIN expediente_hito x ON x.id = e.expediente_hito_id
                          JOIN hito_huerto h ON h.id = x.hito_id
                          JOIN actividad_detalle_version d ON d.actividad_version_id = r.actividad_version_id
                         WHERE d.huerto_id = h.huerto_id
                           AND ((:clip = true AND r.clip_id = :id) OR (:clip = false AND r.foto_id = :id))
                        """).param("id", archivoId).param("clip", clip).query(Long.class).list().stream()
                .anyMatch(h -> autorizacion.tieneTerritorialHuerto(cuentaId, Permiso.REVISION_MSP, h));
    }

    /**
     * Respaldo fotográfico para el expediente del huerto (HU-047). Lo carga quien lidera el huerto; queda sin
     * vincular hasta que el envío lo incluye, y desde entonces lo ven el líder y el MSP del territorio.
     */
    @Transactional
    public Long guardarRespaldo(Long huertoId, MultipartFile archivo) {
        autorizacion.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_03);
        return persistir(validar(archivo)).getId();
    }
}
