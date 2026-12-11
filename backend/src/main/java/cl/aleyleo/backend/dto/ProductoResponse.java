package cl.aleyleo.backend.dto;

import cl.aleyleo.backend.model.Producto;

// Producto tal como lo recibe la app (con el id de su categoría).
public record ProductoResponse(Long id, String nombre, String descripcion, String material,
                               Integer precio, Integer stock, String imagen, Long categoriaId) {

    public static ProductoResponse desde(Producto p) {
        return new ProductoResponse(p.getId(), p.getNombre(), p.getDescripcion(), p.getMaterial(),
                p.getPrecio(), p.getStock(), p.getImagen(), p.getCategoria().getId());
    }
}
