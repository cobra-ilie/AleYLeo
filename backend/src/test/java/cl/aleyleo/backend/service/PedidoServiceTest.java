package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.PedidoRequest;
import cl.aleyleo.backend.dto.PedidoResponse;
import cl.aleyleo.backend.exception.NegocioException;
import cl.aleyleo.backend.model.*;
import cl.aleyleo.backend.repository.CarroItemRepository;
import cl.aleyleo.backend.repository.PedidoRepository;
import cl.aleyleo.backend.repository.ProductoRepository;
import cl.aleyleo.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

// Pruebas unitarias del servicio de pedidos con Mockito (sin base de datos).
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock PedidoRepository pedidoRepository;
    @Mock ProductoRepository productoRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock CarroItemRepository carroItemRepository;
    @Mock ActividadService actividadService;
    @InjectMocks PedidoService pedidoService;

    Usuario cliente;
    Producto vasija;

    @BeforeEach
    void preparar() {
        cliente = new Usuario("Cliente", "cliente@aleyleo.cl", "x", "922222222", "Calle 1", Rol.CLIENTE);
        cliente.setId(1L);
        Categoria ceramica = new Categoria("Cerámica", "", "img_ceramica");
        ceramica.setId(1L);
        vasija = new Producto("Vasija", "desc", "Greda", 18990, 5, "img_ceramica", ceramica);
        vasija.setId(1L);
    }

    private PedidoRequest solicitud(int cantidad) {
        return new PedidoRequest("Cliente", "922222222", "Calle 1", "",
                "4111111111111111", List.of(new PedidoRequest.Item(1L, cantidad)));
    }

    @Test
    void crearPedido_descuentaStock_vaciaCarro_yRegistraCompra() {
        when(usuarioRepository.findByCorreo("cliente@aleyleo.cl")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(vasija));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        PedidoResponse respuesta = pedidoService.crear("cliente@aleyleo.cl", solicitud(2));

        assertEquals(37980, respuesta.total());
        assertEquals(3, vasija.getStock());
        assertEquals("GENERADA", respuesta.estado());
        assertEquals("1111", respuesta.tarjetaUltimos4());
        verify(carroItemRepository).deleteByUsuarioCorreo("cliente@aleyleo.cl");
        verify(actividadService).registrar(eq("cliente@aleyleo.cl"), eq(Accion.COMPRA), anyString());
    }

    @Test
    void crearPedido_sinStock_lanzaError_yNoGuarda() {
        when(usuarioRepository.findByCorreo("cliente@aleyleo.cl")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(vasija));

        assertThrows(NegocioException.class, () -> pedidoService.crear("cliente@aleyleo.cl", solicitud(10)));
        verify(pedidoRepository, never()).save(any());
        verify(actividadService, never()).registrar(anyString(), any(), anyString());
    }

    @Test
    void cancelarPedido_devuelveStock() {
        Pedido pedido = new Pedido();
        pedido.setId(5L);
        pedido.setUsuario(cliente);
        pedido.setFecha(LocalDateTime.now());
        pedido.setTotal(18990);
        pedido.setEstado(EstadoPedido.GENERADA);
        PedidoDetalle d = new PedidoDetalle();
        d.setProducto(vasija);
        d.setNombreProducto("Vasija");
        d.setPrecioUnitario(18990);
        d.setCantidad(2);
        d.setSubtotal(37980);
        pedido.agregarDetalle(d);
        when(pedidoRepository.findById(5L)).thenReturn(Optional.of(pedido));

        pedidoService.cambiarEstado("admin@aleyleo.cl", 5L, EstadoPedido.CANCELADA);

        assertEquals(7, vasija.getStock());
        assertEquals(EstadoPedido.CANCELADA, pedido.getEstado());
    }

    @Test
    void estados_soloAvanzanDeAUnPaso() {
        assertTrue(EstadoPedido.GENERADA.puedeCambiarA(EstadoPedido.RECIBIDA));
        assertFalse(EstadoPedido.GENERADA.puedeCambiarA(EstadoPedido.FINALIZADA));
        assertTrue(EstadoPedido.RECIBIDA.puedeCambiarA(EstadoPedido.CANCELADA));
        assertFalse(EstadoPedido.FINALIZADA.puedeCambiarA(EstadoPedido.CANCELADA));
    }
}
