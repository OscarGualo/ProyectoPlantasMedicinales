package ec.epn.huertos.actividades;

import ec.epn.huertos.actividades.ActividadDtos.ResultadoSolicitado;
import ec.epn.huertos.comun.ErrorNegocio;
import ec.epn.huertos.comun.Mensaje;
import ec.epn.huertos.luna.CondicionLunar;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Checklist versionado de cada hecho (M7; HU-031, HU-016 CA-07; RV2-13). Lo invoca {@link ServicioActividades},
 * que ya autorizó la operación. Los controles automáticos los calcula el servidor; los humanos los marca el líder.
 */
@Service
@RequiredArgsConstructor
class ServicioChecklist {

    static final String PRACTICA_GENERAL = "GENERAL";
    static final int ESPERA_PREPARACION_DIAS = 15;

    private final ListaChequeoVersionRepositorio listas;
    private final ListaChequeoItemRepositorio items;
    private final RevisionChecklistRepositorio revisiones;
    private final ResultadoItemRepositorio resultados;

    /** Datos de una versión que usan los controles automáticos. {@code diasEspera} es nulo sin preparación. */
    record Contexto(Long versionId, Long listaVersionId, CondicionLunar.Resultado lunar, String mensajeLunar,
                    Long diasEspera, Long evidenciaPreviaVersionId) {
    }

    record Control(ListaChequeoItem item, ResultadoControl resultado, String motivo) {
    }

    /** Estado vigente: la última revisión de la versión, o los automáticos calculados y los humanos pendientes. */
    record Estado(ListaChequeoVersion lista, RevisionChecklist revision, List<Control> controles) {
    }

    /** Lista vigente de la práctica general para la etapa en el instante dado (RV2-13.1). */
    @Transactional(readOnly = true)
    public Optional<Long> listaVigente(Etapa etapa, Instant t) {
        return listas.findByEtapaAndPracticaCodigoOrderByNumeroDesc(etapa.name(), PRACTICA_GENERAL).stream()
                .filter(l -> l.vigenteEn(t)).map(ListaChequeoVersion::getId).findFirst();
    }

    @Transactional(readOnly = true)
    public Optional<Estado> estado(Contexto c) {
        return estadoDe(c);
    }

    private Optional<Estado> estadoDe(Contexto c) {
        if (c.listaVersionId() == null) {
            return Optional.empty();
        }
        ListaChequeoVersion lista = listas.findById(c.listaVersionId()).orElseThrow();
        List<ListaChequeoItem> deLista = items.findByListaVersionIdOrderByOrden(lista.getId());
        Optional<RevisionChecklist> ultima = revisiones.findFirstByActividadVersionIdOrderByNumeroDesc(c.versionId());
        Map<Long, ResultadoItem> guardados = ultima.map(r -> resultados.findByRevisionChecklistId(r.getId()).stream()
                .collect(Collectors.toMap(ResultadoItem::getItemId, Function.identity()))).orElse(Map.of());
        List<Control> controles = new ArrayList<>();
        for (ListaChequeoItem i : deLista) {
            ResultadoItem g = guardados.get(i.getId());
            if ("FOTO_COMPARA_AVANCE".equals(i.getCodigo()) && g != null
                    && !java.util.Objects.equals(ultima.orElseThrow().getEvidenciaPreviaVersionId(),
                    c.evidenciaPreviaVersionId())) {
                controles.add(new Control(i, ResultadoControl.PENDIENTE, "La evidencia anterior cambió; revisa las dos fotos."));
                continue;
            }
            controles.add(g != null ? new Control(i, g.getResultado(), g.getMotivo())
                    : i.automatico() ? automatico(i, c) : new Control(i, ResultadoControl.PENDIENTE, null));
        }
        return Optional.of(new Estado(lista, ultima.orElse(null), controles));
    }

    /** Resultado guardado de cada control en una revisión: {ítem, resultado_item}. */
    @Transactional(readOnly = true)
    public Map<Long, Long> resultadosDe(Long revisionId) {
        return resultados.findByRevisionChecklistId(revisionId).stream()
                .collect(Collectors.toMap(ResultadoItem::getItemId, ResultadoItem::getId));
    }

    /** Resultado de cada resultado de control pedido: {resultado_item, CUMPLE/NO_CUMPLE/…}. */
    @Transactional(readOnly = true)
    public Map<Long, String> resultados(java.util.Collection<Long> resultadoItemIds) {
        return resultadoItemIds.isEmpty() ? Map.of() : resultados.findAllById(resultadoItemIds).stream()
                .collect(Collectors.toMap(ResultadoItem::getId, r -> r.getResultado().name()));
    }

