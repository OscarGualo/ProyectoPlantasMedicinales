package ec.epn.huertos.actividades;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListaChequeoItemRepositorio extends JpaRepository<ListaChequeoItem, Long> {

    List<ListaChequeoItem> findByListaVersionIdOrderByOrden(Long listaVersionId);
}
