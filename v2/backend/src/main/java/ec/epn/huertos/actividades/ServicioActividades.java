package ec.epn.huertos.actividades;

import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.LiderSesion;
import ec.epn.huertos.acceso.ServicioAsignaciones;
import ec.epn.huertos.actividades.ActividadDtos.ActividadVista;
import ec.epn.huertos.actividades.ActividadDtos.ChecklistVista;
import ec.epn.huertos.actividades.ActividadDtos.CondicionVista;
import ec.epn.huertos.actividades.ActividadDtos.CorreccionActividad;
import ec.epn.huertos.actividades.ActividadDtos.FotoEvidencia;
import ec.epn.huertos.actividades.ActividadDtos.HechoVista;
import ec.epn.huertos.actividades.ActividadDtos.HistorialActividad;
import ec.epn.huertos.actividades.ActividadDtos.ItemVista;
import ec.epn.huertos.actividades.ActividadDtos.RegistroActividad;
import ec.epn.huertos.actividades.ActividadDtos.RevisionVista;
import ec.epn.huertos.actividades.ActividadDtos.SolicitudChecklist;
import ec.epn.huertos.actividades.ActividadDtos.VinculoVista;
import ec.epn.huertos.actividades.SiembraDtos.BitacoraVista;
import ec.epn.huertos.actividades.SiembraDtos.CorreccionSolicitud;
import ec.epn.huertos.actividades.SiembraDtos.HistorialVista;
import ec.epn.huertos.actividades.SiembraDtos.SiembraSolicitud;
import ec.epn.huertos.actividades.SiembraDtos.SiembraVista;
import ec.epn.huertos.actividades.SiembraDtos.VersionVista;
import ec.epn.huertos.comun.BloqueoHuerto;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.comun.SolicitudInvalida;
import ec.epn.huertos.bodega.ServicioBodega;
import ec.epn.huertos.cultivos.CultivoVista;
import ec.epn.huertos.cultivos.ServicioCultivos;
import ec.epn.huertos.fotos.ImagenValidada;
import ec.epn.huertos.fotos.ServicioFotos;
import ec.epn.huertos.huertos.HuertoDtos.ZonaVista;
import ec.epn.huertos.huertos.ServicioHuertos;
import ec.epn.huertos.huertos.Zona;
import ec.epn.huertos.luna.CondicionLunar;
import ec.epn.huertos.luna.ContextoEvaluacion;
import ec.epn.huertos.luna.EvaluacionLunar;
import ec.epn.huertos.luna.ServicioEvaluacionLunar;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.json.JsonMapper;

import java.time.Clock;
import java.time.Instant;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Ciclo agrícola por etapas (M7; HU-014 a HU-017, HU-029 a HU-032, HU-042, HU-055, HU-056, HU-076 a HU-082): registro
 * con evidencia y datos de etapa, corrección versionada, condición lunar persistida, checklist, bitácora, calendario de
 * hechos y galería. La siembra de V1 conserva sus rutas como un caso de la etapa SIEMBRA.
 */
@Service
@RequiredArgsConstructor
public class ServicioActividades implements ConsultaRespaldos {

    private static final String CAMPO_PREPARACION_ID = "preparacionId";
    private static final String CAMPO_BANO_ID = "banoId";
    private static final String CAMPO_COSECHA_ID = "cosechaId";
    private static final String VALOR_CALCULADA = "CALCULADA";
    private static final String VALOR_NO_CONFORME = "NO_CONFORME";
    private static final String VALOR_CONFORME = "CONFORME";
    private static final String VALOR_PENDIENTE = "PENDIENTE";
    private static final String VALOR_DECLARADA = "DECLARADA";
    private static final String CAMPO_FECHA_HECHO = "fechaHecho";

    private static final DateTimeFormatter FECHA_LOCAL = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
    private static final int MOTIVO_MAXIMO = 500;
    private static final int DESCRIPCION_MAXIMA = 2000;
    private static final String NO_APLICA = "La condición lunar no aplica a esta etapa (RV2-11.2).";

    private final ActividadRepositorio actividades;
    private final ActividadVersionRepositorio versiones;
    private final DetalleEtapaRepositorio detalles;
    private final VinculoActividadRepositorio vinculos;
    private final FotoPublicacionRepositorio publicaciones;
    private final ClipRepositorio clips;
    private final ServicioBodega bodega;
    private final ServicioCultivos cultivos;
    private final ServicioHuertos huertos;
    private final ServicioAsignaciones cuentas;
    private final AutorizacionAmbito acceso;
    private final ServicioFotos fotos;
    private final ServicioEvaluacionLunar lunar;
    private final ServicioChecklist checklist;
    private final ValidadorEtapa validador;
    private final JsonMapper json;
    private final Clock reloj;
    private final JdbcClient jdbc;
    private final ApplicationEventPublisher eventos;
    private final BloqueoHuerto bloqueo;

    /** Resultado del registro: {@code creada} es falso cuando el envío repetía una clave ya registrada. */
    public record Registro(ActividadVista actividad, SiembraVista siembra, boolean creada) {
    }

    /** Siembra vigente de un huerto publicado, para el reto (HU-018), con su condición en la zona del huerto. */
    public record SiembraVigente(Long actividadId, Long huertoId, String planta, String zona, Instant fechaHecho,
                                 String fechaHechoLocal, Long fotoId, CondicionLunar condicion, boolean fotoPublica) {
        public SiembraVigente(Long actividadId, Long huertoId, String planta, String zona, Instant fechaHecho,
                              String fechaHechoLocal, Long fotoId, CondicionLunar condicion) {
            this(actividadId, huertoId, planta, zona, fechaHecho, fechaHechoLocal, fotoId, condicion, false);
        }
    }

    private record Antecedente(Actividad actividad, ActividadVersion version, String tipo) {
    }

    // ================================================================ registro

