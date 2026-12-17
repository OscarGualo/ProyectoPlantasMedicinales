package ec.epn.huertos.huertos;

import ec.epn.huertos.acceso.Asignacion;
import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.huertos.HuertoDtos.Caracteristicas;
import ec.epn.huertos.huertos.HuertoDtos.Croquis;
import ec.epn.huertos.huertos.HuertoDtos.DatosFicha;
import ec.epn.huertos.huertos.HuertoDtos.EnvioFicha;
import ec.epn.huertos.huertos.HuertoDtos.ExpedienteEnviado;
import ec.epn.huertos.huertos.HuertoDtos.FotoExpediente;
import ec.epn.huertos.huertos.HuertoDtos.HuertoGestion;
import ec.epn.huertos.huertos.HuertoDtos.ParteSolicitud;
import ec.epn.huertos.huertos.HuertoDtos.SolicitudPublicacion;
import ec.epn.huertos.institucional.ExpedienteHuerto;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional.EnvioHistorial;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional.EnvioRecibido;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional.FotoRespaldo;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional.SituacionFicha;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional.ValidacionVigente;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Ficha versionada del huerto y su ciclo de revisión y publicación (M3; HU-003 a HU-005, HU-025, HU-047, HU-050;
 * RV2-03 y RV2-04). Cada cambio de datos crea la revisión siguiente y, si el huerto estaba publicado, cierra la
 * publicación en la misma transacción (RV2-03.2). El envío y la validación se registran en M4; la publicación
 * solo la abre {@link ServicioVisibilidadPublica}.
 */
@Service
@RequiredArgsConstructor
public class ServicioFichaHuerto {

    private static final String CAMPO_NOMBRE = "nombre";
    private static final String ETIQUETA_NOMBRE = "Nombre";
    private static final String CAMPO_PARTES = "partes";
    private static final String CAMPO_FOTOS = "fotos";

    private static final BigDecimal LAT_MAX = BigDecimal.valueOf(90);
    private static final BigDecimal LON_MAX = BigDecimal.valueOf(180);
    static final String ZONA_CONTINENTAL = "America/Guayaquil";
    static final String ZONA_GALAPAGOS = "Pacific/Galapagos";
    private static final Set<String> TIPOS_ZONA = Set.of("CULTIVO", "CAMINO", "CERCA", "BODEGA");
    private static final Map<String, BigDecimal> ALTO_POR_TIPO = Map.of(
            "CULTIVO", new BigDecimal("0.3"), "CAMINO", new BigDecimal("0.05"),
            "CERCA", new BigDecimal("1.0"), "BODEGA", new BigDecimal("1.8"));

    private final HuertoRepositorio huertos;
    private final RevisionHuertoRepositorio revisiones;
    private final ZonaRepositorio zonas;
    private final ZonaRevisionHuertoRepositorio capturas;
    private final AutorizacionAmbito acceso;
    private final ServicioRevisionInstitucional revisionInstitucional;
    private final ServicioVisibilidadPublica visibilidad;
    private final ConsultaComunidad comunidades;
    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final Clock reloj;

    /** Geometría de una zona en la escena 3D: (x, z) es el centro, en metros. */
    record Geometria(BigDecimal x, BigDecimal z, BigDecimal ancho, BigDecimal largo, BigDecimal alto) {

        Geometria normalizada() {
            return new Geometria(n(x), n(z), n(ancho), n(largo), n(alto));
        }
    }

    private record Valores(String nombre, String descripcion, String provincia, String parroquia, String direccion,
                           BigDecimal latitud, BigDecimal longitud, String zonaHoraria, BigDecimal superficieM2,
                           TipoHuerto tipoHuerto, TipoCerca tipoCerca, String plantilla,
                           Caracteristicas caracteristicas) {

        /** Copia comparable: los decimales sin ceros a la derecha (25 y 25.00 son el mismo dato). */
        Valores normalizados() {
            return new Valores(nombre, descripcion, provincia, parroquia, direccion, n(latitud), n(longitud),
                    zonaHoraria, n(superficieM2), tipoHuerto, tipoCerca, plantilla, caracteristicas);
        }
    }

