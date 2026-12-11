package cl.aleyleo.backend.repository;

import cl.aleyleo.backend.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByCategoriaIdOrderByNombre(Long categoriaId);
    List<Producto> findByNombreContainingIgnoreCaseOrderByNombre(String texto);
    long countByCategoriaId(Long categoriaId);
}
