package cl.aleyleo.backend.repository;

import cl.aleyleo.backend.model.PedidoDetalle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoDetalleRepository extends JpaRepository<PedidoDetalle, Long> {
    boolean existsByProductoId(Long productoId);
}
