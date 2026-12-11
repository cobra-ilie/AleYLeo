package cl.aleyleo.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambioClaveRequest(
        @NotBlank String claveActual,
        @NotBlank @Size(min = 6, message = "La contraseña nueva debe tener al menos 6 caracteres") String claveNueva
) {}