    private record Parte(String codigo, String nombre, String tipo, Geometria geometria) {
    }

    // ---------------------------------------------------------------- consulta

    /** HU-041 y RF-086: ficha de gestión de la revisión vigente con su estado. Fuera del ámbito, MSG-03. */
    @Transactional(readOnly = true)
    public HuertoGestion paraGestion(Long huertoId) {
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_03);
        Huerto h = huertos.findById(huertoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        return gestion(h, vigente(huertoId), false);
    }

    /** Envíos al MSP y sus decisiones, con la observación anterior accesible (HU-050). */
    @Transactional(readOnly = true)
    public List<EnvioHistorial> expedientes(Long huertoId) {
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_03);
        return revisionInstitucional.historial(huertoId);
    }

    // ---------------------------------------------------------------- cambio de la ficha

    /**
     * HU-003, HU-004 y HU-025: valida y guarda el cambio como revisión nueva sobre {@code revisionEsperada}. Sin
     * cambios devuelve la revisión vigente. Nombre vacío es MSG-04, superficie negativa MSG-05, coordenadas fuera
     * de rango o incompletas MSG-06, retirar una zona con cultivos activos MSG-31 y una revisión distinta de la
     * vigente MSG-34. La ficha anterior queda íntegra ante cualquier rechazo.
     */
    @Transactional
    public HuertoGestion guardarCambio(Long huertoId, DatosFicha d) {
        Asignacion a = acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_03);
        if (d == null) {
            throw ErrorNegocio.campoObligatorio(ETIQUETA_NOMBRE, CAMPO_NOMBRE);
        }
        Valores nuevos = validar(d);
        List<Parte> partes = d.partes() == null ? null : validarPartes(d.partes());

        Huerto h = huertos.paraActualizar(huertoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        RevisionHuerto actual = vigente(huertoId);
        if (d.revisionEsperada() == null || d.revisionEsperada() != actual.getNumero()) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        boolean cambianDatos = !nuevos.normalizados().equals(valores(actual).normalizados());
        boolean cambianZonas = partes != null && configurar(huertoId, partes);
        if (!cambianDatos && !cambianZonas) {
            return gestion(h, actual, false);
        }

        RevisionHuerto r = revisiones.save(new RevisionHuerto(huertoId, actual.getNumero() + 1, datos(nuevos),
                a.getUsuarioId(), reloj.instant()));
        capturar(r);
        h.aplicar(r);
        boolean retirada = visibilidad.cerrar(huertoId, CausaRetiro.CAMBIO_DATO_REVISADO);
        return gestion(h, r, retirada);
    }

    /**
     * Primer huerto de una comunidad recién registrada (HU-023): huerto en borrador con su revisión 1, nombre y
     * ubicación administrativa. Lo invoca M2 dentro de su transacción de alta; la facultad ya se comprobó allí.
     */
    @Transactional
    public Long crearBorrador(Long comunidadId, Long registradoPor, String nombre, String provincia,
                              String parroquia) {
        Huerto h = new Huerto();
        h.setComunidadId(comunidadId);
        h.setLiderId(registradoPor);
        String zona = esGalapagos(provincia) ? ZONA_GALAPAGOS : ZONA_CONTINENTAL;
        h.setZonaHoraria(zona);
        h = huertos.save(h);
        RevisionHuerto r = revisiones.save(new RevisionHuerto(h.getId(), 1, new RevisionHuerto.Datos(nombre, null,
                provincia, parroquia, null, null, null, zona, null, null, null, null, null), registradoPor,
                reloj.instant()));
        h.aplicar(r);
        return h.getId();
    }

    // ---------------------------------------------------------------- envío y publicación

    /**
     * HU-047 y HU-050: envía la revisión vigente con sus respaldos. Requiere nombre, provincia y parroquia (MSG-04),
     * coordenadas (MSG-21) y al menos un respaldo fotográfico con su finalidad (MSG-04). Una revisión distinta de
     * la esperada o un envío abierto es MSG-34; la misma clave con otros datos, MSG-24.
     */
    @Transactional
    public ExpedienteEnviado enviar(Long huertoId, EnvioFicha e) {
        Asignacion a = acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_03);
        if (e == null || e.claveOperacion() == null) {
            throw ErrorNegocio.campoObligatorio("Clave de la operación", "claveOperacion");
        }
        List<FotoRespaldo> respaldos = respaldos(e.fotos());

        huertos.paraActualizar(huertoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        RevisionHuerto r = vigente(huertoId);
        if (e.revisionEsperada() == null || e.revisionEsperada() != r.getNumero()) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        exigirPresentable(r);
        exigirRespaldosDisponibles(huertoId, respaldos);

        ExpedienteHuerto x = revisionInstitucional.recibir(new EnvioRecibido(huertoId, r.getId(),
                e.claveOperacion(), respaldos, e.subsanaExpedienteId(), a.getUsuarioId(), a.getId()));
        return new ExpedienteEnviado(x.getId(), r.getNumero(), x.getNumeroEnvio(), x.getEnviadoEn(),
                x.getSubsanaExpedienteId(), estado(huertoId, r));
    }

    /**
     * HU-005: el líder confirma la publicación de la revisión vigente. Sin coordenadas, MSG-21; sin validación
     * vigente del MSP, MSG-32; una revisión distinta de la esperada, MSG-34.
     */
    @Transactional
    public HuertoGestion publicar(Long huertoId, SolicitudPublicacion s) {
        Asignacion a = acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_03);
        Huerto h = huertos.paraActualizar(huertoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        RevisionHuerto r = vigente(huertoId);
        if (s == null || s.revisionEsperada() == null || s.revisionEsperada() != r.getNumero()) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        if (!r.tieneCoordenadas()) {
            throw ErrorNegocio.de(Mensaje.MSG_21);
        }
        if (limpio(r.getNombre()) == null) {
            throw ErrorNegocio.campoObligatorio(ETIQUETA_NOMBRE, CAMPO_NOMBRE);
        }
        ValidacionVigente v = revisionInstitucional.validacionVigente(r.getId())
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_32));
        visibilidad.abrir(r, v.expedienteId(), v.decisionId(), a.getUsuarioId());
        return gestion(h, r, false);
    }

    // ---------------------------------------------------------------- apoyo

    RevisionHuerto vigente(Long huertoId) {
        return revisiones.findFirstByHuertoIdOrderByNumeroDesc(huertoId)
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
    }

    private EstadoFicha estado(Long huertoId, RevisionHuerto r) {
        return estado(visibilidad.esPublico(huertoId), revisionInstitucional.situacion(huertoId, r.getId()));
    }

    private static EstadoFicha estado(boolean publicado, SituacionFicha s) {
        if (publicado) {
            return EstadoFicha.PUBLICADO;
        }
        if (s.expedienteId() == null) {
            return EstadoFicha.BORRADOR;
        }
        return switch (s.estadoExpediente()) {
            case "VALIDADA" -> EstadoFicha.VALIDADO;
            case "OBSERVADA" -> EstadoFicha.OBSERVADO;
            case "REVOCADA" -> EstadoFicha.REVOCADO;
            default -> EstadoFicha.EN_REVISION;
        };
    }

    private HuertoGestion gestion(Huerto h, RevisionHuerto r, boolean retirada) {
        var c = comunidades.datos(h.getComunidadId()).orElseThrow();
        boolean publicado = visibilidad.esPublico(h.getId());
        SituacionFicha s = revisionInstitucional.situacion(h.getId(), r.getId());
        Valores v = valores(r);
        Caracteristicas k = v.caracteristicas();
        return new HuertoGestion(h.getId(), r.getNumero(), estado(publicado, s), publicado, retirada,
                s.observacion() == null ? null : Mensaje.MSG_33.texto(s.observacion()), s.expedienteObservadoId(),
                r.getNombre(), r.getDescripcion(), r.getProvincia(), r.getParroquia(), r.getDireccion(),
                r.getLatitud(), r.getLongitud(), r.getZonaHoraria(), r.getSuperficieM2(), r.getTipoHuerto(),
                r.getTipoCerca(), v.plantilla(), k.tipoSuelo(), k.fuenteAgua(), k.tecnicaRiego(), k.tipoAbono(),
                c.id(), c.nombre(), c.contactoResponsable());
    }

    private Valores validar(DatosFicha d) {
        String nombre = limpio(d.nombre());
        if (nombre == null) {
            throw ErrorNegocio.campoObligatorio(ETIQUETA_NOMBRE, CAMPO_NOMBRE);
        }
        if (d.superficieM2() != null && d.superficieM2().signum() < 0) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_05, "superficieM2");
        }
        boolean alguna = d.latitud() != null || d.longitud() != null;
        if (alguna && (!enRango(d.latitud(), LAT_MAX) || !enRango(d.longitud(), LON_MAX))) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_06, "coordenadas");
        }
        TipoHuerto tipo = enumerado(TipoHuerto.class, d.tipoHuerto(), "Tipo de huerto", "tipoHuerto");
        TipoCerca cerca = enumerado(TipoCerca.class, d.tipoCerca(), "Tipo de cerca", "tipoCerca");
        String provincia = limpio(d.provincia());
        // La fase lunar se evalúa en la hora local del huerto (AD-10, RN-09).
        String zona = esGalapagos(provincia) ? ZONA_GALAPAGOS : ZONA_CONTINENTAL;
        return new Valores(nombre, limpio(d.descripcion()), provincia, limpio(d.parroquia()), limpio(d.direccion()),
                d.latitud(), d.longitud(), zona, d.superficieM2(), tipo, cerca, limpio(d.plantilla()),
                new Caracteristicas(limpio(d.tipoSuelo()), limpio(d.fuenteAgua()), limpio(d.tecnicaRiego()),
                        limpio(d.tipoAbono())));
    }

    private Valores valores(RevisionHuerto r) {
        Croquis croquis = r.getCroquis() == null ? new Croquis(null) : json.readValue(r.getCroquis(), Croquis.class);
        Caracteristicas k = r.getCaracteristicas() == null ? new Caracteristicas(null, null, null, null)
                : json.readValue(r.getCaracteristicas(), Caracteristicas.class);
        return new Valores(r.getNombre(), r.getDescripcion(), r.getProvincia(), r.getParroquia(), r.getDireccion(),
                r.getLatitud(), r.getLongitud(), r.getZonaHoraria(), r.getSuperficieM2(), r.getTipoHuerto(),
                r.getTipoCerca(), limpio(croquis.plantilla()), k);
    }

    private RevisionHuerto.Datos datos(Valores v) {
        return new RevisionHuerto.Datos(v.nombre(), v.descripcion(), v.provincia(), v.parroquia(), v.direccion(),
                v.latitud(), v.longitud(), v.zonaHoraria(), v.superficieM2(), v.tipoHuerto(), v.tipoCerca(),
                json.writeValueAsString(new Croquis(v.plantilla())), json.writeValueAsString(v.caracteristicas()));
    }

    private List<Parte> validarPartes(List<ParteSolicitud> solicitadas) {
        List<Parte> partes = new ArrayList<>();
        Set<String> codigos = new HashSet<>();
        for (ParteSolicitud p : solicitadas) {
            String codigo = codigoValido(p, codigos);
            validarTipoYMedidas(p, codigo);
            String nombre = limpio(p.nombre());
            if (nombre != null && nombre.length() > 120) {
                nombre = nombre.substring(0, 120);
            }
            partes.add(new Parte(codigo, nombre, p.tipo(),
                    new Geometria(p.x(), p.y(), p.ancho(), p.largo(), p.alto())));
        }
        return partes;
    }

    /** Código presente, de hasta 20 caracteres y no repetido en la distribución. */
    private static String codigoValido(ParteSolicitud p, Set<String> usados) {
        String codigo = limpio(p == null ? null : p.codigo());
        if (codigo == null || codigo.length() > 20) {
            throw ErrorNegocio.campoObligatorio("Código de la parte (hasta 20 caracteres)", CAMPO_PARTES);
        }
        if (!usados.add(codigo)) {
            throw ErrorNegocio.campoObligatorio("Código de la parte sin repetir (" + codigo + ")", CAMPO_PARTES);
        }
        return codigo;
    }

    private static void validarTipoYMedidas(ParteSolicitud p, String codigo) {
        if (p.tipo() == null || !TIPOS_ZONA.contains(p.tipo())) {
            throw ErrorNegocio.campoObligatorio("Tipo de la parte " + codigo, CAMPO_PARTES);
        }
        if (p.x() == null || p.y() == null || !positivo(p.ancho()) || !positivo(p.largo())
                || (p.alto() != null && !positivo(p.alto()))) {
            throw ErrorNegocio.campoObligatorio("Posición y medidas mayores que 0 de la parte " + codigo, CAMPO_PARTES);
        }
    }

    /**
     * Aplica la distribución pedida a las zonas del huerto: crea, modifica, reactiva o retira por código. Una zona
     * con cultivos activos no se retira ni deja de ser cultivable (MSG-31). Devuelve si hubo cambios.
     */
    private boolean configurar(Long huertoId, List<Parte> partes) {
        Map<String, Zona> porCodigo = new HashMap<>();
        zonas.findByHuertoIdOrderByCodigo(huertoId).forEach(z -> porCodigo.put(z.getCodigo(), z));
        Set<String> pedidas = new LinkedHashSet<>();
        partes.forEach(p -> pedidas.add(p.codigo()));
        exigirSinCultivosAfectados(porCodigo.values(), partes);

        boolean cambio = false;
        for (Parte p : partes) {
            cambio |= aplicar(huertoId, porCodigo.get(p.codigo()), p);
        }
        for (Zona z : porCodigo.values()) {
            if (z.isActiva() && !pedidas.contains(z.getCodigo())) {
                z.retirar();
                cambio = true;
            }
        }
        zonas.flush();
        return cambio;
    }

    /** MSG-31: una zona activa con cultivos activos no se retira ni deja de ser cultivable. */
    private void exigirSinCultivosAfectados(java.util.Collection<Zona> actuales, List<Parte> partes) {
        for (Zona z : actuales) {
            if (!z.isActiva()) {
                continue;
            }
            Parte p = partes.stream().filter(x -> x.codigo().equals(z.getCodigo())).findFirst().orElse(null);
            boolean dejaDeSerCultivable = p == null
                    || (Zona.CULTIVO.equals(z.getTipo()) && !Zona.CULTIVO.equals(p.tipo()));
            if (dejaDeSerCultivable && tieneCultivosActivos(z.getId())) {
                throw ErrorNegocio.enCampo(Mensaje.MSG_31, CAMPO_PARTES);
            }
        }
    }

    /** Crea, modifica o reactiva la zona de la parte; devuelve si cambió algo. */
    private boolean aplicar(Long huertoId, Zona actual, Parte p) {
        Geometria g = conAlto(p, actual);
        if (actual != null && actual.isActiva() && Objects.equals(actual.getNombre(), p.nombre())
                && actual.getTipo().equals(p.tipo()) && geometria(actual).equals(g.normalizada())) {
            return false;
        }
        Zona z = actual == null ? new Zona(huertoId, p.codigo()) : actual;
        z.configurar(p.nombre(), p.tipo(), json.writeValueAsString(g));
        zonas.save(z);
        return true;
    }

    private Geometria conAlto(Parte p, Zona actual) {
        Geometria g = p.geometria();
        if (g.alto() != null) {
            return g;
        }
        BigDecimal alto = actual != null && actual.getTipo().equals(p.tipo()) ? geometria(actual).alto() : null;
        return new Geometria(g.x(), g.z(), g.ancho(), g.largo(),
                alto != null ? alto : ALTO_POR_TIPO.get(p.tipo()));
    }

    private Geometria geometria(Zona z) {
        return json.readValue(z.getGeometria(), Geometria.class).normalizada();
    }

    private void capturar(RevisionHuerto r) {
        for (Zona z : zonas.findByHuertoIdAndActivaTrueOrderByCodigo(r.getHuertoId())) {
            capturas.save(new ZonaRevisionHuerto(r.getId(), z));
        }
    }

    private boolean tieneCultivosActivos(Long zonaId) {
        return jdbc.sql("""
                        SELECT EXISTS (SELECT 1 FROM cultivo
                                        WHERE zona_id = :zona AND estado IN ('SEMBRADO', 'EN_CRECIMIENTO'))""")
                .param("zona", zonaId)
                .query(Boolean.class)
                .single();
    }

    private static void exigirPresentable(RevisionHuerto r) {
        if (limpio(r.getNombre()) == null) {
            throw ErrorNegocio.campoObligatorio(ETIQUETA_NOMBRE, CAMPO_NOMBRE);
        }
        if (limpio(r.getProvincia()) == null) {
            throw ErrorNegocio.campoObligatorio("Provincia", "provincia");
        }
        if (limpio(r.getParroquia()) == null) {
            throw ErrorNegocio.campoObligatorio("Parroquia", "parroquia");
        }
        if (!r.tieneCoordenadas()) {
            throw ErrorNegocio.de(Mensaje.MSG_21);
        }
    }

    private static List<FotoRespaldo> respaldos(List<FotoExpediente> fotos) {
        if (fotos == null || fotos.isEmpty()) {
            throw ErrorNegocio.campoObligatorio("Respaldo fotográfico", CAMPO_FOTOS);
        }
        Map<Long, FotoRespaldo> porFoto = new java.util.LinkedHashMap<>();
        for (FotoExpediente f : fotos) {
            String finalidad = limpio(f == null ? null : f.finalidad());
            if (f == null || f.fotoId() == null || finalidad == null) {
                throw ErrorNegocio.campoObligatorio("Finalidad de cada respaldo", CAMPO_FOTOS);
            }
            porFoto.put(f.fotoId(), new FotoRespaldo(f.fotoId(),
                    finalidad.length() > 80 ? finalidad.substring(0, 80) : finalidad));
        }
        return List.copyOf(porFoto.values());
    }

    /**
     * Los respaldos deben ser fotos cargadas para este fin: no pueden pertenecer a una planta, a una actividad ni
     * al expediente de otro huerto, de modo que un envío no expone fotos ajenas.
     */
    private void exigirRespaldosDisponibles(Long huertoId, List<FotoRespaldo> respaldos) {
        List<Long> ids = respaldos.stream().map(FotoRespaldo::fotoId).toList();
        long disponibles = jdbc.sql("""
                        SELECT count(*) FROM foto f
                         WHERE f.id IN (:ids)
                           AND NOT EXISTS (SELECT 1 FROM planta p WHERE p.foto_id = f.id)
                           AND NOT EXISTS (SELECT 1 FROM actividad_version v WHERE v.foto_id = f.id)
                           AND NOT EXISTS (SELECT 1 FROM expediente_huerto_foto ef
                                             JOIN expediente_huerto x ON x.id = ef.expediente_huerto_id
                                            WHERE ef.foto_id = f.id AND x.huerto_id <> :huerto)""")
                .param("ids", ids)
                .param("huerto", huertoId)
                .query(Long.class)
                .single();
        if (disponibles != ids.size()) {
            throw ErrorNegocio.campoObligatorio("Respaldo fotográfico cargado para esta ficha", CAMPO_FOTOS);
        }
    }

    private static <E extends Enum<E>> E enumerado(Class<E> tipo, String valor, String etiqueta, String campo) {
        String v = limpio(valor);
        if (v == null) {
            return null;
        }
        try {
            return Enum.valueOf(tipo, v);
        } catch (IllegalArgumentException ex) {
            throw ErrorNegocio.campoObligatorio(etiqueta, campo);
        }
    }

    static boolean esGalapagos(String provincia) {
        if (provincia == null) {
            return false;
        }
        String normal = Normalizer.normalize(provincia, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return normal.equalsIgnoreCase("Galapagos");
    }

    private static boolean enRango(BigDecimal valor, BigDecimal maximo) {
        return valor != null && valor.abs().compareTo(maximo) <= 0;
    }

    private static boolean positivo(BigDecimal b) {
        return b != null && b.signum() > 0;
    }

    static BigDecimal n(BigDecimal b) {
        return b == null ? null : b.stripTrailingZeros();
    }

    static String limpio(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
