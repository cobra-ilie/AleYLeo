package cl.aleyleo.backend.repository;

import cl.aleyleo.backend.model.EstadoPedido;
import cl.aleyleo.backend.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioCorreoOrderByFechaDesc(String correo);
    List<Pedido> findByEstadoOrderByFechaDesc(EstadoPedido estado);
    List<Pedido> findAllByOrderByFechaDesc();
}
