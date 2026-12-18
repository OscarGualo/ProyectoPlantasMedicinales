package ec.epn.huertos.bodega;

import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.LiderSesion;
import ec.epn.huertos.acceso.ServicioAsignaciones;
import ec.epn.huertos.bodega.BodegaDtos.CondicionVista;
import ec.epn.huertos.bodega.BodegaDtos.EspacioVista;
import ec.epn.huertos.bodega.BodegaDtos.EtiquetaVista;
import ec.epn.huertos.bodega.BodegaDtos.LoteVista;
import ec.epn.huertos.bodega.BodegaDtos.MovimientoVista;
import ec.epn.huertos.bodega.BodegaDtos.NuevoEspacio;
import ec.epn.huertos.bodega.BodegaDtos.NuevoRecurso;
import ec.epn.huertos.bodega.BodegaDtos.RecursoVista;
import ec.epn.huertos.bodega.BodegaDtos.ResultadoMovimiento;
import ec.epn.huertos.bodega.BodegaDtos.SolicitudMovimiento;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.plantas.CatalogoDtos.FichaVista;
import ec.epn.huertos.plantas.ConsultaCatalogo;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Bodega del huerto (M9; HU-033, HU-060 a HU-063, HU-081; RV2-14 y RV2-15). Las existencias son entradas menos
 * salidas confirmadas en la unidad del recurso; un movimiento bloquea el recurso antes de leer el saldo, así dos
 * salidas concurrentes no dejan existencias negativas. Una clave de envío confirmada se aplica una sola vez.
 */
@Service
@RequiredArgsConstructor
public class ServicioBodega {

    private static final String CAMPO_CATEGORIAS = "categorias";
    private static final String CAMPO_ESPACIO_ID = "espacioId";
    private static final String CAMPO_CANTIDAD = "cantidad";

    static final Set<String> UNIDADES = Set.of("unidades", "g", "kg", "ml", "l");

    private final EspacioBodegaRepositorio espacios;
    private final EspacioBodegaCategoriaRepositorio categorias;
    private final RecursoBodegaRepositorio recursos;
    private final LoteRepositorio lotes;
    private final MovimientoBodegaRepositorio movimientos;
    private final AutorizacionAmbito acceso;
    private final ServicioAsignaciones asignaciones;
    private final ConsultaCatalogo catalogo;
    private final ConsultaOrigenLote origenes;
    private final JsonMapper json;
    private final Clock reloj;

    /** Origen que M7 entrega al confirmar un empaquetado (HU-081); se registra en la misma transacción. */
    public record OrigenLote(Long huertoId, Long empaquetadoVersionId, Long cosechaVersionId, Long plantaId,
                             String planta, BigDecimal peso, String unidad, String referencia,
                             LocalDate empaquetadoFecha, LocalDate caducidadFecha, Long autorId) {
    }

    // ---------------------------------------------------------------- espacios (HU-033)

