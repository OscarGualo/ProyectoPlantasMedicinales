package ec.epn.huertos.juego;

import ec.epn.huertos.institucional.DecisionHito;
import ec.epn.huertos.institucional.ServicioRevisionInstitucional.VerificacionRespaldo;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Estado leído de un conjunto de hitos: respaldos y sus versiones, confirmaciones del líder, verificación del MSP
 * (leída de M4) y huertos públicos (leídos de M3). A partir de él se derivan el tablero privado y el ranking público
 * sin guardar saldos (RV2-17).
 */
record Instantanea(Map<Long, HitoHuerto> hitos, Map<Long, MisionCampana> misiones,
                   Map<Long, List<Respaldo>> respaldosPorHito, Map<Long, List<RespaldoVersion>> versionesPorRespaldo,
                   Map<Long, ConfirmacionRespaldo> confirmaciones,
                   Map<Long, List<VerificacionRespaldo>> verificacionesPorVersion, Set<Long> huertosPublicos) {

    private static final Comparator<DecisionHito> CRONOLOGICO = Comparator.comparing(DecisionHito::getDecididaEn)
            .thenComparing(DecisionHito::getId);

    record EstadoRespaldo(Respaldo respaldo, RespaldoVersion vigente, ConfirmacionRespaldo confirmacion,
                          Verificacion verificacion, DecisionHito decision) {

        /** Versión vigente completa y confirmada por el líder: sostiene la recompensa del tablero. */
        boolean sostiene() {
            return vigente.getCondicionCalculada() == CondicionRespaldo.COMPLETA && confirmacion != null;
        }

        boolean verificado() {
            return sostiene() && verificacion == Verificacion.VERIFICADA;
        }
    }

    record EstadoHito(HitoHuerto hito, MisionCampana mision, Situacion situacion, int puntosPrivados,
                      int puntosPublicos, List<EstadoRespaldo> respaldos, DecisionHito decisionMsp) {
    }

    /** Versión vigente (la de mayor número) de un respaldo. */
    RespaldoVersion vigente(Long respaldoId) {
        List<RespaldoVersion> vs = versionesPorRespaldo.getOrDefault(respaldoId, List.of());
        return vs.isEmpty() ? null : vs.getLast();
    }

    boolean esVigente(Long respaldoVersionId) {
        return versionesPorRespaldo.values().stream().filter(vs -> !vs.isEmpty())
                .anyMatch(vs -> vs.getLast().getId().equals(respaldoVersionId));
    }

    EstadoRespaldo estadoRespaldo(Respaldo r) {
        RespaldoVersion v = vigente(r.getId());
        List<VerificacionRespaldo> evaluados = verificacionesPorVersion.getOrDefault(v.getId(), List.of());
        DecisionHito ultima = evaluados.stream().flatMap(e -> e.decisiones().stream()).max(CRONOLOGICO).orElse(null);
        Verificacion verificacion = ultima != null ? Verificacion.valueOf(ultima.getTipo().name())
                : evaluados.isEmpty() ? Verificacion.SIN_ENVIAR : Verificacion.PENDIENTE_MSP;
        return new EstadoRespaldo(r, v, confirmaciones.get(v.getId()), verificacion, ultima);
    }

    EstadoHito estado(Long hitoId) {
        HitoHuerto h = hitos.get(hitoId);
        MisionCampana m = misiones.get(h.getMisionCampanaId());
        List<EstadoRespaldo> rs = respaldosPorHito.getOrDefault(hitoId, List.of()).stream()
                .filter(r -> vigente(r.getId()) != null).map(this::estadoRespaldo).toList();
        List<EstadoRespaldo> sostienen = rs.stream().filter(EstadoRespaldo::sostiene).toList();
        Situacion s;
        DecisionHito decision = null;
        if (!sostienen.isEmpty()) {
            if (sostienen.stream().anyMatch(EstadoRespaldo::verificado)) {
                s = Situacion.VERIFICADO;
            } else {
                EstadoRespaldo conDecision = sostienen.stream().filter(e -> e.decision() != null)
                        .max(Comparator.comparing(EstadoRespaldo::decision, CRONOLOGICO)).orElse(null);
                if (conDecision != null && conDecision.verificacion() == Verificacion.OBSERVADA) {
                    s = Situacion.OBSERVADO;
                    decision = conDecision.decision();
                } else if (conDecision != null && conDecision.verificacion() == Verificacion.REVOCADA) {
                    s = Situacion.REVOCADO;
                    decision = conDecision.decision();
                } else {
                    s = Situacion.REPORTADO;
                }
            }
        } else if (rs.stream().anyMatch(e -> e.vigente().getCondicionCalculada() != CondicionRespaldo.INCUMPLIDA)) {
            s = Situacion.PENDIENTE_REVISION;
        } else if (!rs.isEmpty()) {
            s = Situacion.INCUMPLIDO;
        } else {
            s = Situacion.SIN_RESPALDO;
        }
        int privados = sostienen.isEmpty() ? 0 : m.getPuntosHuerto();
        int publicos = huertosPublicos.contains(h.getHuertoId()) && s == Situacion.VERIFICADO ? m.getPuntosHuerto() : 0;
        return new EstadoHito(h, m, s, privados, publicos, rs, decision);
    }

    int privado(Long huertoId) {
        return hitos.values().stream().filter(h -> h.getHuertoId().equals(huertoId))
                .mapToInt(h -> estado(h.getId()).puntosPrivados()).sum();
    }

    int publico(Long huertoId) {
        return hitos.values().stream().filter(h -> h.getHuertoId().equals(huertoId))
                .mapToInt(h -> estado(h.getId()).puntosPublicos()).sum();
    }
}