    /**
     * HU-031 CA-02 y CA-04: registra una revisión nueva con el resultado de cada control humano; los automáticos se
     * calculan. No cumple y no aplica exigen motivo (MSG-54 sobre {@code item-<código>}); los controles no enviados
     * conservan su resultado anterior.
     */
    @Transactional
    public RevisionChecklist revisar(Contexto c, List<ResultadoSolicitado> pedidos, Long actor, Instant t) {
        Estado actual = estadoDe(c).orElseThrow(() -> ErrorNegocio.de(Mensaje.MSG_38));
        Map<String, ResultadoSolicitado> porCodigo = pedidos == null ? Map.of() : pedidos.stream()
                .filter(p -> p != null && p.codigo() != null)
                .collect(Collectors.toMap(ResultadoSolicitado::codigo, Function.identity(), (a, b) -> b));
        List<Control> nuevos = new ArrayList<>();
        for (Control anterior : actual.controles()) {
            ListaChequeoItem i = anterior.item();
            if (i.automatico()) {
                nuevos.add(automatico(i, c));
                continue;
            }
            ResultadoSolicitado p = porCodigo.get(i.getCodigo());
            if (p == null) {
                nuevos.add(anterior);
                continue;
            }
            ResultadoControl r = resultadoDe(p.resultado(), i);
            if ("FOTO_COMPARA_AVANCE".equals(i.getCodigo()) && r == ResultadoControl.CUMPLE
                    && c.evidenciaPreviaVersionId() == null) {
                throw ErrorNegocio.campoObligatorio("Otra evidencia anterior del mismo cultivo", "item-" + i.getCodigo());
            }
            String motivo = p.motivo() == null || p.motivo().isBlank() ? null : p.motivo().trim();
            if (r.exigeMotivo() && motivo == null) {
                throw ErrorNegocio.enCampo(Mensaje.MSG_54, "item-" + i.getCodigo(), r.etiqueta(), i.getEnunciado());
            }
            nuevos.add(new Control(i, r, motivo));
        }
        if (actual.revision() != null && nuevos.equals(actual.controles())
                && java.util.Objects.equals(actual.revision().getEvidenciaPreviaVersionId(), c.evidenciaPreviaVersionId())) {
            return actual.revision();
        }
        return guardar(c, actual.lista(), nuevos, actor, t);
    }

    /**
     * HU-016 CA-07: tras una corrección, la versión nueva hereda la revisión anterior salvo los controles que dependen
     * de lo que cambió ({@code FOTO_}, {@code LUNA_}, {@code FECHA_}, {@code DATOS_}), que vuelven a pendiente. Los
     * automáticos se recalculan. Sin revisión previa no se crea ninguna.
     */
    @Transactional
    public void arrastrar(Contexto anterior, Contexto nuevo, Set<String> afectados, Long actor, Instant t) {
        Optional<Estado> previo = estadoDe(anterior);
        if (previo.isEmpty() || previo.get().revision() == null || nuevo.listaVersionId() == null) {
            return;
        }
        ListaChequeoVersion lista = listas.findById(nuevo.listaVersionId()).orElseThrow();
        Map<String, Control> anteriores = previo.get().controles().stream()
                .collect(Collectors.toMap(c -> c.item().getCodigo(), Function.identity()));
        List<Control> controles = new ArrayList<>();
        for (ListaChequeoItem i : items.findByListaVersionIdOrderByOrden(lista.getId())) {
            Control c = anteriores.get(i.getCodigo());
            if (i.automatico()) {
                controles.add(automatico(i, nuevo));
            } else if (c == null || !i.getEnunciado().equals(c.item().getEnunciado())
                    || ("FOTO_COMPARA_AVANCE".equals(i.getCodigo())
                    && !java.util.Objects.equals(anterior.evidenciaPreviaVersionId(), nuevo.evidenciaPreviaVersionId()))
                    || afectados.stream().anyMatch(p -> i.getCodigo().startsWith(p))) {
                controles.add(new Control(i, ResultadoControl.PENDIENTE, null));
            } else {
                controles.add(new Control(i, c.resultado(), c.motivo()));
            }
        }
        guardar(nuevo, lista, controles, actor, t);
    }

    private RevisionChecklist guardar(Contexto c, ListaChequeoVersion lista, List<Control> controles, Long actor,
                                      Instant t) {
        int numero = revisiones.findFirstByActividadVersionIdOrderByNumeroDesc(c.versionId())
                .map(RevisionChecklist::getNumero).orElse(0) + 1;
        RevisionChecklist r = revisiones.saveAndFlush(new RevisionChecklist(c.versionId(), lista.getId(), numero,
                actor, t, c.evidenciaPreviaVersionId()));
        for (Control control : controles) {
            resultados.save(new ResultadoItem(r, control.item(), control.resultado(), control.motivo(), actor, t));
        }
        resultados.flush();
        return r;
    }

    /** Controles que calcula el servidor a partir de la versión (RV2-13.1: comprobación automática). */
    private static Control automatico(ListaChequeoItem i, Contexto c) {
        String codigo = i.getCodigo();
        if (codigo.startsWith("FOTO_")) {
            // Toda versión confirmada tiene una foto admitida (RV2-08.1).
            return new Control(i, ResultadoControl.CUMPLE, null);
        }
        if (codigo.startsWith("LUNA_")) {
            return switch (c.lunar()) {
                case CONFORME -> new Control(i, ResultadoControl.CUMPLE, null);
                case NO_CONFORME -> new Control(i, ResultadoControl.NO_CUMPLE, c.mensajeLunar());
                case PENDIENTE -> new Control(i, ResultadoControl.PENDIENTE, c.mensajeLunar());
                case NO_APLICA -> new Control(i, ResultadoControl.NO_APLICA, "La etapa no tiene regla lunar.");
            };
        }
        if (codigo.startsWith("FECHA_ESPERA")) {
            if (c.diasEspera() == null) {
                return new Control(i, ResultadoControl.PENDIENTE, "Sin preparación de la zona vinculada.");
            }
            return c.diasEspera() >= ESPERA_PREPARACION_DIAS ? new Control(i, ResultadoControl.CUMPLE, null)
                    : new Control(i, ResultadoControl.NO_CUMPLE, "Pasaron " + c.diasEspera()
                    + " días desde la preparación; la referencia es de " + ESPERA_PREPARACION_DIAS + " días.");
        }
        return new Control(i, ResultadoControl.PENDIENTE, null);
    }

    private static ResultadoControl resultadoDe(String valor, ListaChequeoItem i) {
        try {
            return ResultadoControl.valueOf(valor == null ? "" : valor.trim());
        } catch (IllegalArgumentException e) {
            throw ErrorNegocio.campoObligatorio("Resultado de «" + i.getEnunciado() + "»", "item-" + i.getCodigo());
        }
    }
}
