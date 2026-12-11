package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.CarroItemResponse;
import cl.aleyleo.backend.exception.NegocioException;
import cl.aleyleo.backend.model.Accion;
import cl.aleyleo.backend.model.CarroItem;
import cl.aleyleo.backend.model.Producto;
import cl.aleyleo.backend.repository.CarroItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

// Carro de compras de cada cliente (también se guarda en Room en la app).
@Service
public class CarroService {

    private final CarroItemRepository carroItemRepository;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final ActividadService actividadService;

    public CarroService(CarroItemRepository carroItemRepository, UsuarioService usuarioService,
                        ProductoService productoService, ActividadService actividadService) {
        this.carroItemRepository = carroItemRepository;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
        this.actividadService = actividadService;
    }

    @Transactional(readOnly = true)
    public List<CarroItemResponse> listar(String correo) {
        return carroItemRepository.findByUsuarioCorreoOrderById(correo).stream().map(CarroItemResponse::desde).toList();
    }

    // Deja la cantidad indicada de un producto (0 = lo quita). Respeta el stock.
    @Transactional
    public List<CarroItemResponse> guardar(String correo, Long productoId, int cantidad) {
        Producto p = productoService.buscar(productoId);
        Optional<CarroItem> existente = carroItemRepository.findByUsuarioCorreoAndProductoId(correo, productoId);
        if (cantidad == 0) {
            existente.ifPresent(item -> {
                carroItemRepository.delete(item);
                actividadService.registrar(correo, Accion.CARRO_QUITAR, p.getNombre());
            });
            return listar(correo);
        }
        if (cantidad > p.getStock()) {
            throw new NegocioException("No hay más stock de " + p.getNombre());
        }
        if (existente.isPresent()) {
            existente.get().setCantidad(cantidad);
            carroItemRepository.save(existente.get());
            actividadService.registrar(correo, Accion.CARRO_CAMBIAR_CANTIDAD, p.getNombre() + ": " + cantidad + " unidades");
        } else {
            carroItemRepository.save(new CarroItem(usuarioService.buscar(correo), p, cantidad));
            actividadService.registrar(correo, Accion.CARRO_AGREGAR, p.getNombre() + ": " + cantidad + " unidades");
        }
        return listar(correo);
    }

    @Transactional
    public void vaciar(String correo, boolean registrar) {
        carroItemRepository.deleteByUsuarioCorreo(correo);
        if (registrar) actividadService.registrar(correo, Accion.CARRO_VACIAR, "Carro vaciado");
    }
}
