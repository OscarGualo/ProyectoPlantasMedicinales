package ec.epn.huertos.foro;

import ec.epn.huertos.acceso.Asignacion;
import ec.epn.huertos.acceso.AutorizacionAmbito;
import ec.epn.huertos.acceso.ConsultaPertenencia;
import ec.epn.huertos.acceso.Permiso;
import ec.epn.huertos.acceso.ServicioCuentas;
import ec.epn.huertos.acceso.TipoDocumento;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.comun.SolicitudInvalida;
import ec.epn.huertos.foro.ForoDtos.AporteEnviado;
import ec.epn.huertos.foro.ForoDtos.AportePublico;
import ec.epn.huertos.foro.ForoDtos.AporteVista;
import ec.epn.huertos.foro.ForoDtos.DecisionSolicitada;
import ec.epn.huertos.foro.ForoDtos.DecisionVista;
import ec.epn.huertos.foro.ForoDtos.EdicionAporte;
import ec.epn.huertos.foro.ForoDtos.MisAportes;
import ec.epn.huertos.foro.ForoDtos.NuevoAporte;
import ec.epn.huertos.foro.ForoDtos.Pagina;
import ec.epn.huertos.foro.ForoDtos.PendienteVista;
import ec.epn.huertos.foro.ForoDtos.RetiroForo;
import ec.epn.huertos.foro.ForoDtos.VersionVista;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Foro y moderación (M11; diseño detallado, Parte IV §4.11 y Figura 33; RV2-20).
 * <ul>
 *   <li>Proponer y editar exigen pertenencia vigente a la comunidad autora (MSG-47) y la aceptación vigente de
 *   las reglas del foro (MSG-45). Cada envío es una versión pendiente con la versión de las reglas (MSG-40).</li>
 *   <li>El líder de la comunidad autora aprueba o rechaza la versión pendiente; al aprobarla pasa a ser la
 *   versión publicada. Un rechazo exige motivo y la versión sigue privada (MSG-46).</li>
 *   <li>Una edición queda pendiente y la versión aprobada sigue visible hasta su decisión (RV2-20.3).</li>
 *   <li>El moderador de su ámbito retira el aporte publicado; si es un tema, sus respuestas salen de la consulta
 *   pública porque su visibilidad depende de la del tema (RV2-20.4, Parte III §4.6).</li>
 * </ul>
 * Las decisiones y las ediciones bloquean la identidad del aporte (Parte III §5.2).
 */
@Service
@RequiredArgsConstructor
public class ServicioForo implements ConsultaForo {

    /** Regla con que el líder revisa una versión pendiente, incluido el rechazo de una indicación sin fuente. */
    static final String REGLA_REVISION = "RV2-20.2 · Revisión de la comunidad autora";
    static final int TITULO_MAXIMO = 180;
    static final int CONTENIDO_MAXIMO = 5000;
    static final int MOTIVO_MAXIMO = 1000;
    static final int REGLA_MAXIMA = 80;

    private final AporteRepositorio aportes;
    private final AporteVersionRepositorio versiones;
    private final DecisionForoRepositorio decisiones;
    private final AutorizacionAmbito acceso;
    private final ServicioCuentas cuentas;
    private final ConsultaPertenencia pertenencias;
    private final Clock reloj;

    // ---------------------------------------------------------------- participación (RV2-20.1)

    /** HU-038 y HU-071: tema nuevo o respuesta a un tema publicado, pendiente de su líder. */
    @Transactional
    public Aporte proponer(Long autorId, NuevoAporte d) {
        if (d.comunidadId() == null) {
            throw ErrorNegocio.campoObligatorio("Comunidad", "comunidadId");
        }
        habilitarParticipacion(autorId, d.comunidadId());
        Aporte tema = null;
        if (d.temaId() != null) {
            tema = aportes.findById(d.temaId()).filter(t -> !t.esRespuesta() && t.visible())
                    .orElseThrow(() -> new SolicitudInvalida("El tema no está publicado"));
        }
        String titulo = tema == null ? exigirTitulo(d.titulo()) : null;
        String contenido = exigirContenido(d.contenido());
        Instant ahora = reloj.instant();
        Aporte a = aportes.save(new Aporte(d.comunidadId(), autorId, tema == null ? null : tema.getId(), ahora));
        versiones.save(new AporteVersion(a.getId(), 1, titulo, contenido, reglasVigentes(), autorId, ahora));
        return a;
    }

