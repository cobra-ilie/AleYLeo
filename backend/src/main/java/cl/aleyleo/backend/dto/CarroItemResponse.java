package cl.aleyleo.backend.dto;

import cl.aleyleo.backend.model.CarroItem;

public record CarroItemResponse(Long productoId, String nombre, Integer precio, Integer cantidad, String imagen) {

    public static CarroItemResponse desde(CarroItem c) {
        return new CarroItemResponse(c.getProducto().getId(), c.getProducto().getNombre(),
                c.getProducto().getPrecio(), c.getCantidad(), c.getProducto().getImagen());
    }
}
