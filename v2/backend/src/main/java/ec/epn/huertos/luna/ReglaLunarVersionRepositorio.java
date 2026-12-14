package ec.epn.huertos.luna;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReglaLunarVersionRepositorio extends JpaRepository<ReglaLunarVersion, Long> {

    Optional<ReglaLunarVersion> findByCodigoAndVersion(String codigo, int version);
}