    /**
     * HU-074: edición del autor como versión pendiente nueva; la versión aprobada sigue visible. Mientras una
     * versión espera la decisión del líder no se envía otra: así el líder decide la versión que revisó.
     */
    @Transactional
    public AporteVersion editar(Long autorId, Long aporteId, EdicionAporte d) {
        Aporte a = aportes.bloquear(aporteId).filter(x -> x.getAutorId().equals(autorId))
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        habilitarParticipacion(autorId, a.getComunidadId());
        if (a.getRetiradoEn() != null || a.esRespuesta() && !temaVisible(a.getTemaId())) {
            throw new SolicitudInvalida("El aporte fue retirado");
        }
        AporteVersion ultima = versiones.findFirstByAporteIdOrderByNumeroDesc(aporteId).orElseThrow();
        if (d.versionEsperada() != ultima.getNumero()) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        if (ultimaDecision(ultima.getId()).isEmpty()) {
            throw new SolicitudInvalida("La versión anterior espera la decisión del líder");
        }
        String titulo = a.esRespuesta() ? null : exigirTitulo(d.titulo());
        String contenido = exigirContenido(d.contenido());
        return versiones.save(new AporteVersion(aporteId, ultima.getNumero() + 1, titulo, contenido,
                reglasVigentes(), autorId, reloj.instant()));
    }

    // ---------------------------------------------------------------- revisión del líder (RV2-20.2)

    /** Versión pendiente del aporte, la que decide el líder en {@code POST /api/foro/aportes/{id}/decision}. */
    @Transactional(readOnly = true)
    public Long versionPendiente(Long aporteId) {
        return versiones.findFirstByAporteIdOrderByNumeroDesc(aporteId).map(AporteVersion::getId)
                .orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
    }

    /**
     * HU-039 y HU-073: el líder de la comunidad autora aprueba o rechaza la versión. Si ya no es la última o otra
     * decisión la resolvió distinto, MSG-34; repetir la misma decisión devuelve la registrada.
     */
    @Transactional
    public DecisionForo decidir(Long liderId, Long versionId, DecisionSolicitada d) {
        AporteVersion v = versiones.findById(versionId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        Aporte a = aportes.bloquear(v.getAporteId()).orElseThrow();
        Asignacion liderazgo = acceso.exigirLiderazgoComunidad(a.getComunidadId());
        if (d.tipo() == null) {
            throw ErrorNegocio.campoObligatorio("Decisión", "tipo");
        }
        if (d.tipo() == TipoDecisionForo.RETIRADA) {
            throw new SolicitudInvalida("El retiro corresponde al moderador");
        }
        String motivo = d.tipo() == TipoDecisionForo.RECHAZADA ? exigirMotivo(d.motivo()) : null;
        AporteVersion ultima = versiones.findFirstByAporteIdOrderByNumeroDesc(a.getId()).orElseThrow();
        if (!ultima.getId().equals(versionId) || a.getRetiradoEn() != null) {
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        Optional<DecisionForo> previa = ultimaDecision(versionId);
        if (previa.isPresent()) {
            if (previa.get().getTipo() == d.tipo()) {
                return previa.get();
            }
            throw ErrorNegocio.de(Mensaje.MSG_34);
        }
        DecisionForo decision = decisiones.save(new DecisionForo(versionId, d.tipo(), liderId, liderazgo.getId(),
                REGLA_REVISION, motivo, reloj.instant()));
        if (d.tipo() == TipoDecisionForo.APROBADA) {
            a.publicar(versionId);
        }
        return decision;
    }

    /** Bandeja del líder: versiones pendientes de las comunidades que lidera, la más antigua primero. */
    @Transactional(readOnly = true)
    public List<PendienteVista> pendientes(Long liderId) {
        List<Long> comunidades = acceso.comunidadesConLiderazgo();
        List<Aporte> deComunidades = aportes.findByComunidadIdIn(comunidades).stream()
                .filter(a -> a.getRetiradoEn() == null).toList();
        Historial h = historial(deComunidades);
        Map<Long, Aporte> temas = temasDe(deComunidades);
        Map<Long, String> comunidad = pertenencias.nombresComunidades(comunidades);
        Map<Long, String> autores = cuentas.nombres(deComunidades.stream().map(Aporte::getAutorId).toList());
        return deComunidades.stream()
                .map(a -> Map.entry(a, h.ultima(a.getId())))
                .filter(e -> h.decisionesDe(e.getValue().getId()).isEmpty())
                .filter(e -> !e.getKey().esRespuesta() || temas.containsKey(e.getKey().getTemaId())
                        && temas.get(e.getKey().getTemaId()).visible())
                .sorted(Comparator.comparing(e -> e.getValue().getEnviadaEn()))
                .map(e -> {
                    Aporte a = e.getKey();
                    AporteVersion v = e.getValue();
                    AporteVersion publicada = h.version(a.getVersionPublicadaId());
                    return new PendienteVista(a.getId(), v.getId(), v.getNumero(), a.esRespuesta(),
                            tituloDelHilo(a, h, temas), comunidad.get(a.getComunidadId()), autores.get(a.getAutorId()),
                            v.getTitulo(), v.getContenido(), v.getEnviadaEn(),
                            publicada == null ? null : publicada.getTitulo(),
                            publicada == null ? null : publicada.getContenido());
                })
                .toList();
    }

    // ---------------------------------------------------------------- moderación (RV2-20.4)

    /**
     * HU-075: el moderador con ámbito sobre la comunidad autora retira el aporte publicado con regla y motivo. El
     * retiro se registra sobre la versión publicada; repetirlo devuelve el retiro registrado.
     */
    @Transactional
    public DecisionForo retirar(Long moderadorId, Long aporteId, RetiroForo r) {
        Aporte a = aportes.bloquear(aporteId).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_47));
        Asignacion moderacion = acceso.exigirEnComunidad(Permiso.MODERACION, a.getComunidadId());
        String regla = r.reglaAplicada() == null ? "" : r.reglaAplicada().trim();
        if (regla.isEmpty()) {
            throw ErrorNegocio.campoObligatorio("Regla aplicada", "reglaAplicada");
        }
        if (regla.length() > REGLA_MAXIMA) {
            throw new SolicitudInvalida("La regla supera los " + REGLA_MAXIMA + " caracteres");
        }
        String motivo = exigirMotivo(r.motivo());
        if (a.getRetiradoEn() != null) {
            return ultimaDecision(a.getVersionPublicadaId()).filter(x -> x.getTipo() == TipoDecisionForo.RETIRADA)
                    .orElseThrow();
        }
        if (a.getVersionPublicadaId() == null) {
            throw new SolicitudInvalida("El aporte no está publicado");
        }
        Instant ahora = reloj.instant();
        DecisionForo retiro = decisiones.save(new DecisionForo(a.getVersionPublicadaId(), TipoDecisionForo.RETIRADA,
                moderadorId, moderacion.getId(), regla, motivo, ahora));
        a.retirar(ahora);
        return retiro;
    }

