package cl.aleyleo.backend.dto;

import cl.aleyleo.backend.model.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record CambioEstadoRequest(@NotNull EstadoPedido estado) {}
