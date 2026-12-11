package cl.aleyleo.backend.dto;

import cl.aleyleo.backend.model.Pedido;

import java.time.ZoneId;
import java.util.List;

// Pedido tal como lo recibe la app. La fecha va en milisegundos (igual que en Room).
public record PedidoResponse(
        Long id,
        Long usuarioId,
        String nombreCliente,
        String telefono,
        String direccion,
        String comentario,
        Long fecha,
        Integer total,
        String tarjetaUltimos4,
        String estado,
        List<Detalle> detalles
) {
    public record Detalle(Long productoId, String nombre, Integer precio, Integer cantidad) {}

    public static PedidoResponse desde(Pedido p) {
        List<Detalle> detalles = p.getDetalles().stream()
                .map(d -> new Detalle(d.getProducto().getId(), d.getNombreProducto(), d.getPrecioUnitario(), d.getCantidad()))
                .toList();
        long millis = p.getFecha().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        return new PedidoResponse(p.getId(), p.getUsuario().getId(), p.getNombreCliente(), p.getTelefono(),
                p.getDireccion(), p.getComentario(), millis, p.getTotal(), p.getTarjetaUltimos4(),
                p.getEstado().name(), detalles);
    }
}
