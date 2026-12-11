package cl.aleyleo.backend.repository;

import cl.aleyleo.backend.model.CarroItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CarroItemRepository extends JpaRepository<CarroItem, Long> {
    List<CarroItem> findByUsuarioCorreoOrderById(String correo);
    Optional<CarroItem> findByUsuarioCorreoAndProductoId(String correo, Long productoId);
    void deleteByUsuarioCorreo(String correo);
    void deleteByProductoId(Long productoId);
}
