package cl.aleyleo.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductoRequest(
        @NotBlank String nombre,
        @NotBlank String descripcion,
        @NotBlank String material,
        @NotNull @Min(1) Integer precio,
        @NotNull @Min(0) Integer stock,
        String imagen,
        @NotNull Long categoriaId
) {}
