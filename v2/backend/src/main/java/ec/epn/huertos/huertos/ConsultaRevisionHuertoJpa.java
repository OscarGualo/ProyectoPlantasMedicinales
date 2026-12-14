package ec.epn.huertos.huertos;

import ec.epn.huertos.huertos.HuertoDtos.Caracteristicas;
import ec.epn.huertos.huertos.HuertoDtos.Croquis;
import ec.epn.huertos.institucional.ConsultaRevisionHuerto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Implementación en M3 de lo que M4 necesita leer de la ficha (inversión de dependencia, sin ciclos). */
@Component
@RequiredArgsConstructor
class ConsultaRevisionHuertoJpa implements ConsultaRevisionHuerto {

    private final HuertoRepositorio huertos;
    private final RevisionHuertoRepositorio revisiones;
    private final ZonaRevisionHuertoRepositorio capturas;
    private final JsonMapper json;

    @Override
    @Transactional
    public Optional<RevisionVigente> bloquearVigente(Long huertoId) {
        return huertos.paraActualizar(huertoId)
                .flatMap(h -> revisiones.findFirstByHuertoIdOrderByNumeroDesc(huertoId))
                .map(r -> new RevisionVigente(huertoId, r.getId(), r.getNumero()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FichaRevision> ficha(Long revisionId) {
        return revisiones.findById(revisionId).map(this::fichaDe);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Integer> numeros(Collection<Long> revisionIds) {
        if (revisionIds.isEmpty()) {
            return Map.of();
        }
        return revisiones.findByIdIn(revisionIds).stream()
                .collect(Collectors.toMap(RevisionHuerto::getId, RevisionHuerto::getNumero));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, RevisionVigente> vigentes(Collection<Long> huertoIds) {
        Map<Long, RevisionVigente> mapa = new HashMap<>();
        for (Long id : huertoIds) {
            revisiones.findFirstByHuertoIdOrderByNumeroDesc(id)
                    .ifPresent(r -> mapa.put(id, new RevisionVigente(id, r.getId(), r.getNumero())));
        }
        return mapa;
    }

    private FichaRevision fichaDe(RevisionHuerto r) {
        Croquis croquis = r.getCroquis() == null ? new Croquis(null) : json.readValue(r.getCroquis(), Croquis.class);
        Caracteristicas k = r.getCaracteristicas() == null ? new Caracteristicas(null, null, null, null)
                : json.readValue(r.getCaracteristicas(), Caracteristicas.class);
        List<CampoFicha> campos = new ArrayList<>();
        campos.add(new CampoFicha("nombre", "Nombre", r.getNombre()));
        campos.add(new CampoFicha("descripcion", "Descripción", r.getDescripcion()));
        campos.add(new CampoFicha("provincia", "Provincia", r.getProvincia()));
        campos.add(new CampoFicha("parroquia", "Parroquia", r.getParroquia()));
        campos.add(new CampoFicha("direccion", "Dirección", r.getDireccion()));
        campos.add(new CampoFicha("latitud", "Latitud", texto(r.getLatitud())));
        campos.add(new CampoFicha("longitud", "Longitud", texto(r.getLongitud())));
        campos.add(new CampoFicha("superficieM2", "Superficie (m²)", texto(r.getSuperficieM2())));
        campos.add(new CampoFicha("tipoHuerto", "Tipo de huerto",
                r.getTipoHuerto() == null ? null : r.getTipoHuerto().etiqueta()));
        campos.add(new CampoFicha("plantilla", "Diseño del croquis", croquis.plantilla()));
        campos.add(new CampoFicha("tipoCerca", "Tipo de cerca",
                r.getTipoCerca() == null ? null : r.getTipoCerca().etiqueta()));
        campos.add(new CampoFicha("tipoSuelo", "Tipo de suelo", k.tipoSuelo()));
        campos.add(new CampoFicha("fuenteAgua", "Fuente de agua", k.fuenteAgua()));
        campos.add(new CampoFicha("tecnicaRiego", "Técnica de riego", k.tecnicaRiego()));
        campos.add(new CampoFicha("tipoAbono", "Tipo de abono", k.tipoAbono()));
        List<ZonaFicha> zonas = capturas.findByRevisionHuertoIdOrderByCodigo(r.getId()).stream()
                .map(z -> new ZonaFicha(z.getCodigo(), z.getNombre(), z.getTipo(), z.getGeometria())).toList();
        return new FichaRevision(r.getId(), r.getHuertoId(), r.getNumero(), r.getNombre(), campos, zonas);
    }

    private static String texto(BigDecimal b) {
        return b == null ? null : b.stripTrailingZeros().toPlainString();
    }
}
