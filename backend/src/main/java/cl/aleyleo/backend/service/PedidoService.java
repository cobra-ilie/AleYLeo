package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.PedidoRequest;
import cl.aleyleo.backend.dto.PedidoResponse;
import cl.aleyleo.backend.exception.NegocioException;
import cl.aleyleo.backend.exception.RecursoNoEncontradoException;
import cl.aleyleo.backend.model.Accion;
import cl.aleyleo.backend.model.EstadoPedido;
import cl.aleyleo.backend.model.Pedido;
import cl.aleyleo.backend.model.PedidoDetalle;
import cl.aleyleo.backend.model.Producto;
import cl.aleyleo.backend.model.Usuario;
import cl.aleyleo.backend.repository.CarroItemRepository;
import cl.aleyleo.backend.repository.PedidoRepository;
import cl.aleyleo.backend.repository.ProductoRepository;
import cl.aleyleo.backend.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CarroItemRepository carroItemRepository;
    private final ActividadService actividadService;

    public PedidoService(PedidoRepository pedidoRepository, ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository, CarroItemRepository carroItemRepository,
                         ActividadService actividadService) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.carroItemRepository = carroItemRepository;
        this.actividadService = actividadService;
    }

    // Genera la solicitud: valida stock, lo descuenta, guarda cabecera + detalle y vacía el carro.
    // @Transactional: si un producto no tiene stock, no se guarda nada.
    @Transactional
    public PedidoResponse crear(String correo, PedidoRequest req) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setNombreCliente(req.nombreCliente().trim());
        pedido.setTelefono(req.telefono());
        pedido.setDireccion(req.direccion().trim());
        pedido.setComentario(req.comentario());
        pedido.setFecha(LocalDateTime.now());
        pedido.setTarjetaUltimos4(req.tarjeta().substring(req.tarjeta().length() - 4));
        pedido.setEstado(EstadoPedido.GENERADA);

        int total = 0;
        for (PedidoRequest.Item item : req.items()) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto " + item.productoId() + " no existe"));
            if (producto.getStock() < item.cantidad()) {
                throw new NegocioException("Stock insuficiente de " + producto.getNombre());
            }
            producto.setStock(producto.getStock() - item.cantidad());

            PedidoDetalle detalle = new PedidoDetalle();
            detalle.setProducto(producto);
            detalle.setNombreProducto(producto.getNombre());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setCantidad(item.cantidad());
            detalle.setSubtotal(producto.getPrecio() * item.cantidad());
            pedido.agregarDetalle(detalle);
            total += detalle.getSubtotal();
        }
        pedido.setTotal(total);
        Pedido guardado = pedidoRepository.save(pedido);

        carroItemRepository.deleteByUsuarioCorreo(correo);   // El carro queda vacío después de comprar
        actividadService.registrar(correo, Accion.COMPRA, "Pedido N° " + guardado.getId() + " por $" + total);
        return PedidoResponse.desde(guardado);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> misPedidos(String correo) {
        return pedidoRepository.findByUsuarioCorreoOrderByFechaDesc(correo).stream()
                .map(PedidoResponse::desde).toList();
    }

    // Para la propietaria: todos los pedidos, o filtrados por estado.
    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(EstadoPedido estado) {
        List<Pedido> pedidos = (estado == null)
                ? pedidoRepository.findAllByOrderByFechaDesc()
                : pedidoRepository.findByEstadoOrderByFechaDesc(estado);
        return pedidos.stream().map(PedidoResponse::desde).toList();
    }

    // Un cliente solo puede ver sus propios pedidos; la propietaria ve todos.
    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id, String correo, boolean esAdmin) {
        Pedido pedido = buscar(id);
        if (!esAdmin && !pedido.getUsuario().getCorreo().equals(correo)) {
            throw new AccessDeniedException("No puedes ver este pedido");
        }
        return PedidoResponse.desde(pedido);
    }

    @Transactional
    public PedidoResponse cambiarEstado(String correoAdmin, Long id, EstadoPedido nuevo) {
        Pedido pedido = buscar(id);
        EstadoPedido anterior = pedido.getEstado();
        if (!anterior.puedeCambiarA(nuevo)) {
            throw new NegocioException("No se puede pasar de " + anterior + " a " + nuevo);
        }
        // Si se cancela, las unidades vuelven al stock
        if (nuevo == EstadoPedido.CANCELADA) {
            pedido.getDetalles().forEach(d -> d.getProducto().setStock(d.getProducto().getStock() + d.getCantidad()));
        }
        pedido.setEstado(nuevo);
        actividadService.registrar(correoAdmin, Accion.CAMBIO_ESTADO_PEDIDO, "Pedido N° " + id + ": " + anterior + " → " + nuevo);
        return PedidoResponse.desde(pedido);
    }

    private Pedido buscar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido " + id + " no existe"));
    }
}