    // ---------------------------------------------------------------- consultas

    /** HU-070: temas publicados de la página con sus respuestas publicadas; sin versiones pendientes. */
    @Override
    @Transactional(readOnly = true)
    public List<AportePublico> publicados(Pagina p) {
        List<Aporte> temas = aportes.temasVisibles(PageRequest.of(p.numero(), p.tamano()));
        if (temas.isEmpty()) {
            return List.of();
        }
        List<Aporte> respuestas = aportes.respuestasVisibles(temas.stream().map(Aporte::getId).toList());
        List<Aporte> todos = Stream.concat(temas.stream(), respuestas.stream()).toList();
        Map<Long, AporteVersion> publicadas = versiones.findAllById(
                        todos.stream().map(Aporte::getVersionPublicadaId).toList()).stream()
                .collect(Collectors.toMap(AporteVersion::getId, Function.identity()));
        Map<Long, Instant> aprobadas = decisiones.findByAporteVersionIdInOrderByDecididaEnAscIdAsc(publicadas.keySet())
                .stream().filter(x -> x.getTipo() == TipoDecisionForo.APROBADA)
                .collect(Collectors.toMap(DecisionForo::getAporteVersionId, DecisionForo::getDecididaEn, (x, y) -> y));
        Map<Long, String> autores = cuentas.nombres(todos.stream().map(Aporte::getAutorId).toList());
        Map<Long, String> comunidades = pertenencias.nombresComunidades(
                todos.stream().map(Aporte::getComunidadId).collect(Collectors.toSet()));
        Map<Long, String> tituloTema = temas.stream().collect(Collectors.toMap(Aporte::getId,
                t -> publicadas.get(t.getVersionPublicadaId()).getTitulo()));
        List<AportePublico> salida = new ArrayList<>();
        for (Aporte t : temas) {
            salida.add(publico(t, tituloTema, publicadas, aprobadas, autores, comunidades));
            respuestas.stream().filter(r -> r.getTemaId().equals(t.getId()))
                    .forEach(r -> salida.add(publico(r, tituloTema, publicadas, aprobadas, autores, comunidades)));
        }
        return salida;
    }

