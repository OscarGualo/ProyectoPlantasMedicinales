package ec.epn.huertos.huertos;

import ec.epn.huertos.acceso.ConsultaAmbitoHuerto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Implementación en M3 de la consulta que M1 necesita para autorizar por ámbito. */
@Component
@RequiredArgsConstructor
class ConsultaAmbitoHuertoJpa implements ConsultaAmbitoHuerto {

    private final HuertoRepositorio huertos;

    @Override
    @Transactional(readOnly = true)
    public Optional<UbicacionHuerto> ubicacion(Long huertoId) {
        return huertoId == null ? Optional.empty() : huertos.findById(huertoId)
                .map(ConsultaAmbitoHuertoJpa::ubicacionDe);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UbicacionHuerto> ubicaciones() {
        return huertos.findAll(org.springframework.data.domain.Sort.by("id")).stream()
                .map(ConsultaAmbitoHuertoJpa::ubicacionDe).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<java.time.ZoneId> zonaHoraria(Long huertoId) {
        return huertoId == null ? Optional.empty() : huertos.findById(huertoId)
                .map(h -> java.time.ZoneId.of(h.getZonaHoraria()));
    }

    private static UbicacionHuerto ubicacionDe(Huerto h) {
        return new UbicacionHuerto(h.getId(), h.getNombre(), h.getComunidadId(), h.getProvincia(), h.getParroquia());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HuertoGestionado> huertosDe(Collection<Long> huertoIds, Collection<Long> comunidadIds) {
        // IN () no es válido en SQL: una lista vacía se reemplaza por un identificador imposible.
        Collection<Long> ids = huertoIds.isEmpty() ? List.of(-1L) : huertoIds;
        Collection<Long> comunidades = comunidadIds.isEmpty() ? List.of(-1L) : comunidadIds;
        return huertos.deIdsOComunidades(ids, comunidades).stream()
                .map(h -> new HuertoGestionado(h.getId(), h.getNombre()))
                .toList();
    }
}
