package cl.aleyleo.backend.repository;

import cl.aleyleo.backend.model.Favorito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoritoRepository extends JpaRepository<Favorito, Long> {
    List<Favorito> findByUsuarioCorreo(String correo);
    Optional<Favorito> findByUsuarioCorreoAndProductoId(String correo, Long productoId);
    void deleteByProductoId(Long productoId);
}
