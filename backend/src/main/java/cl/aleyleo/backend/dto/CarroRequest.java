package cl.aleyleo.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Cantidad que debe quedar en el carro para un producto (0 = quitarlo).
public record CarroRequest(@NotNull @Min(0) Integer cantidad) {}