    /** RegistroActividad sobre un huerto que lidera la cuenta (HU-029 CA-02); fuera de su ámbito, MSG-03. */
    @Transactional
    public Registro registrar(Long huertoId, RegistroActividad r, MultipartFile foto) {
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_03);
        return registrarEn(huertoId, Etapa.desde(r == null ? null : r.etapa()), r, foto);
    }

    /** HU-014 (contrato de V1): siembra sobre un cultivo propio; un cultivo ajeno es MSG-19. */
    @Transactional
    public Registro registrarSiembra(Long cultivoId, SiembraSolicitud s, MultipartFile foto) {
        Long huertoId = huertoDeCultivoPropio(cultivoId);
        String datos = json.writeValueAsString(s.tecnica() == null ? Map.of() : Map.of("tecnica", s.tecnica()));
        RegistroActividad r = new RegistroActividad(Etapa.SIEMBRA.name(), cultivoId, null, s.fechaHecho(),
                s.descripcion(), datos, null, null, null, null, s.claveEnvio());
        return registrarEn(huertoId, Etapa.SIEMBRA, r, foto);
    }

    /**
     * Orden de la figura 5 del doc 06, ampliado a las etapas: ámbito (MSG-19, MSG-09, MSG-29), clave, fecha, datos de
     * etapa (MSG-04), foto (MSG-04, MSG-07), envío repetido (MSG-24), fecha futura (MSG-08), antecedentes y guardado
     * en una sola transacción (MSG-11, MSG-27) junto con su evaluación lunar.
     */
    private Registro registrarEn(Long huertoId, Etapa etapa, RegistroActividad r, MultipartFile foto) {
        LiderSesion lider = acceso.actor();
        bloqueo.ciclo(huertoId);
        Ubicacion ubicacion = ubicacion(huertoId, etapa, r);
        Long cultivoId = ubicacion.cultivoId();
        Long zonaId = ubicacion.zonaId();
        UUID clave = clave(r.claveEnvio());
        ZoneId zona = huertos.zonaHoraria(huertoId);
        LocalDateTime fechaLocal = fechaLocal(r.fechaHecho());
        Instant fechaHecho = fechaLocal.atZone(zona).toInstant();
        ValidadorEtapa.Datos d = validador.validar(etapa, r.datos(), r.parteCosechada());
        String descripcion = descripcion(r.descripcion());
        if (!ServicioFotos.presente(foto)) {
            throw ErrorNegocio.campoObligatorio("Fotografía", "foto");
        }
        ImagenValidada imagen = fotos.validar(foto);
        String huella = HuellaEnvio.de(etapa.name(), huertoId.toString(), Objects.toString(cultivoId, null),
                Objects.toString(zonaId, null), fechaLocal.toString(), descripcion, d.json(), d.parteCosechada(),
                Objects.toString(r.preparacionId(), null), Objects.toString(r.banoId(), null),
                Objects.toString(r.cosechaId(), null), imagen.sha256());

        // Serializa la clave incluso antes de que exista la fila; PostgreSQL libera el bloqueo al cerrar la transacción.
        jdbc.sql("SELECT 1 FROM pg_advisory_xact_lock(hashtextextended(:clave, 0))")
                .param("clave", clave.toString()).query(Integer.class).single();
        Optional<Actividad> existente = actividades.findByClaveEnvio(clave);
        if (existente.isPresent()) {
            return reintento(existente.get(), huertoId, lider.id(), huella);
        }

        Instant ahora = reloj.instant();
        if (fechaHecho.isAfter(ahora)) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_08, CAMPO_FECHA_HECHO);
        }
        List<Antecedente> antecedentes = antecedentes(etapa, huertoId, cultivoId, zonaId, r, fechaHecho);
        Long fotoId = guardarFoto(imagen);
        Long lista = checklist.listaVigente(etapa, ahora).orElse(null);
        Actividad a;
        ActividadVersion v;
        try {
            a = actividades.save(Actividad.nueva(etapa, huertoId, cultivoId, clave, huella, lider.id(), ahora));
            v = versiones.saveAndFlush(ActividadVersion.primera(a.getId(), fechaHecho, d.tecnica(), descripcion,
                    fotoId, lider.id(), ahora));
            detalles.saveAndFlush(new DetalleEtapa(v.getId(), huertoId, cultivoId, zonaId, zona.getId(), lista,
                    d.parteCosechada(), d.json()));
            for (Antecedente x : antecedentes) {
                vinculos.save(new VinculoActividad(v.getId(), x.version().getId(), huertoId, x.tipo()));
            }
            vinculos.flush();
        } catch (DataAccessException e) {
            // Excepción durante la escritura: el proxy revierte la transacción antes de contestar.
            throw ErrorNegocio.de(Mensaje.MSG_27);
        }
        lunar.evaluarYGuardar(new ContextoEvaluacion(v.getId(), etapa, fechaHecho, zona, d.parteCosechada()));
        if (etapa == Etapa.EMPAQUETADO) {
            registrarLote(huertoId, cultivoId, v, antecedentes, d, fechaLocal.toLocalDate(), lider.id());
        }
        eventos.publishEvent(new HechoActualizado(a.getId(), huertoId, a.getCultivoId(), lider.id(), "Nuevo hecho del ciclo"));
        return registro(a, v, true);
    }

    /** Cultivo y zona del hecho: zona de cultivo vigente (etapas de zona) o cultivo propio del huerto. */
    private record Ubicacion(Long cultivoId, Long zonaId) {
    }

    private Ubicacion ubicacion(Long huertoId, Etapa etapa, RegistroActividad r) {
        if (etapa.deZona()) {
            ZonaVista z = huertos.zonaVigente(r.zonaId(), huertoId)
                    .orElseThrow(() -> ErrorNegocio.enCampo(Mensaje.MSG_09, "zonaId"));
            if (!Zona.CULTIVO.equals(z.tipo())) {
                throw ErrorNegocio.enCampo(Mensaje.MSG_29, "zonaId");
            }
            return new Ubicacion(null, z.id());
        }
        if (r.cultivoId() == null) {
            throw ErrorNegocio.campoObligatorio("Cultivo", "cultivoId");
        }
        if (!huertoId.equals(cultivos.huertoDe(r.cultivoId()).orElse(null))) {
            throw ErrorNegocio.de(Mensaje.MSG_19);
        }
        return new Ubicacion(r.cultivoId(), cultivos.vista(r.cultivoId()).zonaId());
    }

    /** Reenvío con la misma clave (MSG-24 si cambia algo): devuelve el hecho ya guardado sin duplicarlo. */
    private Registro reintento(Actividad a, Long huertoId, Long liderId, String huella) {
        if (!Objects.equals(a.getHuertoId(), huertoId) || !Objects.equals(a.getAutorId(), liderId)
                || !huella.equals(a.getHuellaEnvio())) {
            throw ErrorNegocio.de(Mensaje.MSG_24);
        }
        ActividadVersion original = versiones.findByActividadIdAndNumero(a.getId(), 1).orElseThrow();
        return registro(a, original, false);
    }

    /** Versión 1 del hecho: el lote queda ligado al empaquetado con que se registró. */
    private Long primeraVersion(Actividad a) {
        return versiones.findByActividadIdAndNumero(a.getId(), 1).map(ActividadVersion::getId).orElse(null);
    }

    /** HU-081: el empaquetado confirmado crea su lote en la bodega, en la misma transacción. */
    private void registrarLote(Long huertoId, Long cultivoId, ActividadVersion v, List<Antecedente> antecedentes,
                               ValidadorEtapa.Datos d, LocalDate fecha, Long autorId) {
        Long cosecha = antecedentes.stream().filter(x -> VinculoActividad.COSECHA_DE_ORIGEN.equals(x.tipo()))
                .map(x -> x.version().getId()).findFirst().orElseThrow();
        CultivoVista c = cultivos.vista(cultivoId);
        Map<String, Object> m = d.mapa();
        Object caducidad = m.get("caducidad");
        bodega.registrarLote(new ServicioBodega.OrigenLote(huertoId, v.getId(), cosecha, c.plantaId(), c.planta(),
                new BigDecimal(m.get("peso").toString()), (String) m.get("unidad"), (String) m.get("referenciaLote"),
                fecha, caducidad == null ? null : LocalDate.parse(caducidad.toString()), autorId));
    }

    /** Antecedentes de la etapa, fijados a su versión vigente y comprobados en ámbito, etapa y secuencia. */
    private List<Antecedente> antecedentes(Etapa etapa, Long huertoId, Long cultivoId, Long zonaId,
                                           RegistroActividad r, Instant fechaHecho) {
        return switch (etapa) {
            case SIEMBRA -> preparacionDeSiembra(r.preparacionId(), huertoId, zonaId, fechaHecho);
            case COSECHA -> banoDeCosecha(r.banoId(), huertoId, cultivoId, fechaHecho);
            case LIMPIEZA, SECADO, EMPAQUETADO -> {
                if (r.cosechaId() == null) {
                    throw ErrorNegocio.campoObligatorio("Cosecha de origen", CAMPO_COSECHA_ID);
                }
                yield List.of(delCultivo(antecedente(r.cosechaId(), huertoId, Etapa.COSECHA,
                        VinculoActividad.COSECHA_DE_ORIGEN, "Cosecha de origen del mismo cultivo", CAMPO_COSECHA_ID,
                        fechaHecho), cultivoId, "Cosecha de origen del mismo cultivo", CAMPO_COSECHA_ID));
            }
            // Preparación, cuidado y baño previo no se apoyan en otro hecho.
            default -> List.of();
        };
    }

    /** Siembra: la preparación es opcional, pero si se indica debe ser de la misma zona. */
    private List<Antecedente> preparacionDeSiembra(Long preparacionId, Long huertoId, Long zonaId,
                                                   Instant fechaHecho) {
        if (preparacionId == null) {
            return List.of();
        }
        Antecedente p = antecedente(preparacionId, huertoId, Etapa.PREPARACION,
                VinculoActividad.PREPARACION_DE_SIEMBRA, "Preparación de la zona del cultivo",
                CAMPO_PREPARACION_ID, fechaHecho);
        Long zonaPreparada = detalles.findById(p.version().getId()).map(DetalleEtapa::getZonaId).orElse(null);
        if (!Objects.equals(zonaPreparada, zonaId)) {
            throw ErrorNegocio.campoObligatorio("Preparación de la zona del cultivo", CAMPO_PREPARACION_ID);
        }
        return List.of(p);
    }

    /** Cosecha: el baño previo es opcional, pero si se indica debe ser del mismo cultivo. */
    private List<Antecedente> banoDeCosecha(Long banoId, Long huertoId, Long cultivoId, Instant fechaHecho) {
        if (banoId == null) {
            return List.of();
        }
        return List.of(delCultivo(antecedente(banoId, huertoId, Etapa.BANO_PREVIO,
                VinculoActividad.BANO_DE_COSECHA, "Baño previo del mismo cultivo", CAMPO_BANO_ID, fechaHecho),
                cultivoId, "Baño previo del mismo cultivo", CAMPO_BANO_ID));
    }

    private Antecedente antecedente(Long actividadId, Long huertoId, Etapa esperada, String tipo, String etiqueta,
                                    String campo, Instant fechaHecho) {
        Actividad a = actividades.findById(actividadId)
                .filter(x -> x.getHuertoId().equals(huertoId) && x.etapa() == esperada)
                .orElseThrow(() -> ErrorNegocio.campoObligatorio(etiqueta, campo));
        ActividadVersion v = versiones.vigente(a.getId());
        if (v.getFechaHecho().isAfter(fechaHecho)) {
            throw ErrorNegocio.campoObligatorio(etiqueta + " anterior al hecho", campo);
        }
        return new Antecedente(a, v, tipo);
    }

    private static Antecedente delCultivo(Antecedente x, Long cultivoId, String etiqueta, String campo) {
        if (!Objects.equals(x.actividad().getCultivoId(), cultivoId)) {
            throw ErrorNegocio.campoObligatorio(etiqueta, campo);
        }
        return x;
    }

    // ================================================================ corrección

    /** HU-016 (contrato de V1, siembra): fecha y foto opcionales con motivo. */
    @Transactional
    public Registro corregirSiembra(Long actividadId, CorreccionSolicitud s, MultipartFile foto) {
        return aplicarCorreccion(actividadId, new CorreccionActividad(s == null ? null : s.fechaHecho(),
                s == null ? null : s.motivo(), s == null ? null : s.versionBase(), null, null, null,
                s == null ? null : s.claveEnvio()), foto);
    }

    /**
     * HU-016: crea la versión siguiente con motivo sobre {@code versionBase}: autoridad (MSG-03), motivo (MSG-12),
     * fecha (MSG-08), foto opcional (MSG-07) y versión superada (MSG-25 en siembra, MSG-50 en otra etapa). Reevalúa
     * la condición lunar y deja pendientes los controles del checklist que dependen de lo que cambió.
     */
    @Transactional
    public Registro corregir(Long actividadId, CorreccionActividad c, MultipartFile foto) {
        return aplicarCorreccion(actividadId, c, foto);
    }

    private Registro aplicarCorreccion(Long actividadId, CorreccionActividad c, MultipartFile foto) {
        Actividad a = actividadPropia(actividadId);
        LiderSesion lider = acceso.actor();
        String motivo = motivoCorreccion(c);
        UUID clave = clave(c.claveEnvio());
        LocalDateTime fechaLocal = limpio(c.fechaHecho()) == null ? null : fechaLocal(c.fechaHecho());
        ImagenValidada imagen = ServicioFotos.presente(foto) ? fotos.validar(foto) : null;
        Etapa etapa = a.etapa();
        ZoneId zona = huertos.zonaHoraria(a.getHuertoId());

        bloqueo.ciclo(a.getHuertoId());
        actividades.bloquear(actividadId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        ActividadVersion vigente = versiones.vigente(actividadId);
        DetalleEtapa detVigente = detalles.findById(vigente.getId()).orElseThrow();
        ActividadVersion base = versiones.findByActividadIdAndNumero(actividadId, c.versionBase()).orElse(vigente);
        DetalleEtapa detBase = detalles.findById(base.getId()).orElseThrow();
        Contenido nuevo = contenidoCorregido(etapa, c, vigente, detVigente, detBase);
        String datosJson = nuevo.datosJson();
        String parte = nuevo.parte();
        String descripcion = nuevo.descripcion();
        String huella = huellaCorreccion(actividadId, c, motivo, fechaLocal, nuevo, imagen);

        Optional<ActividadVersion> repetida = versiones.findByActividadIdAndClaveCorreccion(actividadId, clave);
        if (repetida.isPresent()) {
            return reintentoCorreccion(a, repetida.get(), lider.id(), huella);
        }
        if (c.versionBase() != vigente.getNumero()) {
            throw ErrorNegocio.de(etapa == Etapa.SIEMBRA ? Mensaje.MSG_25 : Mensaje.MSG_50);
        }
        Instant fecha = fechaLocal == null ? vigente.getFechaHecho() : fechaLocal.atZone(zona).toInstant();
        Instant ahora = reloj.instant();
        if (fecha.isAfter(ahora)) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_08, CAMPO_FECHA_HECHO);
        }
        List<VinculoActividad> anteriores = vinculos.findByVersionOrigenIdIn(List.of(vigente.getId()));
        List<Antecedente> actualizados = antecedentesDeCorreccion(a, detVigente, anteriores, c, fecha);
        Set<Long> anterioresIds = anteriores.stream().map(VinculoActividad::getVersionAntecedenteId)
                .collect(Collectors.toSet());
        boolean cambianVinculos = !anterioresIds.equals(actualizados.stream().map(x -> x.version().getId())
                .collect(Collectors.toSet()));
        Long lista = checklist.listaVigente(etapa, ahora).orElse(detVigente.getListaVersionId());
        Long fotoId = imagen == null ? vigente.getFotoId() : guardarFoto(imagen);
        ActividadVersion v;
        try {
            v = versiones.saveAndFlush(ActividadVersion.correccion(vigente, fecha, nuevo.tecnica(), descripcion,
                    fotoId, motivo, new ActividadVersion.Envio(clave, huella, lider.id(), ahora)));
            detalles.saveAndFlush(new DetalleEtapa(v.getId(), detVigente.getHuertoId(), detVigente.getCultivoId(),
                    detVigente.getZonaId(), detVigente.getZonaHoraria(), lista, parte, datosJson));
            for (Antecedente x : actualizados) {
                vinculos.save(new VinculoActividad(v.getId(), x.version().getId(), a.getHuertoId(), x.tipo()));
            }
            vinculos.flush();
        } catch (DataAccessException e) {
            throw ErrorNegocio.de(Mensaje.MSG_27);
        }
        EvaluacionLunar ev = lunar.evaluarYGuardar(new ContextoEvaluacion(v.getId(), etapa, fecha, zona, parte));

        Set<String> afectados = controlesAfectados(vigente, detVigente, v, nuevo, cambianVinculos);
        checklist.arrastrar(contexto(a, vigente, detVigente), contexto(a, v, detalles.findById(v.getId()).orElseThrow(), ev),
                afectados, lider.id(), ahora);
        eventos.publishEvent(new HechoActualizado(actividadId, a.getHuertoId(), a.getCultivoId(), lider.id(), motivo));
        return registro(a, v, true);
    }

    /** Motivo obligatorio (MSG-12) y versión base de la corrección. */
    private static String motivoCorreccion(CorreccionActividad c) {
        String motivo = limpio(c == null ? null : c.motivo());
        if (motivo == null) {
            throw ErrorNegocio.enCampo(Mensaje.MSG_12, "motivo");
        }
        if (motivo.length() > MOTIVO_MAXIMO) {
            throw new SolicitudInvalida("El motivo supera los " + MOTIVO_MAXIMO + " caracteres");
        }
        if (c.versionBase() == null || c.versionBase() < 1) {
            throw ErrorNegocio.campoObligatorio("Versión base", "versionBase");
        }
        return motivo;
    }

    /** Contenido de la nueva versión: lo corregido sobre la versión base y lo demás tal como está vigente. */
    private record Contenido(ValidadorEtapa.Datos validados, String datosJson, String parte, Tecnica tecnica,
                             String descripcion) {
    }

    private Contenido contenidoCorregido(Etapa etapa, CorreccionActividad c, ActividadVersion vigente,
                                         DetalleEtapa detVigente, DetalleEtapa detBase) {
        String descripcion = c.descripcion() != null ? descripcion(c.descripcion()) : vigente.getDescripcion();
        if (c.datos() == null && c.parteCosechada() == null) {
            return new Contenido(null, detVigente.getDatosEtapa(), detVigente.getParteCosechada(),
                    vigente.getTecnica(), descripcion);
        }
        String datos = c.datos() != null ? c.datos() : detBase.getDatosEtapa();
        String parte = c.parteCosechada() != null ? c.parteCosechada() : detBase.getParteCosechada();
        ValidadorEtapa.Datos d = validador.validar(etapa, datos, parte);
        return new Contenido(d, d.json(), d.parteCosechada(), d.tecnica(), descripcion);
    }

    /** Huella del envío de corrección: un reintento idéntico se reconoce y uno distinto con la clave es MSG-24. */
    private static String huellaCorreccion(Long actividadId, CorreccionActividad c, String motivo,
                                           LocalDateTime fechaLocal, Contenido nuevo, ImagenValidada imagen) {
        boolean cambianDatos = nuevo.validados() != null;
        String huella = HuellaEnvio.de(actividadId.toString(), c.versionBase().toString(), motivo,
                fechaLocal == null ? null : fechaLocal.toString(), c.descripcion() == null ? null : nuevo.descripcion(),
                cambianDatos ? nuevo.datosJson() : null, cambianDatos ? nuevo.parte() : null,
                imagen == null ? null : imagen.sha256());
        if (c.preparacionId() != null || c.banoId() != null || c.cosechaId() != null) {
            huella = HuellaEnvio.de(huella, Objects.toString(c.preparacionId(), null),
                    Objects.toString(c.banoId(), null), Objects.toString(c.cosechaId(), null));
        }
        return huella;
    }

    private Registro reintentoCorreccion(Actividad a, ActividadVersion v, Long liderId, String huella) {
        if (!Objects.equals(v.getAutorId(), liderId) || !huella.equals(v.getHuellaCorreccion())) {
            throw ErrorNegocio.de(Mensaje.MSG_24);
        }
        return registro(a, v, false);
    }

    /** Prefijos de los controles del checklist que dependen de lo que cambió y vuelven a quedar pendientes. */
    private static Set<String> controlesAfectados(ActividadVersion vigente, DetalleEtapa detVigente,
                                                  ActividadVersion nueva, Contenido c, boolean cambianVinculos) {
        Set<String> afectados = new HashSet<>();
        if (!Objects.equals(nueva.getFotoId(), vigente.getFotoId())) {
            afectados.add("FOTO_");
        }
        if (!nueva.getFechaHecho().equals(vigente.getFechaHecho())) {
            afectados.add("LUNA_");
            afectados.add("FECHA_");
        }
        if (!Objects.equals(c.datosJson(), detVigente.getDatosEtapa())
                || !Objects.equals(c.parte(), detVigente.getParteCosechada())
                || !Objects.equals(c.descripcion(), vigente.getDescripcion())) {
            afectados.add("DATOS_");
        }
        if (cambianVinculos) {
            afectados.addAll(List.of("FECHA_", "DATOS_", "FOTO_"));
        }
        return afectados;
    }

    /** La corrección conserva los vínculos originales salvo los que se seleccionan expresamente. */
    private List<Antecedente> antecedentesDeCorreccion(Actividad a, DetalleEtapa d, List<VinculoActividad> previos,
                                                      CorreccionActividad c, Instant fecha) {
        Map<String, Antecedente> elegidos = new java.util.LinkedHashMap<>();
        for (VinculoActividad x : previos) {
            ActividadVersion ant = versiones.findById(x.getVersionAntecedenteId()).orElseThrow();
            elegidos.put(x.getTipo(), new Antecedente(actividades.findById(ant.getActividadId()).orElseThrow(),
                    ant, x.getTipo()));
        }
        Etapa etapa = a.etapa();
        exigirAntecedentesDeLaEtapa(etapa, c, elegidos);
        Long cosecha = c.cosechaId();
        if (cosecha == null && etapa.exigeCosecha()) {
            // Un antecedente conservado se mantiene en la versión histórica hasta que se elija explícitamente.
            if (!elegidos.containsKey(VinculoActividad.COSECHA_DE_ORIGEN)) {
                throw ErrorNegocio.campoObligatorio("Cosecha de origen", CAMPO_COSECHA_ID);
            }
        } else {
            RegistroActividad r = new RegistroActividad(etapa.name(), a.getCultivoId(), d.getZonaId(), null, null,
                    null, null, c.preparacionId(), c.banoId(), cosecha, null);
            for (Antecedente x : antecedentes(etapa, a.getHuertoId(), a.getCultivoId(), d.getZonaId(), r, fecha)) {
                elegidos.put(x.tipo(), x);
            }
        }
        elegidos.values().stream().filter(x -> x.version().getFechaHecho().isAfter(fecha)).findFirst()
                .ifPresent(x -> {
                    throw ErrorNegocio.campoObligatorio("Antecedente anterior al hecho", campoDe(x.tipo()));
                });
        return List.copyOf(elegidos.values());
    }

    /** Cada antecedente solo corresponde a su etapa; el lote empaquetado conserva su cosecha de origen. */
    private static void exigirAntecedentesDeLaEtapa(Etapa etapa, CorreccionActividad c,
                                                    Map<String, Antecedente> elegidos) {
        if (c.preparacionId() != null && etapa != Etapa.SIEMBRA || c.banoId() != null && etapa != Etapa.COSECHA
                || c.cosechaId() != null && !etapa.exigeCosecha()) {
            throw new SolicitudInvalida("El antecedente no corresponde a la etapa.");
        }
        if (c.cosechaId() != null && etapa == Etapa.EMPAQUETADO) {
            Antecedente origen = elegidos.get(VinculoActividad.COSECHA_DE_ORIGEN);
            if (origen == null || !origen.actividad().getId().equals(c.cosechaId())) {
                throw ErrorNegocio.campoObligatorio("Cosecha de origen del lote ya registrado", CAMPO_COSECHA_ID);
            }
        }
    }

    private static String campoDe(String tipoVinculo) {
        return switch (tipoVinculo) {
            case VinculoActividad.PREPARACION_DE_SIEMBRA -> CAMPO_PREPARACION_ID;
            case VinculoActividad.BANO_DE_COSECHA -> CAMPO_BANO_ID;
            default -> CAMPO_COSECHA_ID;
        };
    }

    // ================================================================ consultas del líder

    /** Detalle de un hecho propio con su versión vigente. */
    @Transactional(readOnly = true)
    public ActividadVista actividad(Long actividadId) {
        Actividad a = actividadPropia(actividadId);
        return vista(a, versiones.vigente(actividadId));
    }

    /** HU-017 CA-02: revisiones de la más reciente a la más antigua; sin correcciones, MSG-23. */
    @Transactional(readOnly = true)
    public HistorialActividad historial(Long actividadId) {
        Actividad a = actividadPropia(actividadId);
        List<ActividadVersion> todas = versiones.findByActividadIdOrderByNumeroDesc(actividadId);
        Contexto ctx = contexto(todas);
        List<RevisionVista> revisiones = todas.stream().map(v -> {
            ActividadVista x = ctx.vista(a, v);
            return new RevisionVista(v.getNumero(), x.fechaHechoLocal(), v.getDescripcion(), x.datos(), x.fotoUrl(),
                    x.autor(), v.getCreadaEn(), v.getMotivo(), x.condicionLunar());
        }).toList();
        return new HistorialActividad(ctx.vista(a, todas.getFirst()), revisiones,
                todas.size() > 1 ? null : Mensaje.MSG_23.texto());
    }

    /** HU-017 (contrato de V1): historial de una siembra. */
    @Transactional(readOnly = true)
    public HistorialVista historialSiembra(Long actividadId) {
        Actividad a = actividadPropia(actividadId);
        List<ActividadVersion> todas = versiones.findByActividadIdOrderByNumeroDesc(actividadId);
        Contexto ctx = contexto(todas);
        ZoneId zona = huertos.zonaHoraria(a.getHuertoId());
        List<VersionVista> vistas = todas.stream().map(v -> {
            ActividadVista x = ctx.vista(a, v);
            return new VersionVista(v.getNumero(), v.getFechaHecho(), x.fechaHechoLocal(),
                    v.getTecnica() == null ? null : v.getTecnica().etiqueta(), v.getDescripcion(), x.fotoUrl(),
                    x.autor(), v.getCreadaEn(), v.getMotivo(), SiembraDtos.CondicionVista.de(condicionSiembra(ctx, v)));
        }).toList();
        String mensaje = todas.size() > 1 ? null : Mensaje.MSG_23.texto();
        return new HistorialVista(siembra(ctx, a, todas.getFirst()), zona.getId(), vistas, mensaje);
    }

    /** Bitácora del cultivo: siembras (contrato de V1) y todos los hechos vigentes de sus etapas (HU-017). */
    @Transactional(readOnly = true)
    public BitacoraVista bitacora(Long cultivoId) {
        return bitacoraDe(cultivoId);
    }

    private BitacoraVista bitacoraDe(Long cultivoId) {
        Long huertoId = cultivos.huertoDe(cultivoId).orElse(null);
        acceso.actor();
        if (huertoId == null) {
            throw ErrorNegocio.de(Mensaje.MSG_03);
        }
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_03);
        List<ActividadVersion> vigentes = versiones.vigentesDeCultivo(cultivoId);
        Map<Long, Actividad> porId = actividades.findAllById(vigentes.stream().map(ActividadVersion::getActividadId)
                .toList()).stream().collect(Collectors.toMap(Actividad::getId, Function.identity()));
        Contexto ctx = contexto(vigentes);
        List<SiembraVista> siembras = vigentes.stream()
                .filter(v -> porId.get(v.getActividadId()).etapa() == Etapa.SIEMBRA)
                .map(v -> siembra(ctx, porId.get(v.getActividadId()), v)).toList();
        List<ActividadVista> todas = vigentes.stream().map(v -> ctx.vista(porId.get(v.getActividadId()), v)).toList();
        return new BitacoraVista(cultivos.vista(cultivoId), huertos.zonaHoraria(huertoId).getId(), siembras, todas);
    }

    /** HU-032: hechos del huerto en el período, por fecha local del hecho (máximo 366 días). */
    @Transactional(readOnly = true)
    @Override
    public List<HechoVista> calendarioHechos(Long huertoId, LocalDate desde, LocalDate hasta) {
        acceso.exigirLiderazgoHuerto(huertoId, Mensaje.MSG_47);
        ZoneId zona = huertos.zonaHoraria(huertoId);
        LocalDate fin = hasta != null ? hasta : LocalDate.ofInstant(reloj.instant(), zona);
        LocalDate inicio = desde != null ? desde : fin.minusDays(29);
        if (inicio.isAfter(fin) || ChronoUnit.DAYS.between(inicio, fin) > 366) {
            throw ErrorNegocio.campoObligatorio("Período de hasta un año con inicio anterior al fin", "desde");
        }
        List<ActividadVersion> vigentes = versiones.vigentesDeHuerto(huertoId).stream()
                .filter(v -> {
                    LocalDate f = LocalDate.ofInstant(v.getFechaHecho(), zona);
                    return !f.isBefore(inicio) && !f.isAfter(fin);
                }).toList();
        Map<Long, Actividad> porId = actividades.findAllById(vigentes.stream().map(ActividadVersion::getActividadId)
                .toList()).stream().collect(Collectors.toMap(Actividad::getId, Function.identity()));
        Contexto ctx = contexto(vigentes);
        return vigentes.stream().sorted(Comparator.comparing(ActividadVersion::getFechaHecho)).map(v -> {
            ActividadVista x = ctx.vista(porId.get(v.getActividadId()), v);
            return new HechoVista(x.id(), x.etapa(), x.etapaEtiqueta(), LocalDate.ofInstant(v.getFechaHecho(), zona)
                    .toString(), x.fechaHechoLocal(), x.registradaEn(), x.cultivoId(), x.planta(), x.zonaId(), x.zona(),
                    x.condicionLunar().resultado());
        }).toList();
    }

    /** HU-082: fotos vigentes de las etapas de un cultivo propio, con etapa y fecha, de la más antigua a la reciente. */
    @Transactional(readOnly = true)
    public List<FotoEvidencia> fotosDeCultivo(Long cultivoId) {
        BitacoraVista b = bitacoraDe(cultivoId);
        return b.actividades().stream().sorted(Comparator.comparing(ActividadVista::fechaHecho))
                .map(x -> new FotoEvidencia(x.id(), x.version(), x.etapa(), x.etapaEtiqueta(), x.fechaHechoLocal(),
                        x.planta(), x.zona(), x.fotoId(), x.fotoUrl(), x.fotoPublica()))
                .toList();
    }

    // ================================================================ checklist

    @Transactional(readOnly = true)
    public ChecklistVista checklist(Long actividadId) {
        Actividad a = actividadPropia(actividadId);
        ActividadVersion v = versiones.vigente(actividadId);
        return vistaChecklist(a, v);
    }

    /** HU-031: revisión del checklist sobre la versión esperada (MSG-25 en siembra, MSG-50 en otra etapa). */
    @Transactional
    public ChecklistVista revisarChecklist(Long actividadId, SolicitudChecklist s) {
        Actividad a = actividadPropia(actividadId);
        LiderSesion lider = acceso.actor();
        bloqueo.ciclo(a.getHuertoId());
        actividades.bloquear(actividadId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        ActividadVersion v = versiones.vigente(actividadId);
        if (s == null || s.versionEsperada() == null || s.versionEsperada() != v.getNumero()) {
            throw ErrorNegocio.de(a.etapa() == Etapa.SIEMBRA ? Mensaje.MSG_25 : Mensaje.MSG_50);
        }
        ServicioChecklist.Contexto contexto = contexto(a, v, detalles.findById(v.getId()).orElseThrow());
        boolean confirmaAvance = s.resultados() != null && s.resultados().stream().filter(Objects::nonNull)
                .anyMatch(r -> "FOTO_COMPARA_AVANCE".equals(r.codigo()) && "CUMPLE".equals(r.resultado()));
        if (confirmaAvance && a.etapa() == Etapa.CUIDADO
                && !Objects.equals(s.evidenciaPreviaVersionId(), contexto.evidenciaPreviaVersionId())) {
            throw ErrorNegocio.de(Mensaje.MSG_50);
        }
        checklist.revisar(contexto, s.resultados(), lider.id(), reloj.instant());
        eventos.publishEvent(new HechoActualizado(actividadId, a.getHuertoId(), a.getCultivoId(), lider.id(),
                "Revisión del checklist"));
        return vistaChecklist(a, v);
    }

    /** Notas de seguimiento de un hecho propio, de la más reciente a la más antigua. */
    @Transactional(readOnly = true)
    public List<ActividadDtos.NotaVista> notas(Long actividadId) {
        actividadPropia(actividadId);
        return notasDe(actividadId);
    }

    private List<ActividadDtos.NotaVista> notasDe(Long actividadId) {
        return jdbc.sql("""
                        SELECT n.id, n.contenido, u.nombre, n.creada_en FROM nota_actividad n
                          JOIN usuario u ON u.id = n.autor_id WHERE n.actividad_id = :a
                         ORDER BY n.creada_en DESC, n.id DESC""").param("a", actividadId)
                .query((rs, i) -> new ActividadDtos.NotaVista(rs.getLong(1), rs.getString(2), rs.getString(3),
                        rs.getTimestamp(4).toInstant())).list();
    }

    /**
     * HU-066 CA-05: la nota de seguimiento no crea otra versión del hecho ni cambia su checklist, así que no altera
     * los respaldos que lo usan.
     */
    @Transactional
    public List<ActividadDtos.NotaVista> agregarNota(Long actividadId, ActividadDtos.NuevaNota n) {
        actividadPropia(actividadId);
        String contenido = n == null ? null : limpio(n.contenido());
        if (contenido == null) {
            throw ErrorNegocio.campoObligatorio("Nota", "contenido");
        }
        if (contenido.length() > 2000) {
            throw new SolicitudInvalida("La nota supera los 2000 caracteres");
        }
        jdbc.sql("""
                        INSERT INTO nota_actividad (actividad_id, contenido, autor_id, creada_en)
                        VALUES (:a, :c, :u, :t)""").param("a", actividadId).param("c", contenido)
                .param("u", acceso.actor().id()).param("t", java.sql.Timestamp.from(reloj.instant())).update();
        return notasDe(actividadId);
    }

    /**
     * Versión vigente de un hecho con los datos que usa la regla de una misión (M10). No autoriza: lo hace quien
     * llama, con el ámbito del huerto del hecho.
     */
    @Transactional(readOnly = true)
    @Override
    public Optional<HechoRespaldo> hechoParaRespaldo(Long actividadId) {
        Optional<Actividad> encontrada = actividades.findById(actividadId);
        if (encontrada.isEmpty()) {
            return Optional.empty();
        }
        Actividad a = encontrada.get();
        ActividadVersion v = versiones.vigente(actividadId);
        DetalleEtapa d = detalles.findById(v.getId()).orElseThrow();
        HechoRespaldo.HechoRelacionado principal = hechoRelacionado(a, v);
        List<ActividadVersion> delCultivo = a.etapa() == Etapa.EMPAQUETADO
                ? versiones.vigentesDeCultivo(a.getCultivoId()) : List.of();
        List<HechoRespaldo.HechoRelacionado> relacionados = new ArrayList<>();
        // Los vínculos directos pueden apuntar a revisiones históricas: se conserva su identidad exacta.
        if (a.etapa() == Etapa.SIEMBRA || a.etapa() == Etapa.EMPAQUETADO) {
            for (HechoRespaldo.Antecedente ant : principal.antecedentes()) {
                Actividad antecedente = actividades.findById(ant.actividadId()).orElseThrow();
                relacionados.add(hechoRelacionado(antecedente, versiones.findById(ant.versionId()).orElseThrow()));
            }
        }
        if (a.etapa() == Etapa.EMPAQUETADO) {
            for (ActividadVersion x : delCultivo) {
                Actividad relacionada = actividades.findById(x.getActividadId()).orElseThrow();
                if (relacionada.etapa() == Etapa.CUIDADO || relacionada.etapa() == Etapa.LIMPIEZA
                        || relacionada.etapa() == Etapa.SECADO || relacionada.etapa() == Etapa.BANO_PREVIO) {
                    relacionados.add(hechoRelacionado(relacionada, x));
                }
            }
        }
        Long loteId = a.etapa() == Etapa.EMPAQUETADO ? bodega.loteDeEmpaquetado(primeraVersion(a)).orElse(null) : null;
        HechoRespaldo.Evidencia previa = evidenciaPrevia(a, v).map(x -> new HechoRespaldo.Evidencia(
                x.getActividadId(), x.getId(), x.getFotoId(), clipDe(x.getId()), x.getFechaHecho())).orElse(null);
        return Optional.of(new HechoRespaldo(a.getId(), a.getHuertoId(), a.getCultivoId(), d.getZonaId(),
                a.etapa().name(), v.getId(), v.getNumero(), v.getFechaHecho(), v.getFotoId(), principal.clipId(),
                principal.lunar(), principal.controles(), principal.antecedentes(), loteId, previa,
                principal.datos(), principal.parteCosechada(), relacionados));
    }

    private HechoRespaldo.HechoRelacionado hechoRelacionado(Actividad a, ActividadVersion v) {
        DetalleEtapa d = detalles.findById(v.getId()).orElseThrow();
        EvaluacionLunar ev = lunar.guardadas(List.of(v.getId())).get(v.getId());
        ServicioChecklist.Contexto ctx = contexto(a, v, d, ev);
        List<HechoRespaldo.Control> controles = new ArrayList<>();
        checklist.estado(ctx).ifPresent(e -> {
            Map<Long, Long> guardados = e.revision() == null ? Map.of() : checklist.resultadosDe(e.revision().getId());
            for (ServicioChecklist.Control c : e.controles()) {
                controles.add(new HechoRespaldo.Control(c.item().getCodigo(), c.item().getEnunciado(),
                        c.resultado().name(), guardados.get(c.item().getId())));
            }
        });
        List<HechoRespaldo.Antecedente> antecedentes = new ArrayList<>();
        for (VinculoActividad x : vinculos.findByVersionOrigenIdIn(List.of(v.getId()))) {
            ActividadVersion ant = versiones.findById(x.getVersionAntecedenteId()).orElseThrow();
            antecedentes.add(new HechoRespaldo.Antecedente(x.getTipo(), ant.getActividadId(), ant.getId(),
                    versiones.vigente(ant.getActividadId()).getId().equals(ant.getId())));
        }
        return new HechoRespaldo.HechoRelacionado(a.getId(), v.getId(), a.etapa().name(), v.getFechaHecho(),
                v.getFotoId(), clipDe(v.getId()), ctx.lunar().name(), controles, antecedentes,
                validador.leer(d.getDatosEtapa()), d.getParteCosechada());
    }

    private Optional<ActividadVersion> evidenciaPrevia(Actividad a, ActividadVersion v) {
        if (a.etapa() != Etapa.CUIDADO) {
            return Optional.empty();
        }
        return versiones.vigentesDeCultivo(a.getCultivoId()).stream()
                .filter(x -> x.getFotoId() != null && x.getFechaHecho().isBefore(v.getFechaHecho())).findFirst();
    }

    /** Comparación de avance disponible solo para el liderazgo del huerto. */
    @Transactional(readOnly = true)
    public Optional<ActividadDtos.ComparacionVista> comparacion(Long actividadId) {
        Actividad a = actividadPropia(actividadId);
        ActividadVersion actual = versiones.vigente(actividadId);
        return evidenciaPrevia(a, actual).map(v -> new ActividadDtos.ComparacionVista(v.getActividadId(), v.getId(),
                actividades.findById(v.getActividadId()).orElseThrow().etapa().etiqueta(),
                local(v.getFechaHecho(), huertos.zonaHoraria(a.getHuertoId())), "/api/fotos/" + v.getFotoId()));
    }

    private Long clipDe(Long versionId) {
        return clips.idsPorVersion(List.of(versionId)).stream().map(f -> ((Number) f[1]).longValue())
                .findFirst().orElse(null);
    }

    // ---------------------------------------------------------------- ConsultaRespaldos (M10)

    @Override
    @Transactional(readOnly = true)
    public List<ActividadVersion> revisionesVigentes(Long cultivoId) {
        return versiones.vigentesDeCultivo(cultivoId);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, RevisionHecho> revisiones(Collection<Long> actividadVersionIds) {
        if (actividadVersionIds.isEmpty()) {
            return Map.of();
        }
        List<ActividadVersion> vs = versiones.findAllById(actividadVersionIds);
        Map<Long, Actividad> porActividad = actividades.findAllById(vs.stream().map(ActividadVersion::getActividadId)
                .collect(Collectors.toSet())).stream().collect(Collectors.toMap(Actividad::getId, a -> a));
        Map<Long, CultivoVista> porCultivo = new HashMap<>();
        Map<Long, String> zonasPorId = new HashMap<>();
        return vs.stream().collect(Collectors.toMap(ActividadVersion::getId, v -> {
            Actividad a = porActividad.get(v.getActividadId());
            DetalleEtapa d = detalles.findById(v.getId()).orElseThrow();
            CultivoVista cultivo = a.getCultivoId() == null ? null : porCultivo.computeIfAbsent(a.getCultivoId(), cultivos::vista);
            return new RevisionHecho(v.getId(), v.getActividadId(), a.etapa().name(), v.getFechaHecho(),
                    v.getNumero(), a.getCultivoId(), cultivo == null ? null : cultivo.planta(),
                    d.getZonaId() == null ? null : zonasPorId.computeIfAbsent(d.getZonaId(),
                            id -> huertos.zona(id).map(ZonaVista::codigo).orElse(null)));
        }));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> revisionesDe(Long actividadId) {
        return versiones.findByActividadIdOrderByNumeroDesc(actividadId).stream().map(ActividadVersion::getId)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, String> resultadosControl(Collection<Long> resultadoItemIds) {
        return checklist.resultados(resultadoItemIds);
    }

    private ChecklistVista vistaChecklist(Actividad a, ActividadVersion v) {
        ServicioChecklist.Estado e = checklist.estado(contexto(a, v, detalles.findById(v.getId()).orElseThrow()))
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_38));
        RevisionChecklist r = e.revision();
        return new ChecklistVista(a.getId(), v.getNumero(), e.lista().getId(), e.lista().getPracticaCodigo(),
                e.lista().getNumero(), r == null ? null : r.getNumero(),
                r == null ? null : cuentas.nombreDeCuenta(r.getRevisadaPor()), r == null ? null : r.getRevisadaEn(),
                e.controles().stream().map(c -> new ItemVista(c.item().getId(), c.item().getCodigo(),
                        c.item().getEnunciado(), c.item().getTipoControl(), c.resultado(), c.resultado().etiqueta(),
                        c.motivo())).toList());
    }

    private ServicioChecklist.Contexto contexto(Actividad a, ActividadVersion v, DetalleEtapa d) {
        EvaluacionLunar ev = lunar.guardadas(List.of(v.getId())).get(v.getId());
        return contexto(a, v, d, ev);
    }

    private ServicioChecklist.Contexto contexto(Actividad a, ActividadVersion v, DetalleEtapa d, EvaluacionLunar ev) {
        ZoneId zona = ZoneId.of(d.getZonaHoraria());
        Optional<ServicioEvaluacionLunar.Condicion> c = lunar.condicion(ev, a.etapa(), v.getFechaHecho(), zona,
                d.getParteCosechada());
        Long dias = null;
        for (VinculoActividad x : vinculos.findByVersionOrigenIdIn(List.of(v.getId()))) {
            if (VinculoActividad.PREPARACION_DE_SIEMBRA.equals(x.getTipo())) {
                ActividadVersion p = versiones.findById(x.getVersionAntecedenteId()).orElseThrow();
                dias = ChronoUnit.DAYS.between(LocalDate.ofInstant(p.getFechaHecho(), zona),
                        LocalDate.ofInstant(v.getFechaHecho(), zona));
            }
        }
        return new ServicioChecklist.Contexto(v.getId(), d.getListaVersionId(),
                c.map(x -> x.condicion().resultado()).orElse(CondicionLunar.Resultado.NO_APLICA),
                c.map(x -> x.condicion().mensaje()).orElse(NO_APLICA), dias,
                evidenciaPrevia(a, v).map(ActividadVersion::getId).orElse(null));
    }

    // ================================================================ evidencias y galería

    /**
     * HU-056: autoriza o retira la foto de la versión vigente de un hecho propio en la galería pública. Solo cambia esa
     * foto; las revisiones históricas siguen privadas. Una foto que no es de un hecho vigente propio es MSG-03.
     */
    @Transactional
    public FotoEvidencia publicarFoto(Long fotoId, boolean publicar) {
        LiderSesion lider = acceso.actor();
        ActividadVersion v = versiones.findByFotoId(fotoId).stream()
                .filter(x -> x.getNumero() == versiones.vigente(x.getActividadId()).getNumero())
                .filter(x -> actividades.findById(x.getActividadId())
                        .map(a -> acceso.tieneLiderazgoHuerto(lider.id(), a.getHuertoId())).orElse(false))
                .findFirst().orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        Optional<FotoPublicacion> abierta = publicaciones.findByActividadVersionIdAndRetiradaEnIsNull(v.getId());
        if (publicar && abierta.isEmpty()) {
            publicaciones.saveAndFlush(new FotoPublicacion(v.getId(), fotoId, lider.id(), reloj.instant()));
        } else if (!publicar && abierta.isPresent()) {
            abierta.get().retirar(reloj.instant());
            publicaciones.flush();
        }
        Actividad a = actividades.findById(v.getActividadId()).orElseThrow();
        ActividadVista x = vista(a, v);
        return new FotoEvidencia(x.id(), x.version(), x.etapa(), x.etapaEtiqueta(), x.fechaHechoLocal(), x.planta(),
                x.zona(), x.fotoId(), x.fotoUrl(), x.fotoPublica());
    }

    /**
     * HU-055: galería pública de un huerto publicado con las fotos autorizadas de versiones vigentes. Un huerto privado
     * o inexistente es MSG-14.
     */
    @Transactional(readOnly = true)
    public List<FotoEvidencia> galeria(Long huertoId) {
        if (!huertos.esPublico(huertoId)) {
            throw ErrorNegocio.de(Mensaje.MSG_14);
        }
        List<ActividadVersion> vigentes = versiones.vigentesDeHuerto(huertoId);
        Set<Long> publicadas = publicaciones.findByActividadVersionIdInAndRetiradaEnIsNull(vigentes.stream()
                .map(ActividadVersion::getId).toList()).stream().map(FotoPublicacion::getActividadVersionId)
                .collect(Collectors.toSet());
        List<ActividadVersion> visibles = vigentes.stream().filter(v -> publicadas.contains(v.getId())).toList();
        Map<Long, Actividad> porId = actividades.findAllById(visibles.stream().map(ActividadVersion::getActividadId)
                .toList()).stream().collect(Collectors.toMap(Actividad::getId, Function.identity()));
        Contexto ctx = contexto(visibles);
        return visibles.stream().sorted(Comparator.comparing(ActividadVersion::getFechaHecho).reversed()).map(v -> {
            ActividadVista x = ctx.vista(porId.get(v.getActividadId()), v);
            return new FotoEvidencia(x.id(), x.version(), x.etapa(), x.etapaEtiqueta(), x.fechaHechoLocal(),
                    x.planta(), x.zona(), x.fotoId(), x.fotoUrl(), true);
        }).toList();
    }

    // ================================================================ reto (M10)

    /** Siembras vigentes de los huertos publicados de una comunidad con su condición lunar (RN-08, HU-018). */
    @Transactional(readOnly = true)
    public List<SiembraVigente> siembrasVigentesDeComunidad(Long comunidadId) {
        List<ActividadVersion> vigentes = versiones.vigentesDeComunidad(comunidadId).stream()
                .filter(v -> actividades.findById(v.getActividadId()).map(a -> huertos.esPublico(a.getHuertoId()))
                        .orElse(false)).toList();
        if (vigentes.isEmpty()) {
            return List.of();
        }
        Map<Long, Actividad> porId = actividades.findAllById(vigentes.stream().map(ActividadVersion::getActividadId)
                .toList()).stream().collect(Collectors.toMap(Actividad::getId, Function.identity()));
        Contexto ctx = contexto(vigentes);
        return vigentes.stream().map(v -> {
            Actividad a = porId.get(v.getActividadId());
            ActividadVista x = ctx.vista(a, v);
            CultivoVista cv = ctx.cultivo(a.getCultivoId());
            return new SiembraVigente(a.getId(), a.getHuertoId(), cv.planta(), cv.zona(), v.getFechaHecho(),
                    x.fechaHechoLocal(), v.getFotoId(), condicionSiembra(ctx, v), x.fotoPublica());
        }).toList();
    }

    // ================================================================ vistas

    private Registro registro(Actividad a, ActividadVersion v, boolean creada) {
        Contexto ctx = contexto(List.of(v));
        return new Registro(ctx.vista(a, v), a.etapa() == Etapa.SIEMBRA ? siembra(ctx, a, v) : null, creada);
    }

    private ActividadVista vista(Actividad a, ActividadVersion v) {
        return contexto(List.of(v)).vista(a, v);
    }

    private SiembraVista siembra(Contexto ctx, Actividad a, ActividadVersion v) {
        ActividadVista x = ctx.vista(a, v);
        return new SiembraVista(a.getId(), a.getCultivoId(), v.getNumero(), v.getNumero() > 1, v.getFechaHecho(),
                x.fechaHechoLocal(), a.getRegistradaEn(), x.autor(), v.getTecnica(),
                v.getTecnica() == null ? null : v.getTecnica().etiqueta(), v.getDescripcion(), x.fotoUrl(),
                SiembraDtos.CondicionVista.de(condicionSiembra(ctx, v)));
    }

    private CondicionLunar condicionSiembra(Contexto ctx, ActividadVersion v) {
        DetalleEtapa d = ctx.detallesPorVersion.get(v.getId());
        return lunar.condicion(ctx.evaluaciones.get(v.getId()), Etapa.SIEMBRA, v.getFechaHecho(),
                ZoneId.of(d.getZonaHoraria()), null).orElseThrow().condicion();
    }

    /** Datos auxiliares cargados en bloque para armar varias vistas. */
    private Contexto contexto(List<ActividadVersion> vs) {
        List<Long> ids = vs.stream().map(ActividadVersion::getId).toList();
        Map<Long, DetalleEtapa> det = ids.isEmpty() ? Map.of() : detalles.findByActividadVersionIdIn(ids).stream()
                .collect(Collectors.toMap(DetalleEtapa::getActividadVersionId, Function.identity()));
        Map<Long, List<VinculoActividad>> vin = ids.isEmpty() ? Map.of() : vinculos.findByVersionOrigenIdIn(ids)
                .stream().collect(Collectors.groupingBy(VinculoActividad::getVersionOrigenId));
        Set<Long> publicadas = ids.isEmpty() ? Set.of() : publicaciones.findByActividadVersionIdInAndRetiradaEnIsNull(ids)
                .stream().map(FotoPublicacion::getActividadVersionId).collect(Collectors.toSet());
        Map<Long, Long> clipPorVersion = ids.isEmpty() ? Map.of() : clips.idsPorVersion(ids).stream()
                .collect(Collectors.toMap(r -> (Long) r[0], r -> (Long) r[1]));
        return new Contexto(det, lunar.guardadas(ids), vin, publicadas, clipPorVersion, new HashMap<>(), new HashMap<>());
    }

    private final class Contexto {
        private final Map<Long, DetalleEtapa> detallesPorVersion;
        private final Map<Long, EvaluacionLunar> evaluaciones;
        private final Map<Long, List<VinculoActividad>> vinculosPorVersion;
        private final Set<Long> publicadas;
        private final Map<Long, Long> clipPorVersion;
        private final Map<Long, CultivoVista> cultivosCache;
        private final Map<Long, String> autores;

        Contexto(Map<Long, DetalleEtapa> detallesPorVersion, Map<Long, EvaluacionLunar> evaluaciones,
                 Map<Long, List<VinculoActividad>> vinculosPorVersion, Set<Long> publicadas,
                 Map<Long, Long> clipPorVersion, Map<Long, CultivoVista> cultivosCache, Map<Long, String> autores) {
            this.clipPorVersion = clipPorVersion;
            this.detallesPorVersion = detallesPorVersion;
            this.evaluaciones = evaluaciones;
            this.vinculosPorVersion = vinculosPorVersion;
            this.publicadas = publicadas;
            this.cultivosCache = cultivosCache;
            this.autores = autores;
        }

        CultivoVista cultivo(Long id) {
            return id == null ? null : cultivosCache.computeIfAbsent(id, cultivos::vista);
        }

        String autor(Long id) {
            return autores.computeIfAbsent(id, cuentas::nombreDeCuenta);
        }

        ActividadVista vista(Actividad a, ActividadVersion v) {
            DetalleEtapa d = detallesPorVersion.get(v.getId());
            ZoneId zona = ZoneId.of(d.getZonaHoraria());
            Etapa etapa = a.etapa();
            CultivoVista cv = cultivo(a.getCultivoId());
            String zonaCodigo = cv != null ? cv.zona() : huertos.zona(d.getZonaId()).map(ZonaVista::codigo).orElse(null);
            CondicionVista lunarVista = lunar.condicion(evaluaciones.get(v.getId()), etapa, v.getFechaHecho(), zona,
                    d.getParteCosechada()).map(c -> new CondicionVista("Condición lunar", c.condicion().resultado().name(),
                    c.condicion().fase() == null ? null : c.condicion().fase().etiqueta(), c.condicion().codigo(),
                    c.condicion().mensaje(), VALOR_CALCULADA, c.reglaCodigo(), c.reglaVersion(), c.criterio(), c.fuenteId()))
                    .orElse(new CondicionVista("Condición lunar", "NO_APLICA", null, null, NO_APLICA, VALOR_CALCULADA,
                            null, null, null, null));
            List<VinculoVista> vs = new ArrayList<>();
            List<CondicionVista> condiciones = new ArrayList<>();
            for (VinculoActividad x : vinculosPorVersion.getOrDefault(v.getId(), List.of())) {
                ActividadVersion ant = versiones.findById(x.getVersionAntecedenteId()).orElseThrow();
                Actividad aa = actividades.findById(ant.getActividadId()).orElseThrow();
                vs.add(new VinculoVista(aa.getId(), aa.etapa().name(), aa.etapa().etiqueta(),
                        local(ant.getFechaHecho(), zona), x.getTipo(), ant.getNumero(),
                        versiones.vigente(ant.getActividadId()).getId().equals(ant.getId())));
                if (VinculoActividad.PREPARACION_DE_SIEMBRA.equals(x.getTipo())) {
                    long dias = ChronoUnit.DAYS.between(LocalDate.ofInstant(ant.getFechaHecho(), zona),
                            LocalDate.ofInstant(v.getFechaHecho(), zona));
                    boolean cumple = dias >= ServicioChecklist.ESPERA_PREPARACION_DIAS;
                    condiciones.add(new CondicionVista("Espera desde la preparación",
                            cumple ? VALOR_CONFORME : VALOR_NO_CONFORME, null, null,
                            "Pasaron " + dias + " días desde la preparación; la referencia es de 15 días.", VALOR_CALCULADA,
                            "ESPERA_PREPARACION", 1, "Al remover la tierra es necesario dejar 15 días para que se "
                            + "transforme en abono natural. Lineamientos del MSP (2017), página impresa 33.", null));
                }
            }
            condiciones.addAll(declaradas(etapa, d));
            return armar(a, v, d, cv, zonaCodigo, lunarVista, condiciones, vs);
        }

        private ActividadVista armar(Actividad a, ActividadVersion v, DetalleEtapa d, CultivoVista cv,
                                     String zonaCodigo, CondicionVista lunarVista, List<CondicionVista> condiciones,
                                     List<VinculoVista> vs) {
            Etapa etapa = a.etapa();
            ZoneId zona = ZoneId.of(d.getZonaHoraria());
            Long clipId = clipPorVersion.get(v.getId());
            return new ActividadVista(a.getId(), etapa, etapa.etiqueta(), a.getHuertoId(), a.getCultivoId(),
                    cv == null ? null : cv.planta(), d.getZonaId(), zonaCodigo, v.getNumero(), v.getNumero() > 1,
                    v.getFechaHecho(), local(v.getFechaHecho(), zona), a.getRegistradaEn(), autor(v.getAutorId()),
                    v.getDescripcion(), d.getDatosEtapa(), v.getTecnica() == null ? null : v.getTecnica().etiqueta(),
                    d.getParteCosechada(), v.getFotoId(), "/api/fotos/" + v.getFotoId(), publicadas.contains(v.getId()),
                    clipId, clipId == null ? null : "/api/clips/" + clipId,
                    etapa == Etapa.EMPAQUETADO ? bodega.loteDeEmpaquetado(primeraVersion(a)).orElse(null) : null,
                    d.getListaVersionId(), lunarVista, condiciones, vs);
        }

        /** Condiciones declaradas u observadas de los datos de etapa (HU-031 CA-01): ritual, humedad y secado. */
        private List<CondicionVista> declaradas(Etapa etapa, DetalleEtapa d) {
            Map<String, Object> datos = validador.leer(d.getDatosEtapa());
            return switch (etapa) {
                case SIEMBRA -> List.of(
                        declarada("Ritual de producción", datos.get("ritual")),
                        declarada("Hora del ritual", datos.get("horaRitual")),
                        declarada("Origen del material de propagación", datos.get("origenMaterial")));
                case COSECHA -> List.of(
                        declarada("Ritual de gratitud", datos.get("ritualGratitud")),
                        cosechaSinHumedad(datos.get("sinHumedad")));
                case SECADO -> List.of(duracionSecado(datos.get("inicio"), datos.get("fin")));
                // Las demás etapas no declaran condiciones propias.
                default -> List.of();
            };
        }
    }

    private static CondicionVista cosechaSinHumedad(Object seca) {
        if (seca == null) {
            return new CondicionVista("Cosecha sin humedad", VALOR_PENDIENTE, null, null,
                    "No se declaró si la planta estaba seca.", VALOR_DECLARADA, null, null, null, null);
        }
        boolean sinHumedad = Boolean.TRUE.equals(seca);
        return new CondicionVista("Cosecha sin humedad", sinHumedad ? VALOR_CONFORME : VALOR_NO_CONFORME, null, null,
                sinHumedad ? "Se declaró que se cosechó sin humedad." : "Se declaró humedad al cosechar.",
                VALOR_DECLARADA, null, null, null, null);
    }

    private static CondicionVista duracionSecado(Object inicio, Object fin) {
        if (inicio == null || fin == null) {
            return new CondicionVista("Duración del secado", VALOR_PENDIENTE, null, null,
                    "El secado sigue en curso; la referencia es de 10 a 15 días.", "OBSERVADA", null, null,
                    null, null);
        }
        long dias = ChronoUnit.DAYS.between(LocalDate.parse(inicio.toString()), LocalDate.parse(fin.toString()));
        boolean dentro = dias >= 10 && dias <= 15;
        return new CondicionVista("Duración del secado", dentro ? VALOR_CONFORME : VALOR_NO_CONFORME, null, null,
                "El secado duró " + dias + " días; la referencia es de 10 a 15 días. Orienta el "
                        + "seguimiento y no valida la calidad física.", "OBSERVADA", null, null, null, null);
    }

    private static CondicionVista declarada(String nombre, Object valor) {
        boolean hay = valor != null && !valor.toString().isBlank();
        return new CondicionVista(nombre, hay ? VALOR_DECLARADA : VALOR_PENDIENTE, null, null,
                hay ? valor.toString() : "No se declaró.", VALOR_DECLARADA, null, null, null, null);
    }

    // ================================================================ apoyo

    /** Huerto del cultivo si la cuenta lo lidera; si no, MSG-19 sin revelar si existe (HU-014 CA-05). */
    private Long huertoDeCultivoPropio(Long cultivoId) {
        LiderSesion lider = acceso.actor();
        Long huertoId = cultivos.huertoDe(cultivoId).orElse(null);
        if (huertoId == null || !acceso.tieneLiderazgoHuerto(lider.id(), huertoId)) {
            throw ErrorNegocio.de(Mensaje.MSG_19);
        }
        return huertoId;
    }

    /** Hecho de un huerto que lidera la cuenta; si no, MSG-03 sin revelar si existe (HU-016 CA-03). */
    private Actividad actividadPropia(Long actividadId) {
        acceso.actor();
        Actividad a = actividades.findById(actividadId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_03));
        acceso.exigirLiderazgoHuerto(a.getHuertoId(), Mensaje.MSG_03);
        return a;
    }

    private static String local(Instant instante, ZoneId zona) {
        LocalDateTime local = LocalDateTime.ofInstant(instante, zona);
        return local.getSecond() == 0 && local.getNano() == 0 ? FECHA_LOCAL.format(local) : local.toString();
    }

    private Long guardarFoto(ImagenValidada imagen) {
        try {
            return fotos.guardar(imagen).getId();
        } catch (DataAccessException e) {
            throw ErrorNegocio.de(Mensaje.MSG_11);
        }
    }

    private static String descripcion(String valor) {
        String d = limpio(valor);
        if (d != null && d.length() > DESCRIPCION_MAXIMA) {
            throw ErrorNegocio.campoObligatorio("Descripción (hasta 2000 caracteres)", "descripcion");
        }
        return d;
    }

    private static UUID clave(String valor) {
        if (valor == null || valor.isBlank()) {
            throw ErrorNegocio.campoObligatorio("Identificador de envío", "claveEnvio");
        }
        try {
            return UUID.fromString(valor.trim());
        } catch (IllegalArgumentException e) {
            throw new SolicitudInvalida("Clave de envío no válida");
        }
    }

    /** La fecha y hora se ingresan en la hora local del huerto (AD-10) y se guardan como instante en UTC. */
    private static LocalDateTime fechaLocal(String texto) {
        if (texto == null || texto.isBlank()) {
            throw ErrorNegocio.campoObligatorio("Fecha y hora", CAMPO_FECHA_HECHO);
        }
        try {
            return LocalDateTime.parse(texto.trim(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (DateTimeParseException e) {
            throw ErrorNegocio.campoObligatorio("Fecha y hora", CAMPO_FECHA_HECHO);
        }
    }

    private static String limpio(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
