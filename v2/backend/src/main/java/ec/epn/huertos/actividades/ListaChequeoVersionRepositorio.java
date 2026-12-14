package ec.epn.huertos.actividades;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListaChequeoVersionRepositorio extends JpaRepository<ListaChequeoVersion, Long> {

    List<ListaChequeoVersion> findByEtapaAndPracticaCodigoOrderByNumeroDesc(String etapa, String practicaCodigo);
}