    /** HU-072: aportes propios con el estado de cada versión y el motivo de un rechazo o retiro (MSG-46). */
    @Transactional(readOnly = true)
    public MisAportes misAportes(Long autorId) {
        List<Aporte> propios = aportes.findByAutorIdOrderByCreadoEnDesc(autorId);
        return new MisAportes(pertenencias.comunidadesDe(autorId, reloj.instant()),
                cuentas.vigenteDe(TipoDocumento.REGLAS_FORO),
                cuentas.aceptacionPendiente(autorId, TipoDocumento.REGLAS_FORO).isEmpty(),
                vistas(propios));
    }

    /** Aporte propio recién enviado o editado, para la respuesta con MSG-40. */
    @Transactional(readOnly = true)
    public AporteEnviado enviado(Long aporteId) {
        Aporte a = aportes.findById(aporteId).orElseThrow();
        return new AporteEnviado(Mensaje.MSG_40.texto(), vistas(List.of(a)).getFirst());
    }

    /** Decisión registrada con el nombre de quien decidió. */
    @Transactional(readOnly = true)
    public DecisionVista vista(DecisionForo d) {
        AporteVersion v = versiones.findById(d.getAporteVersionId()).orElseThrow();
        return new DecisionVista(d.getId(), v.getAporteId(), v.getId(), v.getNumero(), d.getTipo(),
                d.getReglaAplicada(), d.getMotivo(), cuentas.nombres(List.of(d.getActorId())).get(d.getActorId()),
                d.getDecididaEn());
    }

    // ---------------------------------------------------------------- apoyo

    private void habilitarParticipacion(Long autorId, Long comunidadId) {
        acceso.exigirPertenencia(comunidadId);
        cuentas.exigirAceptacionVigente(autorId, List.of(TipoDocumento.REGLAS_FORO));
    }

    private Long reglasVigentes() {
        return cuentas.vigenteDe(TipoDocumento.REGLAS_FORO).id();
    }

    private boolean temaVisible(Long temaId) {
        return aportes.findById(temaId).map(Aporte::visible).orElse(false);
    }

    private Optional<DecisionForo> ultimaDecision(Long versionId) {
        List<DecisionForo> ds = decisiones.findByAporteVersionIdInOrderByDecididaEnAscIdAsc(List.of(versionId));
        return ds.isEmpty() ? Optional.empty() : Optional.of(ds.getLast());
    }

    private static String exigirTitulo(String titulo) {
        String t = titulo == null ? "" : titulo.trim();
        if (t.isEmpty()) {
            throw ErrorNegocio.campoObligatorio("Título", "titulo");
        }
        if (t.length() > TITULO_MAXIMO) {
            throw new SolicitudInvalida("El título supera los " + TITULO_MAXIMO + " caracteres");
        }
        return t;
    }

    private static String exigirContenido(String contenido) {
        String c = contenido == null ? "" : contenido.trim();
        if (c.isEmpty()) {
            throw ErrorNegocio.campoObligatorio("Contenido", "contenido");
        }
        if (c.length() > CONTENIDO_MAXIMO) {
            throw new SolicitudInvalida("El contenido supera los " + CONTENIDO_MAXIMO + " caracteres");
        }
        return c;
    }

    private static String exigirMotivo(String motivo) {
        String m = motivo == null ? "" : motivo.trim();
        if (m.isEmpty()) {
            throw ErrorNegocio.campoObligatorio("Motivo", "motivo");
        }
        if (m.length() > MOTIVO_MAXIMO) {
            throw new SolicitudInvalida("El motivo supera los " + MOTIVO_MAXIMO + " caracteres");
        }
        return m;
    }

    private static AportePublico publico(Aporte a, Map<Long, String> tituloTema, Map<Long, AporteVersion> publicadas,
                                         Map<Long, Instant> aprobadas, Map<Long, String> autores,
                                         Map<Long, String> comunidades) {
        AporteVersion v = publicadas.get(a.getVersionPublicadaId());
        Long tema = a.esRespuesta() ? a.getTemaId() : a.getId();
        return new AportePublico(a.getId(), a.getTemaId(), tituloTema.get(tema), v.getContenido(),
                autores.get(a.getAutorId()), comunidades.get(a.getComunidadId()), aprobadas.get(v.getId()));
    }

