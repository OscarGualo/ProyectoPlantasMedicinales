package ec.epn.huertos.comunidades;

import ec.epn.huertos.acceso.ConsultaPertenencia;
import ec.epn.huertos.huertos.ConsultaComunidad;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Consultas que M2 ofrece a M1 (pertenencia vigente) y a M3 (nombre y contacto de la comunidad) mediante
 * interfaces definidas en esos módulos. Van en un componente aparte del servicio para no formar ciclos de
 * dependencia entre beans.
 */
@Component
@RequiredArgsConstructor
class ConsultasComunidad implements ConsultaPertenencia, ConsultaComunidad {

    private final ComunidadRepositorio comunidades;
    private final IntegranteRepositorio integrantes;

    @Override
    @Transactional(readOnly = true)
    public boolean vigente(Long usuarioId, Long comunidadId, Instant t) {
        return integrantes.findByUsuarioIdAndComunidadIdAndFinVigenciaIsNull(usuarioId, comunidadId)
                .map(i -> i.vigenteEn(t)).orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Long> integranteVigente(Long usuarioId, Long comunidadId, Instant t) {
        return integrantes.findByUsuarioIdAndComunidadIdAndFinVigenciaIsNull(usuarioId, comunidadId)
                .filter(i -> i.vigenteEn(t)).map(Integrante::getId);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Map<Long, String> nombresIntegrantes(java.util.Collection<Long> integranteIds) {
        return integranteIds.isEmpty() ? java.util.Map.of() : integrantes.findAllById(integranteIds).stream()
                .collect(java.util.stream.Collectors.toMap(Integrante::getId, Integrante::getNombre));
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Map<Long, String> nombresComunidades(java.util.Collection<Long> comunidadIds) {
        return comunidadIds.isEmpty() ? java.util.Map.of() : comunidades.findAllById(comunidadIds).stream()
                .collect(java.util.stream.Collectors.toMap(Comunidad::getId, Comunidad::getNombre));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComunidadVinculada> comunidadesDe(Long usuarioId, Instant t) {
        return integrantes.findByUsuarioIdOrderById(usuarioId).stream()
                .filter(i -> i.vigenteEn(t))
                .map(i -> new ComunidadVinculada(i.getComunidadId(),
                        comunidades.findById(i.getComunidadId()).map(Comunidad::getNombre).orElse(null)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DatosComunidad> datos(Long comunidadId) {
        return comunidades.findById(comunidadId)
                .map(c -> new DatosComunidad(c.getId(), c.getNombre(), c.getContactoResponsable()));
    }
}
