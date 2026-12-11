package cl.aleyleo.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PerfilRequest(
        @Pattern(regexp = "\\d{9}", message = "El teléfono debe tener 9 dígitos") String telefono,
        @NotBlank String direccion
) {}
