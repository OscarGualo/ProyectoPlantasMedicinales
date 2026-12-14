package ec.epn.huertos.actividades;

import ec.epn.huertos.bodega.ConsultaOrigenLote;
import ec.epn.huertos.cultivos.ServicioCultivos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

/** Implementación en M7 del origen de un lote que consulta M9 (cosecha y empaquetado del ciclo). */
@Component
@RequiredArgsConstructor
class ConsultaOrigenLoteJpa implements ConsultaOrigenLote {

    private final ActividadVersionRepositorio versiones;
    private final DetalleEtapaRepositorio detalles;
    private final ServicioCultivos cultivos;

    @Override
    @Transactional(readOnly = true)
    public Optional<OrigenVista> origen(Long cosechaVersionId, Long empaquetadoVersionId) {
        Optional<ActividadVersion> cosecha = versiones.findById(cosechaVersionId);
        Optional<DetalleEtapa> detalle = detalles.findById(cosechaVersionId);
        if (cosecha.isEmpty() || detalle.isEmpty()) {
            return Optional.empty();
        }
        DetalleEtapa d = detalle.get();
        LocalDate fecha = LocalDate.ofInstant(cosecha.get().getFechaHecho(), ZoneId.of(d.getZonaHoraria()));
        String planta = d.getCultivoId() == null ? null : cultivos.vista(d.getCultivoId()).planta();
        Long empaquetado = versiones.findById(empaquetadoVersionId).map(ActividadVersion::getActividadId).orElse(null);
        return Optional.of(new OrigenVista(cosecha.get().getActividadId(), fecha, planta, d.getParteCosechada(),
                empaquetado));
    }
}