    private List<AporteVista> vistas(List<Aporte> lista) {
        if (lista.isEmpty()) {
            return List.of();
        }
        Historial h = historial(lista);
        Map<Long, Aporte> temas = temasDe(lista);
        Map<Long, String> comunidades = pertenencias.nombresComunidades(
                lista.stream().map(Aporte::getComunidadId).collect(Collectors.toSet()));
        return lista.stream().map(a -> {
            List<VersionVista> vs = h.versionesDe(a.getId()).stream().map(v -> {
                Optional<DecisionForo> ultima = h.decisionesDe(v.getId()).stream().reduce((x, y) -> y);
                EstadoAporte estado = EstadoAporte.de(ultima.orElse(null));
                String motivo = ultima.map(DecisionForo::getMotivo).orElse(null);
                String mensaje = switch (estado) {
                    case PENDIENTE -> Mensaje.MSG_40.texto();
                    case RECHAZADA -> Mensaje.MSG_46.texto(motivo);
                    default -> null;
                };
                return new VersionVista(v.getId(), v.getNumero(), v.getTitulo(), v.getContenido(), v.getEnviadaEn(),
                        estado, motivo, ultima.map(DecisionForo::getDecididaEn).orElse(null), mensaje);
            }).toList();
            boolean temaVisible = !a.esRespuesta() || temas.containsKey(a.getTemaId())
                    && temas.get(a.getTemaId()).visible();
            boolean visible = a.visible() && temaVisible;
            boolean editable = a.getRetiradoEn() == null && temaVisible
                    && vs.getLast().estado() != EstadoAporte.PENDIENTE;
            AporteVersion publicada = h.version(a.getVersionPublicadaId());
            return new AporteVista(a.getId(), a.getTemaId(), tituloDelHilo(a, h, temas),
                    comunidades.get(a.getComunidadId()), a.getCreadoEn(),
                    publicada == null ? null : publicada.getNumero(), visible, a.getRetiradoEn(), editable, vs);
        }).toList();
    }

    /** Título del hilo: el de la versión publicada del tema o, si aún no se publica, el de su última versión. */
    private static String tituloDelHilo(Aporte a, Historial h, Map<Long, Aporte> temas) {
        Aporte tema = a.esRespuesta() ? temas.get(a.getTemaId()) : a;
        if (tema == null) {
            return null;
        }
        AporteVersion publicada = h.version(tema.getVersionPublicadaId());
        if (publicada != null) {
            return publicada.getTitulo();
        }
        List<AporteVersion> vs = h.versionesDe(tema.getId());
        return vs.isEmpty() ? null : vs.getLast().getTitulo();
    }

    private Map<Long, Aporte> temasDe(Collection<Aporte> lista) {
        Set<Long> ids = lista.stream().map(Aporte::getTemaId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, Aporte> temas = new java.util.HashMap<>();
        lista.stream().filter(a -> !a.esRespuesta()).forEach(a -> temas.put(a.getId(), a));
        ids.removeAll(temas.keySet());
        aportes.findAllById(ids).forEach(t -> temas.put(t.getId(), t));
        return temas;
    }

    /** Versiones y decisiones de los aportes pedidos y de sus temas, en una sola lectura. */
    private Historial historial(Collection<Aporte> lista) {
        Set<Long> ids = new HashSet<>();
        lista.forEach(a -> {
            ids.add(a.getId());
            if (a.esRespuesta()) {
                ids.add(a.getTemaId());
            }
        });
        List<AporteVersion> vs = ids.isEmpty() ? List.of() : versiones.findByAporteIdInOrderByAporteIdAscNumeroAsc(ids);
        List<DecisionForo> ds = vs.isEmpty() ? List.of()
                : decisiones.findByAporteVersionIdInOrderByDecididaEnAscIdAsc(vs.stream().map(AporteVersion::getId).toList());
        return new Historial(vs, ds);
    }

    private record Historial(List<AporteVersion> versiones, List<DecisionForo> decisiones) {

        List<AporteVersion> versionesDe(Long aporteId) {
            return versiones.stream().filter(v -> v.getAporteId().equals(aporteId)).toList();
        }

        AporteVersion ultima(Long aporteId) {
            return versionesDe(aporteId).getLast();
        }

        AporteVersion version(Long versionId) {
            return versionId == null ? null
                    : versiones.stream().filter(v -> v.getId().equals(versionId)).findFirst().orElse(null);
        }

        List<DecisionForo> decisionesDe(Long versionId) {
            return decisiones.stream().filter(d -> d.getAporteVersionId().equals(versionId)).toList();
        }
    }
}
