package cl.aleyleo.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;

// Lo que envía la app al confirmar el carro.
public record PedidoRequest(
        @NotBlank String nombreCliente,
        @Pattern(regexp = "\\d{9}", message = "El teléfono debe tener 9 dígitos") String telefono,
        @NotBlank String direccion,
        String comentario,
        @Pattern(regexp = "\\d{16}", message = "La tarjeta debe tener 16 dígitos") String tarjeta,
        @NotEmpty(message = "El pedido debe tener productos") List<@Valid Item> items
) {
    public record Item(
            @NotNull Long productoId,
            @NotNull @Min(1) Integer cantidad
    ) {}
}