    @Transactional(readOnly = true)
    public List<EspacioVista> espacios(Long huertoId) {
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_47);
        List<EspacioBodega> lista = espacios.findByHuertoIdOrderByCodigoAsc(huertoId);
        Map<Long, List<Categoria>> porEspacio = categoriasDe(lista);
        List<RecursoVista> todos = recursosDe(huertoId);
        return lista.stream().map(e -> vista(e, porEspacio.getOrDefault(e.getId(), List.of()),
                todos.stream().filter(r -> e.getId().equals(r.espacioId())).toList())).toList();
    }

    @Transactional
    public EspacioVista registrarEspacio(Long huertoId, NuevoEspacio d) {
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_03);
        String codigo = texto(d.codigo(), "Código del espacio", "codigo", 40);
        String nombre = texto(d.nombre(), "Nombre del espacio", "nombre", 120);
        FinalidadEspacio finalidad = enumerado(FinalidadEspacio.class, d.finalidad(), "Finalidad", "finalidad");
        String ubicacion = texto(d.ubicacion(), "Ubicación del espacio", "ubicacion", 500);
        Map<String, Boolean> condiciones = new LinkedHashMap<>();
        if (d.condiciones() != null) {
            for (Map.Entry<String, Boolean> c : d.condiciones().entrySet()) {
                if (!finalidad.condiciones().contains(c.getKey())) {
                    throw ErrorNegocio.campoObligatorio("Condiciones que correspondan a " + finalidad.etiqueta(),
                            "condiciones");
                }
                condiciones.put(c.getKey(), Boolean.TRUE.equals(c.getValue()));
            }
        }
        Set<Categoria> admitidas = EnumSet.noneOf(Categoria.class);
        for (String c : d.categorias() == null ? List.<String>of() : d.categorias()) {
            Categoria cat = enumerado(Categoria.class, c, "Categoría admitida", CAMPO_CATEGORIAS);
            if (!finalidad.admisibles().contains(cat)) {
                throw ErrorNegocio.campoObligatorio("Categorías admisibles en " + finalidad.etiqueta(), CAMPO_CATEGORIAS);
            }
            admitidas.add(cat);
        }
        if (finalidad != FinalidadEspacio.SECADO && admitidas.isEmpty()) {
            throw ErrorNegocio.campoObligatorio("Categorías que admite el espacio", CAMPO_CATEGORIAS);
        }
        if (espacios.existsByHuertoIdAndCodigoIgnoreCase(huertoId, codigo)) {
            throw ErrorNegocio.campoObligatorio("Código distinto de los espacios registrados", "codigo");
        }
        EspacioBodega e = espacios.saveAndFlush(new EspacioBodega(huertoId, codigo, nombre, finalidad, ubicacion,
                condiciones.isEmpty() ? null : json.writeValueAsString(condiciones)));
        admitidas.forEach(c -> categorias.save(new EspacioBodegaCategoria(e.getId(), c)));
        categorias.flush();
        return vista(e, List.copyOf(admitidas), List.of());
    }

    // ---------------------------------------------------------------- recursos (HU-060, HU-062)

    @Transactional(readOnly = true)
    public List<RecursoVista> recursos(Long huertoId) {
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_47);
        return recursosDe(huertoId);
    }

    @Transactional
    public RecursoVista registrarRecurso(Long huertoId, NuevoRecurso d) {
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_03);
        String nombre = texto(d.nombre(), "Nombre del recurso", "nombre", 150);
        Categoria categoria = enumerado(Categoria.class, d.categoria(), "Categoría", "categoria");
        if (categoria == Categoria.LOTE_EMPACADO) {
            throw ErrorNegocio.campoObligatorio("Categoría (los lotes se registran con su empaquetado)", "categoria");
        }
        String unidad = unidad(d.unidad());
        Long espacio = d.espacioId() == null ? null : espacioAdmisible(huertoId, d.espacioId(), categoria);
        RecursoBodega r = recursos.saveAndFlush(new RecursoBodega(huertoId, espacio, nombre, categoria, unidad,
                reloj.instant()));
        return recursosDe(huertoId).stream().filter(x -> x.id().equals(r.getId())).findFirst().orElseThrow();
    }

    /** HU-062: ubica un recurso o un lote en un espacio propio que admite su categoría. */
    @Transactional
    public RecursoVista ubicar(Long recursoId, Long espacioId) {
        acceso.actor();
        RecursoBodega r = recursos.bloquear(recursoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        acceso.exigirLiderazgoHuerto(r.getHuertoId(), Mensaje.MSG_03);
        if (espacioId == null) {
            throw ErrorNegocio.campoObligatorio("Espacio", CAMPO_ESPACIO_ID);
        }
        r.ubicarEn(espacioAdmisible(r.getHuertoId(), espacioId, r.getCategoria()));
        recursos.flush();
        return recursosDe(r.getHuertoId()).stream().filter(x -> x.id().equals(r.getId())).findFirst().orElseThrow();
    }

    // ---------------------------------------------------------------- movimientos (HU-061)

    @Transactional(readOnly = true)
    public List<MovimientoVista> movimientos(Long recursoId) {
        RecursoBodega r = recursos.findById(recursoId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        acceso.exigirLiderazgoHuerto(r.getHuertoId(), Mensaje.MSG_47);
        Map<Long, String> autores = new java.util.HashMap<>();
        return movimientos.findByRecursoIdOrderByConfirmadoEnDescIdDesc(recursoId).stream()
                .map(m -> vista(m, autores)).toList();
    }

    @Transactional
    public ResultadoMovimiento registrarMovimiento(Long huertoId, SolicitudMovimiento s) {
        LiderSesion lider = acceso.actor();
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_03);
        if (s.recursoId() == null) {
            throw ErrorNegocio.campoObligatorio("Recurso", "recursoId");
        }
        TipoMovimiento tipo = enumerado(TipoMovimiento.class, s.tipo(), "Tipo de movimiento", "tipo");
        UUID clave = clave(s.claveEnvio());
        // El bloqueo del recurso serializa los movimientos y los reintentos de una misma clave.
        RecursoBodega r = recursos.bloquear(s.recursoId()).filter(x -> x.getHuertoId().equals(huertoId))
                .orElseThrow(() -> ErrorNegocio.campoObligatorio("Recurso del huerto", "recursoId"));
        if (s.cantidad() == null || s.cantidad().signum() <= 0) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_37, CAMPO_CANTIDAD);
        }
        BigDecimal cantidad = s.cantidad().stripTrailingZeros();
        if (cantidad.scale() > 3) {
            throw ErrorNegocio.campoObligatorio("Cantidad con hasta tres decimales", CAMPO_CANTIDAD);
        }
        if (!r.aceptaUnidad(s.unidad() == null ? null : s.unidad().trim())) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_55, "unidad", r.getUnidad(), r.getNombre());
        }
        String motivo = texto(s.motivo(), "Motivo del movimiento", "motivo", 200);
        String huella = huella(r.getId().toString(), tipo.name(), cantidad.toPlainString(), r.getUnidad(), motivo);

        Optional<MovimientoBodega> previo = movimientos.findByClaveEnvio(clave);
        if (previo.isPresent()) {
            MovimientoBodega m = previo.get();
            if (!m.getHuellaEnvio().equals(huella) || !m.getAutorId().equals(lider.id())) {
                throw ErrorNegocio.de(Mensaje.MSG_24);
            }
            return new ResultadoMovimiento(vista(m, new java.util.HashMap<>()), movimientos.existencias(r.getId()),
                    false);
        }
        BigDecimal saldo = movimientos.existencias(r.getId());
        if (tipo == TipoMovimiento.SALIDA && cantidad.compareTo(saldo) > 0) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_35, CAMPO_CANTIDAD, r.getNombre());
        }
        MovimientoBodega m;
        try {
            m = movimientos.saveAndFlush(new MovimientoBodega(r.getId(), tipo, cantidad, r.getUnidad(), motivo, clave,
                    huella, lider.id(), reloj.instant()));
        } catch (DataIntegrityViolationException e) {
            throw ErrorNegocio.de(Mensaje.MSG_24);
        }
        return new ResultadoMovimiento(vista(m, new java.util.HashMap<>()), saldo.add(m.cantidadConSigno()), true);
    }

    public BigDecimal existencias(Long recursoId) {
        return movimientos.existencias(recursoId);
    }

    // ---------------------------------------------------------------- lotes (HU-081, HU-062, HU-063)

    /**
     * HU-081: el empaquetado confirmado crea su lote, su recurso «lote empacado» y la entrada del peso inicial. Se
     * llama dentro de la transacción del hecho; un error revierte también el empaquetado.
     */
    @Transactional
    public Lote registrarLote(OrigenLote o) {
        Long ficha = catalogo.fichaVersionDePlanta(o.plantaId())
                .orElseThrow(() -> ErrorNegocio.enCampo(Mensaje.MSG_36, "cultivoId"));
        String unidad = unidad(o.unidad());
        if (o.peso() == null || o.peso().signum() <= 0) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_37, "datos.peso");
        }
        if (o.caducidadFecha() != null && o.caducidadFecha().isBefore(o.empaquetadoFecha())) {
            throw ErrorNegocio.campoObligatorio("Caducidad posterior al empaquetado", "datos.caducidad");
        }
        String referencia = o.referencia() == null || o.referencia().isBlank()
                ? "L-" + o.empaquetadoFecha().format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + o.empaquetadoVersionId()
                : o.referencia().trim();
        if (referencia.length() > 60) {
            throw ErrorNegocio.campoObligatorio("Referencia del lote (hasta 60 caracteres)", "datos.referenciaLote");
        }
        if (lotes.existsByHuertoIdAndReferenciaIgnoreCase(o.huertoId(), referencia)) {
            throw ErrorNegocio.campoObligatorio("Referencia del lote distinta de las registradas", "datos.referenciaLote");
        }
        RecursoBodega r = recursos.saveAndFlush(new RecursoBodega(o.huertoId(), null,
                "Lote " + referencia + " · " + o.planta(), Categoria.LOTE_EMPACADO, unidad, reloj.instant()));
        Lote l = lotes.saveAndFlush(new Lote(o.huertoId(), r.getId(), referencia, o.empaquetadoVersionId(),
                o.cosechaVersionId(), ficha, o.peso(), o.empaquetadoFecha(), o.caducidadFecha()));
        UUID clave = UUID.nameUUIDFromBytes(("lote:" + o.empaquetadoVersionId()).getBytes(StandardCharsets.UTF_8));
        String motivo = "Empaquetado del lote " + referencia;
        movimientos.saveAndFlush(new MovimientoBodega(r.getId(), TipoMovimiento.ENTRADA, o.peso(), unidad, motivo,
                clave, huella(r.getId().toString(), "ENTRADA", o.peso().toPlainString(), unidad, motivo),
                o.autorId(), reloj.instant()));
        return l;
    }

    /** Lote registrado por un empaquetado (para la vista del hecho en M7). */
    @Transactional(readOnly = true)
    public Optional<Long> loteDeEmpaquetado(Long empaquetadoVersionId) {
        return lotes.findByEmpaquetadoVersionId(empaquetadoVersionId).map(Lote::getId);
    }

    @Transactional(readOnly = true)
    public List<LoteVista> lotes(Long huertoId) {
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_47);
        Map<Long, RecursoVista> porRecurso = recursosDe(huertoId).stream()
                .collect(Collectors.toMap(RecursoVista::id, Function.identity()));
        LocalDate hoy = LocalDate.now(reloj.withZone(acceso.zonaHorariaHuerto(huertoId)));
        return lotes.findByHuertoIdOrderByEmpaquetadoFechaDescIdDesc(huertoId).stream()
                .map(l -> vista(l, porRecurso.get(l.getRecursoId()), hoy)).toList();
    }

    /** HU-063 CA-02: la etiqueta usa la versión de ficha del lote, aunque el catálogo tenga una versión más nueva. */
    @Transactional(readOnly = true)
    public EtiquetaVista etiqueta(Long loteId) {
        Lote l = lotes.findById(loteId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        acceso.exigirLiderazgoHuerto(l.getHuertoId(), Mensaje.MSG_47);
        LocalDate hoy = LocalDate.now(reloj.withZone(acceso.zonaHorariaHuerto(l.getHuertoId())));
        RecursoVista r = recursosDe(l.getHuertoId()).stream().filter(x -> x.id().equals(l.getRecursoId()))
                .findFirst().orElseThrow();
        LoteVista lv = vista(l, r, hoy);
        FichaVista f = catalogo.vistaVersion(l.getFichaVersionId()).orElseThrow();
        boolean actualizada = catalogo.fichaVigente(f.codigo())
                .map(v -> !v.getId().equals(l.getFichaVersionId())).orElse(false);
        String huerto = acceso.huertosGestionados(acceso.actor().id()).stream()
                .filter(h -> h.id().equals(l.getHuertoId())).map(h -> h.nombre()).findFirst().orElse(null);
        return new EtiquetaVista(lv, huerto, f.codigo(), f.version(), f.versionReferencia(), f.nombreComun(),
                f.nombreCientifico(), f.familia(), f.usos(), f.advertencias(), f.dosificacionEtiqueta(),
                f.fuente() == null ? null : f.fuente().titulo(), f.fuente() == null ? null : f.fuente().institucion(),
                f.fuente() == null ? null : f.fuente().anio(), f.fuente() == null ? null : f.fuente().url(),
                f.activo(), actualizada);
    }

    // ---------------------------------------------------------------- apoyo

    private LoteVista vista(Lote l, RecursoVista r, LocalDate hoy) {
        String estado = null;
        if (l.getCaducidadFecha() != null) {
            estado = l.getCaducidadFecha().isBefore(hoy) ? "VENCIDA" : "VIGENTE";
        }
        return new LoteVista(l.getId(), l.getReferencia(), l.getRecursoId(), r.espacioId(), r.espacio(),
                l.getPesoInicial(), r.unidad(), r.existencias(), l.getEmpaquetadoFecha(), l.getCaducidadFecha(),
                estado, l.getCaducidadFecha() == null ? Mensaje.MSG_48.texto() : null,
                origenes.origen(l.getCosechaVersionId(), l.getEmpaquetadoVersionId()).orElse(null),
                l.getFichaVersionId());
    }

    private List<RecursoVista> recursosDe(Long huertoId) {
        List<RecursoBodega> lista = recursos.findByHuertoIdOrderByCategoriaAscNombreAscIdAsc(huertoId);
        if (lista.isEmpty()) {
            return List.of();
        }
        Map<Long, BigDecimal> saldos = movimientos.existenciasDe(lista.stream().map(RecursoBodega::getId).toList())
                .stream().collect(Collectors.toMap(x -> (Long) x[0], x -> (BigDecimal) x[1]));
        Map<Long, String> nombres = espacios.findByHuertoIdOrderByCodigoAsc(huertoId).stream()
                .collect(Collectors.toMap(EspacioBodega::getId, e -> e.getCodigo() + " · " + e.getNombre()));
        List<RecursoVista> vistas = new ArrayList<>();
        for (RecursoBodega r : lista) {
            vistas.add(new RecursoVista(r.getId(), r.getNombre(), r.getCategoria().name(), r.getCategoria().etiqueta(),
                    r.getUnidad(), r.getEspacioId(), r.getEspacioId() == null ? null : nombres.get(r.getEspacioId()),
                    saldos.getOrDefault(r.getId(), BigDecimal.ZERO).stripTrailingZeros(),
                    r.getCategoria() == Categoria.LOTE_EMPACADO
                            ? lotes.findByRecursoId(r.getId()).map(Lote::getId).orElse(null) : null,
                    r.getRegistradoEn()));
        }
        return vistas;
    }

    private Long espacioAdmisible(Long huertoId, Long espacioId, Categoria categoria) {
        EspacioBodega e = espacios.findByIdAndHuertoId(espacioId, huertoId)
                .orElseThrow(() -> ErrorNegocio.campoObligatorio("Espacio del huerto", CAMPO_ESPACIO_ID));
        if (!categorias.existsByEspacioIdAndCategoria(e.getId(), categoria)) {
            throw ErrorNegocio.campoObligatorio("Espacio que admita " + categoria.etiqueta().toLowerCase(), CAMPO_ESPACIO_ID);
        }
        return e.getId();
    }

    private Map<Long, List<Categoria>> categoriasDe(List<EspacioBodega> lista) {
        if (lista.isEmpty()) {
            return Map.of();
        }
        return categorias.findByEspacioIdIn(lista.stream().map(EspacioBodega::getId).toList()).stream()
                .collect(Collectors.groupingBy(EspacioBodegaCategoria::getEspacioId,
                        Collectors.mapping(EspacioBodegaCategoria::getCategoria, Collectors.toList())));
    }

    @SuppressWarnings("unchecked")
    private EspacioVista vista(EspacioBodega e, List<Categoria> admitidas, List<RecursoVista> contenido) {
        Map<String, Object> declaradas = e.getCondicionesDeclaradas() == null ? Map.of()
                : json.readValue(e.getCondicionesDeclaradas(), Map.class);
        List<CondicionVista> condiciones = e.getFinalidad().condiciones().stream()
                .map(c -> new CondicionVista(c, FinalidadEspacio.enunciado(c), Boolean.TRUE.equals(declaradas.get(c))))
                .toList();
        return new EspacioVista(e.getId(), e.getCodigo(), e.getNombre(), e.getFinalidad().name(),
                e.getFinalidad().etiqueta(), e.getUbicacion(), condiciones,
                admitidas.stream().sorted().map(Enum::name).toList(), contenido);
    }

    private MovimientoVista vista(MovimientoBodega m, Map<Long, String> autores) {
        return new MovimientoVista(m.getId(), m.getRecursoId(), m.getTipo().name(), m.getCantidad().stripTrailingZeros(),
                m.getUnidad(), m.getMotivo(), autores.computeIfAbsent(m.getAutorId(), asignaciones::nombreDeCuenta),
                m.getConfirmadoEn());
    }

    private static String unidad(String u) {
        String v = u == null ? null : u.trim();
        if (v == null || !UNIDADES.contains(v)) {
            throw ErrorNegocio.campoObligatorio("Unidad (unidades, g, kg, ml o l)", "unidad");
        }
        return v;
    }

    private static String texto(String v, String nombre, String campo, int max) {
        String t = v == null ? null : v.trim();
        if (t == null || t.isEmpty()) {
            throw ErrorNegocio.campoObligatorio(nombre, campo);
        }
        if (t.length() > max) {
            throw ErrorNegocio.campoObligatorio(nombre + " (hasta " + max + " caracteres)", campo);
        }
        return t;
    }

    private static <E extends Enum<E>> E enumerado(Class<E> tipo, String v, String nombre, String campo) {
        try {
            return Enum.valueOf(tipo, Objects.requireNonNull(v).trim());
        } catch (RuntimeException e) {
            throw ErrorNegocio.campoObligatorio(nombre, campo);
        }
    }

    private static UUID clave(String v) {
        try {
            return UUID.fromString(Objects.requireNonNull(v));
        } catch (RuntimeException e) {
            throw ErrorNegocio.campoObligatorio("Clave de envío", "claveEnvio");
        }
    }

    private static String huella(String... campos) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (String c : campos) {
                byte[] b = c.getBytes(StandardCharsets.UTF_8);
                digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(b.length).array());
                digest.update(b);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
