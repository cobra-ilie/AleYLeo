package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.ProductoResponse;
import cl.aleyleo.backend.model.Accion;
import cl.aleyleo.backend.model.Favorito;
import cl.aleyleo.backend.model.Producto;
import cl.aleyleo.backend.model.Usuario;
import cl.aleyleo.backend.repository.FavoritoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Favoritos de cada cliente (también se guardan en Room en la app).
@Service
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final ActividadService actividadService;

    public FavoritoService(FavoritoRepository favoritoRepository, UsuarioService usuarioService,
                           ProductoService productoService, ActividadService actividadService) {
        this.favoritoRepository = favoritoRepository;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
        this.actividadService = actividadService;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String correo) {
        return favoritoRepository.findByUsuarioCorreo(correo).stream()
                .map(f -> ProductoResponse.desde(f.getProducto())).toList();
    }

    public void agregar(String correo, Long productoId) {
        if (favoritoRepository.findByUsuarioCorreoAndProductoId(correo, productoId).isPresent()) return;
        Usuario u = usuarioService.buscar(correo);
        Producto p = productoService.buscar(productoId);
        favoritoRepository.save(new Favorito(u, p));
        actividadService.registrar(correo, Accion.AGREGAR_FAVORITO, p.getNombre());
    }

    @Transactional
    public void quitar(String correo, Long productoId) {
        favoritoRepository.findByUsuarioCorreoAndProductoId(correo, productoId).ifPresent(f -> {
            favoritoRepository.delete(f);
            actividadService.registrar(correo, Accion.QUITAR_FAVORITO, f.getProducto().getNombre());
        });
    }
}
