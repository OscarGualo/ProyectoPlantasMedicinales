package ec.epn.huertos.institucional;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccesoExpedienteRepositorio extends JpaRepository<AccesoExpediente, Long> {

    List<AccesoExpediente> findByExpedienteHuertoIdOrderByAccedidoEn(Long expedienteHuertoId);
}
